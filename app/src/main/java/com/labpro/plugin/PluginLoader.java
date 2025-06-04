package com.labpro.plugin;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class PluginLoader {

    public static List<Plugin> loadPluginsFromJar(String jarPath) {
        List<Plugin> plugins = new ArrayList<>();
        try {
            File file = new File(jarPath);
            URL jarUrl = file.toURI().toURL();
            URLClassLoader classLoader = new URLClassLoader(new URL[]{jarUrl}, Plugin.class.getClassLoader());

            try (JarFile jarFile = new JarFile(file)) {
                Enumeration<JarEntry> entries = jarFile.entries();

                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    String name = entry.getName();

                    if (name.endsWith(".class")) {
                        String className = name.replace('/', '.').replace(".class", "");

                        try {
                            Class<?> cls = classLoader.loadClass(className);

                            if (Plugin.class.isAssignableFrom(cls) && !cls.isInterface() && !Modifier.isAbstract(cls.getModifiers())) {
                                Plugin plugin = (Plugin) cls.getDeclaredConstructor().newInstance();
                                plugins.add(plugin);
                            }

                        } catch (Throwable e) {
                            // Ignore classes that can't be loaded/instantiated
                            System.err.println("Skipping class " + className + ": " + e);
                        }
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return plugins;
    }
}
