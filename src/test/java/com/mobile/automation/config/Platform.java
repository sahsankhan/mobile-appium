package com.mobile.automation.config;

public enum Platform {
  ANDROID,
  IOS;

  public static Platform from(String value) {
    if (value == null) {
      return ANDROID;
    }
    return switch (value.trim().toLowerCase()) {
      case "ios" -> IOS;
      default -> ANDROID;
    };
  }

  public static Platform current() {
    return from(System.getProperty("platform", "android"));
  }
}