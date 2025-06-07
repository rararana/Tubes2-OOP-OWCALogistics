package com.labpro.plugin;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class PluginLoader {
    static List<String> pluginPaths = new ArrayList<>();
    static Map<String, List<Plugin>> mapper = new HashMap<>();

    public PluginLoader() {}

    private List<String> pluginsInstance;
    public List<String> getPluginsInstance() { return pluginsInstance; }
    public void setPluginsInstance(List<String> plugins) { this.pluginsInstance = plugins; }

    public static void setPluginPaths(List<String> inputPluginPath) {
        pluginPaths = inputPluginPath;
        for (String path : pluginPaths ) {
            loadPluginsFromJar(path);
        }
    }

    @JsonIgnore
    public static List<String> getPluginPaths() { return pluginPaths; }
    @JsonIgnore
    public static List<Plugin> getAllPlugins() {
        List<Plugin> plugins = new ArrayList<>();
        for (List<Plugin> value : mapper.values()) {
            plugins.addAll(value);
        }
        return plugins;
    }
    public static void removePlugin(String removePath) {
        if (removePath == null)  throw new RuntimeException(); // nanti disesuaikan
        pluginPaths.remove(removePath);
        mapper.remove(removePath);
        System.out.println("DEBUG: successfully removed " + removePath);
    }

    public static void loadNewPlugin(String jarPath) {
        pluginPaths.add(jarPath);
        loadPluginsFromJar(jarPath);
    }

    public static void loadPluginsFromJar(String jarPath) {
        try {
            File file = new File(jarPath);
            URL jarUrl = file.toURI().toURL();
            URLClassLoader classLoader = new URLClassLoader(new URL[]{jarUrl}, Plugin.class.getClassLoader());

            System.out.println("DEBUGG1 " + jarPath);
            try (JarFile jarFile = new JarFile(file)) {
                Enumeration<JarEntry> entries = jarFile.entries();

                System.out.println("DEBUGG2");
                List<Plugin> pluginLists = new ArrayList<>();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String name = entry.getName();

                    if (name.endsWith(".class")) {
                        String className = name.replace("//", ".").replace('/', '.').replace(".class", "");
                        System.out.println(className);
                        try {
                            Class<?> cls = classLoader.loadClass(className);

                            if (Plugin.class.isAssignableFrom(cls) && !cls.isInterface() && !Modifier.isAbstract(cls.getModifiers())) {
                                Plugin plugin = (Plugin) cls.getDeclaredConstructor().newInstance();
                                pluginLists.add(plugin);
                            }
                            System.out.println("LOAD " + name + " BERHASIL");
                        } catch (Throwable e) {
                            // Ignore classes that can't be loaded/instantiated
                            System.err.println("Skipping class " + className + ": " + e);
                        }
                    }
                }
                mapper.put(jarPath, pluginLists);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
