package com.mobile.automation.utils;

import com.mobile.automation.config.DriverManager;
import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import io.appium.java_client.AppiumDriver;
import java.util.HashMap;
import java.util.Map;

/** Android runtime permission grant/revoke for MOB-RR-135/136. */
public final class AndroidPermissionHelper {

  private AndroidPermissionHelper() {}

  public static void setPermission(String androidPermission, boolean granted) {
    if (TestConfig.getPlatform() != Platform.ANDROID) {
      return;
    }
    AppiumDriver driver = DriverManager.getDriver();
    String appId = TestConfig.get("android.app.package");
    Map<String, Object> args = new HashMap<>();
    args.put("action", granted ? "grant" : "revoke");
    args.put("permissions", androidPermission);
    args.put("appPackage", appId);
    driver.executeScript("mobile: changePermissions", args);
  }

  public static void denyCamera() {
    setPermission("android.permission.CAMERA", false);
  }

  public static void grantCamera() {
    setPermission("android.permission.CAMERA", true);
  }

  public static void denyMicrophone() {
    setPermission("android.permission.RECORD_AUDIO", false);
  }

  public static void grantMicrophone() {
    setPermission("android.permission.RECORD_AUDIO", true);
  }
}