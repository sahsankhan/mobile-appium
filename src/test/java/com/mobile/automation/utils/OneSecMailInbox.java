package com.mobile.automation.utils;

import com.mobile.automation.config.TestConfig;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Polls 1secmail-compatible inboxes for verification codes (registration / identity email OTP). */
public final class OneSecMailInbox {

  private static final Logger LOG = LoggerFactory.getLogger(OneSecMailInbox.class);

  private static final URI API_BASE = URI.create("https://www.1secmail.com/api/v1/");

  private static final Pattern SIX_DIGIT = Pattern.compile("\\b(\\d{4,8})\\b");

  private static final HttpClient HTTP =
      HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();

  private OneSecMailInbox() {}

  public static boolean supportsAddress(String email) {
    if (email == null || !email.contains("@")) {
      return false;
    }
    if (!TestConfig.getBoolean("test.register.email.verify.inbox", true)) {
      return false;
    }
    String domain = email.substring(email.indexOf('@') + 1).toLowerCase();
    return isKnownApiDomain(domain);
  }

  /**
   * Waits for a verification code in the inbox. Prefers 6-digit codes; accepts 4–8 digits when only
   * match in the newest message.
   */
  public static Optional<String> waitForVerificationCode(String email) {
    if (!supportsAddress(email)) {
      return Optional.empty();
    }
    String login = email.substring(0, email.indexOf('@'));
    String domain = email.substring(email.indexOf('@') + 1);
    int waitSeconds = TestConfig.getInt("test.register.email.inbox.wait.seconds", 120);
    long deadline = System.currentTimeMillis() + waitSeconds * 1000L;
    long seenNewestId = -1;

    while (System.currentTimeMillis() < deadline) {
      try {
        List<MailSummary> messages = listMessages(login, domain);
        if (!messages.isEmpty()) {
          MailSummary newest = messages.get(0);
          if (newest.id() != seenNewestId) {
            seenNewestId = newest.id();
            String body = readMessageBody(login, domain, newest.id());
            String subject = newest.subject() == null ? "" : newest.subject();
            String combined = subject + " " + body;
            Optional<String> code = extractVerificationCode(combined);
            if (code.isPresent()) {
              LOG.info("Read verification code from 1secmail for {}", email);
              return code;
            }
          }
        }
      } catch (Exception e) {
        LOG.debug("1secmail poll failed: {}", e.getMessage());
      }
      sleep(3000);
    }
    LOG.warn("No verification code in 1secmail inbox for {} within {}s", email, waitSeconds);
    return Optional.empty();
  }

  private static Optional<String> extractVerificationCode(String text) {
    if (text == null || text.isBlank()) {
      return Optional.empty();
    }
    Matcher six = Pattern.compile("\\b(\\d{6})\\b").matcher(text);
    if (six.find()) {
      return Optional.of(six.group(1));
    }
    Matcher any = SIX_DIGIT.matcher(text);
    String best = null;
    while (any.find()) {
      String candidate = any.group(1);
      if (candidate.length() >= 4 && candidate.length() <= 8) {
        best = candidate;
      }
    }
    return Optional.ofNullable(best);
  }

  private static List<MailSummary> listMessages(String login, String domain) throws IOException, InterruptedException {
    String url =
        API_BASE
            + "?action=getMessages&login="
            + encode(login)
            + "&domain="
            + encode(domain);
    String json = httpGet(url);
    if (json == null || json.isBlank() || json.equals("[]")) {
      return List.of();
    }
    return parseMessageSummaries(json);
  }

  private static String readMessageBody(String login, String domain, long id)
      throws IOException, InterruptedException {
    String url =
        API_BASE
            + "?action=readMessage&login="
            + encode(login)
            + "&domain="
            + encode(domain)
            + "&id="
            + id;
    String json = httpGet(url);
    if (json == null) {
      return "";
    }
    int bodyStart = json.indexOf("\"body\":\"");
    if (bodyStart < 0) {
      bodyStart = json.indexOf("\"textBody\":\"");
      if (bodyStart < 0) {
        return json;
      }
      bodyStart += 13;
    } else {
      bodyStart += 9;
    }
    StringBuilder sb = new StringBuilder();
    for (int i = bodyStart; i < json.length(); i++) {
      char c = json.charAt(i);
      if (c == '\\' && i + 1 < json.length()) {
        char next = json.charAt(i + 1);
        if (next == 'n') {
          sb.append('\n');
          i++;
          continue;
        }
        if (next == 'r') {
          i++;
          continue;
        }
        if (next == 't') {
          sb.append('\t');
          i++;
          continue;
        }
        if (next == '"') {
          sb.append('"');
          i++;
          continue;
        }
      }
      if (c == '"') {
        break;
      }
      sb.append(c);
    }
    return sb.toString();
  }

  private static List<MailSummary> parseMessageSummaries(String json) {
    List<MailSummary> out = new ArrayList<>();
    int idx = 0;
    while ((idx = json.indexOf("\"id\":", idx)) >= 0) {
      int idStart = idx + 5;
      int idEnd = json.indexOf(',', idStart);
      if (idEnd < 0) {
        break;
      }
      long id = Long.parseLong(json.substring(idStart, idEnd).trim());
      String subject = extractJsonString(json, "subject", idx);
      out.add(new MailSummary(id, subject));
      idx = idEnd;
    }
    out.sort((a, b) -> Long.compare(b.id(), a.id()));
    return out;
  }

  private static String extractJsonString(String json, String key, int searchFrom) {
    String needle = "\"" + key + "\":\"";
    int start = json.indexOf(needle, searchFrom);
    if (start < 0) {
      return "";
    }
    start += needle.length();
    StringBuilder sb = new StringBuilder();
    for (int i = start; i < json.length(); i++) {
      char c = json.charAt(i);
      if (c == '\\' && i + 1 < json.length() && json.charAt(i + 1) == '"') {
        sb.append('"');
        i++;
        continue;
      }
      if (c == '"') {
        break;
      }
      sb.append(c);
    }
    return sb.toString();
  }

  private static String httpGet(String url) throws IOException, InterruptedException {
    HttpRequest request =
        HttpRequest.newBuilder().uri(URI.create(url)).timeout(Duration.ofSeconds(20)).GET().build();
    HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() != 200) {
      throw new IOException("HTTP " + response.statusCode() + " for " + url);
    }
    return response.body();
  }

  private static String encode(String value) {
    return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
  }

  private static boolean isKnownApiDomain(String domain) {
    return domain.equals("1secmail.com")
        || domain.equals("1secmail.org")
        || domain.equals("1secmail.net")
        || domain.equals("esiix.com")
        || domain.equals("wwjmp.com")
        || domain.endsWith(".1secmail.com");
  }

  private static void sleep(long ms) {
    try {
      Thread.sleep(ms);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  private record MailSummary(long id, String subject) {}
}