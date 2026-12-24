import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class Check1SecMailInbox {
  public static void main(String[] args) throws Exception {
    String login = args.length > 0 ? args[0] : "bynforqaverifydec11";
    String domain = args.length > 1 ? args[1] : "1secmail.com";
    String url =
        "https://www.1secmail.com/api/v1/?action=getMessages&login=" + login + "&domain=" + domain;
    HttpClient client = HttpClient.newHttpClient();
    HttpResponse<String> res =
        client.send(
            HttpRequest.newBuilder(URI.create(url)).GET().build(),
            HttpResponse.BodyHandlers.ofString());
    System.out.println("HTTP " + res.statusCode());
    System.out.println(res.body());
    if ("[]".equals(res.body().trim())) {
      System.out.println("No messages in inbox yet.");
    }
  }
}