package com.api.utilities.config;

import com.ui.base.BaseUtility;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

//public final means the class can't be subclassed. It's a utility class, so there's no reason to extend it.
public final class ConfigReader extends BaseUtility {

    private static final String FILE_NAME = "config.properties";
    private static final Properties PROPS = new Properties();

    //This prevents anyone from writing new ConfigReader(). Everything is static, so an instance would serve no purpose.
    private ConfigReader() {
    }

    //The JVM runs a static block once, the first time the class is loaded
    static {
        //getClassLoader().getResourceAsStream(FILE_NAME) searches the classpath, not the file system.
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(FILE_NAME)) {

            if (in == null) {throw new IllegalStateException(FILE_NAME + " not found on classpath");}

            //Loads the key-value pairs.It parses key=value lines. It also ignores comments (# or !)
            // and strips leading whitespace from values.
            PROPS.load(in);

        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + FILE_NAME, e);
        }
    }

    public static String get(String key){
        String value = System.getProperty(key,PROPS.getProperty(key));

        if (value == null) {throw new IllegalArgumentException("Missing config key: " + key);}
        return value.trim();

    }

    public static boolean getBoolean(String key){
        return Boolean.parseBoolean(get(key));
    }

    public static int getInt(String key){
        return Integer.parseInt(get(key));
    }

}
