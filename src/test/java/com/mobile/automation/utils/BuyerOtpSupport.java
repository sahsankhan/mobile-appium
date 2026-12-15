package com.mobile.automation.utils;

import com.mobile.automation.config.Platform;
import com.mobile.automation.config.TestConfig;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Resolves buyer phone OTP for dev checkout (config or recent SMS via adb). */
public final class BuyerOtpSupport {

  private static final Logger LOG = LoggerFactory.getLogger(BuyerOtpSupport.class);

  private static final Pattern SIX_DIGIT = Pattern.compile("\\b(\\d{6})\\b");

  private static final ThreadLocal<String> SCENARIO_PHONE_OVERRIDE = new ThreadLocal<>();

  private BuyerOtpSupport() {}

  /**
   * Phone for Update Info: reuse saved number for this test user; otherwise generate a unique 10-digit
   * US number from prefix + username hash (dev hardcoded OTP 6969).
   */
  public static String configuredPhone() {
    String override = SCENARIO_PHONE_OVERRIDE.get();
    if (override != null && !override.isBlank()) {
      return override;
    }
    String username = currentUsername();
    if (username != null) {
      var saved = BuyerPhoneStore.phoneForUsername(username);
      if (saved.isPresent()) {
        return saved.get();
      }
    }
    if (TestConfig.getBoolean("test.buyer.phone.auto.unique", true)) {
      return uniquePhoneForUsername(username);
    }
    String phone = TestConfig.get("test.buyer.phone", "").trim();
    if (phone.isBlank()) {
      throw new IllegalStateException(
          "Set test.buyer.phone or enable test.buyer.phone.auto.unique with test.buyer.phone.prefix");
    }
    return phone;
  }

  /**
   * When the app reports the phone is registered on another account, bump the last two digits and
   * persist for this username so the next attempt uses a new number.
   */
  public static String rotatePhoneAfterDuplicateError() {
    String current = configuredPhone();
    String next = incrementLastTwoDigits(current);
    LOG.warn(
        "Buyer phone {} already on another account — rotating to {} for {}",
        current,
        next,
        currentUsername());
    SCENARIO_PHONE_OVERRIDE.set(next);
    rememberPhoneForCurrentAccount(next);
    return next;
  }

  /** Advances the 10-digit US number suffix (last 2 digits, wraps 00–99). */
  public static String incrementLastTwoDigits(String phone) {
    String digits = phone.replaceAll("\\D", "");
    if (digits.length() != 10) {
      throw new IllegalStateException("Expected 10-digit US phone, got: " + phone);
    }
    int suffix = Integer.parseInt(digits.substring(8, 10));
    suffix = (suffix + 1) % 100;
    return digits.substring(0, 8) + String.format("%02d", suffix);
  }

  public static void clearScenarioState() {
    SCENARIO_PHONE_OVERRIDE.remove();
  }

  public static void rememberPhoneForCurrentAccount(String phone) {
    String username = currentUsername();
    if (username != null) {
      BuyerPhoneStore.remember(username, phone);
    }
  }

  /**
   * We do not call a backend "verified" API. {@code true} means a prior run saved checkout profile for
   * this user (Update Info + phone flow completed); the app may still show gates if session was reset.
   */
  public static boolean isCheckoutProfileMarkedCompleteForCurrentAccount() {
    String username = currentUsername();
    return username != null && BuyerPhoneStore.isCheckoutProfileComplete(username);
  }

  public static void markCheckoutProfileCompleteForCurrentAccount() {
    String username = currentUsername();
    if (username != null) {
      BuyerPhoneStore.markCheckoutProfileComplete(username);
    }
  }

  private static String uniquePhoneForUsername(String username) {
    String prefix = TestConfig.get("test.buyer.phone.prefix", "70270247").trim();
    if (prefix.length() != 8) {
      throw new IllegalStateException("test.buyer.phone.prefix must be exactly 8 digits (e.g. 70270247)");
    }
    int suffix =
        username != null && !username.isBlank()
            ? Math.abs(username.hashCode() % 100)
            : (int) (System.currentTimeMillis() % 100);
    return prefix + String.format("%02d", suffix);
  }

  private static String currentUsername() {
    ScenarioContext.RegisteredAccount account = ScenarioContext.getLastRegisteredAccountOrNull();
    return account != null ? account.username() : null;
  }

  private static String currentEmail() {
    ScenarioContext.RegisteredAccount account = ScenarioContext.getLastRegisteredAccountOrNull();
    if (account != null && account.email() != null && !account.email().isBlank()) {
      return account.email();
    }
    return RegisteredAccountStore.load()
        .map(ScenarioContext.RegisteredAccount::email)
        .filter(e -> e != null && !e.isBlank())
        .orElse(null);
  }

  /**
   * Email OTP for Verify Your Identity: poll 1secmail inbox when enabled, else dev/test OTP from config.
   */
  public static String resolveEmailOtpCode() {
    String email = currentEmail();
    if (email != null && OneSecMailInbox.supportsAddress(email)) {
      var fromInbox = OneSecMailInbox.waitForVerificationCode(email);
      if (fromInbox.isPresent()) {
        return fromInbox.get();
      }
      LOG.warn(
          "No code in inbox for {}; falling back to test.buyer.otp (dev often uses 6969)", email);
    }
    return resolveOtpCode();
  }

  /** Phone / SMS / dev hardcoded OTP on Update Info. */
  public static String resolveOtpCode() {
    String configured = TestConfig.get("test.buyer.otp", "6969").trim();
    if (!configured.isBlank()) {
      return configured;
    }
    if (Platform.current() == Platform.ANDROID) {
      String fromSms = readLatestSixDigitSmsCode();
      if (fromSms != null && !fromSms.isBlank()) {
        return fromSms;
      }
    }
    throw new IllegalStateException(
        "Buyer phone OTP is required for checkout. Set test.buyer.otp in config.properties "
            + "(from SMS after Send OTP) or use no.reset=true after completing Update Info once on device.");
  }

  static String readLatestSixDigitSmsCode() {
    int waitSeconds = TestConfig.getInt("test.buyer.otp.sms.wait.seconds", 25);
    long deadline = System.currentTimeMillis() + waitSeconds * 1000L;
    while (System.currentTimeMillis() < deadline) {
      String body = adbQueryLatestSmsBody();
      if (body != null) {
        Matcher m = SIX_DIGIT.matcher(body);
        if (m.find()) {
          return m.group(1);
        }
      }
      try {
        Thread.sleep(2000L);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        break;
      }
    }
    return null;
  }

  private static String adbQueryLatestSmsBody() {
    String[] cmd =
        new String[] {
          "adb",
          "shell",
          "content",
          "query",
          "--uri",
          "content://sms/inbox",
          "--projection",
          "body",
          "--sort",
          "date DESC"
        };
    try {
      Process p = Runtime.getRuntime().exec(cmd);
      boolean done = p.waitFor(8, TimeUnit.SECONDS);
      if (!done) {
        p.destroyForcibly();
        return null;
      }
      try (BufferedReader reader =
          new BufferedReader(new InputStreamReader(p.getInputStream()))) {
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
          sb.append(line).append(' ');
        }
        String out = sb.toString();
        int idx = out.indexOf("body=");
        if (idx < 0) {
          return null;
        }
        return out.substring(idx + 5).trim();
      }
    } catch (IOException | InterruptedException e) {
      return null;
    }
  }
}