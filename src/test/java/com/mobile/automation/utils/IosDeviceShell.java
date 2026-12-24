package com.mobile.automation.utils;

import com.mobile.automation.config.DriverManager;
import com.mobile.automation.config.TestConfig;
import io.appium.java_client.ios.IOSDriver;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Simulator helpers for MOB-RR-133/134. */
public final class IosDeviceShell {

  private IosDeviceShell() {}

  public static void setAirplaneMode(boolean on) throws IOException, InterruptedException {
    String udid = TestConfig.get("ios.udid");
    if (udid.isBlank()) {
      throw new IllegalStateException("ios.udid is required for simulator network override");
    }
    if (on) {
      Process p =
          Runtime.getRuntime()
              .exec(new String[] {"xcrun", "simctl", "status_bar", udid, "override", "--dataNetwork", "none"});
      p.waitFor(10, TimeUnit.SECONDS);
      return;
    }
    Process p =
        Runtime.getRuntime().exec(new String[] {"xcrun", "simctl", "status_bar", udid, "clear"});
    p.waitFor(10, TimeUnit.SECONDS);
  }

  public static void openDeepLink(String url) {
    IOSDriver ios = (IOSDriver) DriverManager.getDriver();
    Map<String, Object> args = new HashMap<>();
    args.put("url", url);
    args.put("bundleId", TestConfig.get("ios.bundle.id"));
    ios.executeScript("mobile: deepLink", args);
  }
}
