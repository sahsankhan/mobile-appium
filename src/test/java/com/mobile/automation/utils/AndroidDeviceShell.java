package com.mobile.automation.utils;

import com.mobile.automation.config.TestConfig;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/** adb shell helpers for MOB-RR-133/134 (device must match config UDID if set). */
public final class AndroidDeviceShell {

  private AndroidDeviceShell() {}

  public static void setAirplaneMode(boolean on) throws IOException, InterruptedException {
    String[] cmd =
        new String[] {
          "adb",
          "shell",
          "settings",
          "put",
          "global",
          "airplane_mode_on",
          on ? "1" : "0"
        };
    Process p = Runtime.getRuntime().exec(cmd);
    p.waitFor(10, TimeUnit.SECONDS);
    Runtime.getRuntime()
        .exec(
            new String[] {
              "adb",
              "shell",
              "am",
              "broadcast",
              "-a",
              "android.intent.action.AIRPLANE_MODE",
              "--ez",
              "state",
              Boolean.toString(on)
            });
  }

  public static void openDeepLink(String url) throws IOException {
    String pkg = TestConfig.get("android.app.package");
    Runtime.getRuntime()
        .exec(
            new String[] {
              "adb",
              "shell",
              "am",
              "start",
              "-a",
              "android.intent.action.VIEW",
              "-d",
              url,
              pkg
            });
  }
}