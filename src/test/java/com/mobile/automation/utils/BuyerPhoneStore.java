package com.mobile.automation.utils;

import com.mobile.automation.config.TestConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Maps test account username → buyer Update Info phone (local reuse across runs). */
public final class BuyerPhoneStore {

  private static final Logger LOG = LoggerFactory.getLogger(BuyerPhoneStore.class);

  private static final Path STORE =
      TestConfig.projectRoot().resolve("config").resolve("buyer-phones.properties");

  private BuyerPhoneStore() {}

  public static void remember(String username, String phone) {
    if (username == null || username.isBlank() || phone == null || phone.isBlank()) {
      return;
    }
    Properties props = loadAll();
    props.setProperty(username, phone);
    persist(props);
    LOG.info("Remembered buyer phone for {} (reuse on next run)", username);
  }

  public static Optional<String> phoneForUsername(String username) {
    if (username == null || username.isBlank()) {
      return Optional.empty();
    }
    String value = loadAll().getProperty(username, "").trim();
    return value.isBlank() ? Optional.empty() : Optional.of(value);
  }

  /** Local flag: buyer passed Update Info successfully in a prior run (not a server verified flag). */
  public static boolean isCheckoutProfileComplete(String username) {
    if (username == null || username.isBlank()) {
      return false;
    }
    return "true".equalsIgnoreCase(loadAll().getProperty(checkoutKey(username), "").trim());
  }

  public static void markCheckoutProfileComplete(String username) {
    if (username == null || username.isBlank()) {
      return;
    }
    Properties props = loadAll();
    props.setProperty(checkoutKey(username), "true");
    persist(props);
    LOG.info("Marked checkout profile complete for {}", username);
  }

  private static String checkoutKey(String username) {
    return username + ".checkoutProfileComplete";
  }

  private static Properties loadAll() {
    Properties props = new Properties();
    if (Files.notExists(STORE)) {
      return props;
    }
    try (var in = Files.newInputStream(STORE)) {
      props.load(in);
    } catch (IOException e) {
      LOG.warn("Could not read buyer phone store: {}", e.getMessage());
    }
    return props;
  }

  private static void persist(Properties props) {
    try {
      Files.createDirectories(STORE.getParent());
      try (var out = Files.newOutputStream(STORE)) {
        props.store(out, "Buyer Update Info phones per test user — do not commit");
      }
    } catch (IOException e) {
      LOG.warn("Could not write buyer phone store: {}", e.getMessage());
    }
  }
}