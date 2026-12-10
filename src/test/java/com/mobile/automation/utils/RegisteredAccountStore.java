package com.mobile.automation.utils;

import com.mobile.automation.config.TestConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Persists the last successful registration for sign-in / post-login scenarios (local only). */
public final class RegisteredAccountStore {

  private static final Logger LOG = LoggerFactory.getLogger(RegisteredAccountStore.class);

  private static final Path STORE =
      TestConfig.projectRoot().resolve("config").resolve("last-registered-account.properties");

  private RegisteredAccountStore() {}

  public static void save(ScenarioContext.RegisteredAccount account) {
    Properties props = new Properties();
    props.setProperty("username", account.username());
    props.setProperty("email", account.email());
    props.setProperty("password", account.password());
    try {
      Files.createDirectories(STORE.getParent());
      try (var out = Files.newOutputStream(STORE)) {
        props.store(out, "Last successful @register-login account — do not commit");
      }
      LOG.info("Saved last registered account for reuse: {}", account.username());
    } catch (IOException e) {
      LOG.warn("Could not save last registered account: {}", e.getMessage());
    }
  }

  public static Optional<ScenarioContext.RegisteredAccount> load() {
    if (Files.notExists(STORE)) {
      return fromTestConfig();
    }
    Properties props = new Properties();
    try (var in = Files.newInputStream(STORE)) {
      props.load(in);
    } catch (IOException e) {
      return fromTestConfig();
    }
    String username = props.getProperty("username", "").trim();
    String email = props.getProperty("email", "").trim();
    String password = props.getProperty("password", "").trim();
    if (username.isEmpty() || password.isEmpty()) {
      return fromTestConfig();
    }
    if (email.isEmpty()) {
      email = username;
    }
    return Optional.of(new ScenarioContext.RegisteredAccount(username, email, password));
  }

  private static Optional<ScenarioContext.RegisteredAccount> fromTestConfig() {
    String username = TestConfig.get("test.user.username");
    if (username.isBlank()) {
      username = TestConfig.get("test.user.email");
    }
    String password = TestConfig.get("test.user.password");
    if (username.isBlank() || password.isBlank()) {
      return Optional.empty();
    }
    String email = TestConfig.get("test.user.email");
    if (email.isBlank()) {
      email = username;
    }
    return Optional.of(new ScenarioContext.RegisteredAccount(username, email, password));
  }
}