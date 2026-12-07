import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

//class is very heavily based on api docs and information from other programmers
public class PageviewsClient {
    private static final String USER_AGENT = "NilNillion/0.1 (school project; ganesanadithya10@gmail.com)";
    private static final String BASE_URL =
            "https://wikimedia.org/api/rest_v1/metrics/pageviews/per-article/en.wikipedia/all-access/user/";

    private HttpClient http;

    public PageviewsClient() {
        http = HttpClient.newHttpClient();
    }

    public long yearlyViews(String wikiTitle) {
  
        YearMonth lastMonth = YearMonth.now().minusMonths(1);
        YearMonth firstMonth = lastMonth.minusMonths(11);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd");
        String start = firstMonth.atDay(1).format(fmt);
        String end = lastMonth.atEndOfMonth().format(fmt);


        String title = URLEncoder.encode(wikiTitle.replace(' ', '_'), StandardCharsets.UTF_8);
        String url = BASE_URL + title + "/monthly/" + start + "/" + end;

        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .header("User-Agent", USER_AGENT)
                    .GET()
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 404) {
                return 0;   // no view data at all = very obscure
            }
            if (response.statusCode() != 200) {
                System.out.println("(Pageviews lookup failed: HTTP " + response.statusCode() + ")");
                return -1;
            }

            JsonArray items = JsonParser.parseString(response.body())
                    .getAsJsonObject().getAsJsonArray("items");
            long total = 0;
            for (JsonElement item : items) {
                total += item.getAsJsonObject().get("views").getAsLong();
            }
            return total;

        } catch (IOException | InterruptedException e) {
            System.out.println("(Pageviews lookup failed: " + e.getMessage() + ")");
            return -1;
        }
    }
}