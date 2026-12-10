package com.mobile.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class TestConfig {

  private static final Properties PROPS = new Properties();

  static {
    try (InputStream in = TestConfig.class.getClassLoader().getResourceAsStream("config/config.properties")) {
      if (in != null) {
        PROPS.load(in);
      }
    } catch (IOException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private TestConfig() {}

  public static Path projectRoot() {
    return Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();
  }

  public static Platform getPlatform() {
    return Platform.current();
  }

  public static String get(String key) {
    String sys = System.getProperty(key);
    if (sys != null && !sys.isBlank()) {
      return sys;
    }
    return PROPS.getProperty(key, "");
  }

  public static String get(String key, String defaultValue) {
    String value = get(key);
    return value.isBlank() ? defaultValue : value;
  }

  public static int getInt(String key, int defaultValue) {
    String value = get(key);
    if (value.isBlank()) {
      return defaultValue;
    }
    return Integer.parseInt(value);
  }

  public static boolean getBoolean(String key, boolean defaultValue) {
    String value = get(key);
    if (value.isBlank()) {
      return defaultValue;
    }
    return Boolean.parseBoolean(value);
  }

  public static Path resolvePath(String relativeOrAbsolute) {
    Path path = Paths.get(relativeOrAbsolute);
    if (path.isAbsolute()) {
      return path.normalize();
    }
    return projectRoot().resolve(path).normalize();
  }

  public static String appiumServerUrl() {
    String host = get("appium.host", "127.0.0.1");
    int port = getInt("appium.port", 4723);
    String basePath = get("appium.path", "/");
    if (!basePath.startsWith("/")) {
      basePath = "/" + basePath;
    }
    return "http://" + host + ":" + port + basePath;
  }
}