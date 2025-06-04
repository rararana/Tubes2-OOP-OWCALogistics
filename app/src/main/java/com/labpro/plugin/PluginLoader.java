package com.labpro.plugin;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Collections;
import java.util.ServiceLoader;
import java.util.List;
import java.util.ArrayList;

public class PluginLoader {

    public static List<Plugin> loadPluginsFromJar(String jarPath) {
        try {
            URL jarUrl = new File(jarPath).toURI().toURL();
            URLClassLoader loader = new URLClassLoader(new URL[]{jarUrl}, Plugin.class.getClassLoader());
            ServiceLoader<Plugin> serviceLoader = ServiceLoader.load(Plugin.class, loader);
            List<Plugin> plugins = new ArrayList<>();
            for (Plugin plugin : serviceLoader) {
                plugins.add(plugin);
            }
            return plugins;
        } catch (Exception e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

}
