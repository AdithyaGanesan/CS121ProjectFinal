import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.*;
import java.net.http.*;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;

//class is very heavily based on wikidata api docs and information from other programmers

public class WikidataClient {
    private static final String USER_AGENT = "NilNillion/0.1 (school project; ganesanadithya10@gmail.com)";
    private static final String SEARCH_URL = "https://www.wikidata.org/w/api.php";
    private static final String SPARQL_URL = "https://query.wikidata.org/sparql";
    private static final String FOOTBALLER = "Q937857";           
    private static final String NATIONAL_TEAM = "Q6979593";        

    private HttpClient http;

    public WikidataClient() {
        http = HttpClient.newHttpClient();
    }

    public ArrayList<Player> searchPlayers(String name) {
        try {
            ArrayList<String> ids = searchIds(name);
            if (ids.isEmpty()) {
                return new ArrayList<>();
            }
            return fetchPlayers(ids);
        } catch (IOException | InterruptedException e) {
            System.out.println("(Wikidata lookup failed: " + e.getMessage() + ")");
            return null;
        }
    }

    private ArrayList<String> searchIds(String name) throws IOException, InterruptedException {
        String query = name + " haswbstatement:P106=" + FOOTBALLER;
        String url = SEARCH_URL + "?action=query&list=search&format=json&srlimit=10&srsearch="
                + URLEncoder.encode(query, StandardCharsets.UTF_8);

        JsonObject json = getJson(url);
        JsonArray results = json.getAsJsonObject("query").getAsJsonArray("search");

        ArrayList<String> ids = new ArrayList<>();
        for (JsonElement result : results) {
            ids.add(result.getAsJsonObject().get("title").getAsString());
        }
        return ids;
    }


    private ArrayList<Player> fetchPlayers(ArrayList<String> ids) throws IOException, InterruptedException {
        String values = "";
        for (String id : ids) {
            values += "wd:" + id + " ";
        }

        String sparql =
                "SELECT ?player ?playerLabel ?countryLabel ?teamLabel ?end ?national ?article WHERE {\n"
            + "  VALUES ?player { " + values + "}\n"
            + "  OPTIONAL { ?player wdt:P27 ?country . }\n"
            + "  OPTIONAL {\n"
            + "    ?player p:P54 ?spell .\n"
            + "    ?spell ps:P54 ?team .\n"
            + "    OPTIONAL { ?spell pq:P582 ?end . }\n"
            + "    BIND(EXISTS { ?team wdt:P31/wdt:P279* wd:" + NATIONAL_TEAM + " } AS ?national)\n"
            + "  }\n"
            + "  OPTIONAL { ?article schema:about ?player ; schema:isPartOf <https://en.wikipedia.org/> . }\n"
            + "  SERVICE wikibase:label { bd:serviceParam wikibase:language \"en\". }\n"
            + "}";

        String url = SPARQL_URL + "?format=json&query=" + URLEncoder.encode(sparql, StandardCharsets.UTF_8);
        JsonArray rows = getJson(url).getAsJsonObject("results").getAsJsonArray("bindings");


        HashMap<String, Player> byId = new HashMap<>();
        HashMap<String, Boolean> hasOpenClubSpell = new HashMap<>();
        HashMap<String, Boolean> hasAnyClubSpell = new HashMap<>();

        for (JsonElement element : rows) {
            JsonObject row = element.getAsJsonObject();
            String id = lastPart(value(row, "player"));

            Player p = byId.get(id);
            if (p == null) {
                String article = value(row, "article");
                String title = "";
                if (article != null) {
                    title = URLDecoder.decode(lastPart(article), StandardCharsets.UTF_8);
                }

                String country = value(row, "countryLabel");
                if (country == null) {
                    country = "";
                }

                long views = -1;           
                if (title.isEmpty()) {
                    views = 0;                
                }

                p = new Player(value(row, "playerLabel"), id, title, country, false, views);
                byId.put(id, p);
                hasOpenClubSpell.put(id, false);
                hasAnyClubSpell.put(id, false);
            }

            String team = value(row, "teamLabel");
            boolean isNational = "true".equals(value(row, "national"));
            if (team != null && !isNational) {
                if (!p.playedFor(team)) {
                    p.addClub(team);
                }
                hasAnyClubSpell.put(id, true);
                if (value(row, "end") == null) {
                    hasOpenClubSpell.put(id, true);  
                }
            }
    }

    ArrayList<Player> players = new ArrayList<>();
    for (String id : byId.keySet()) {
        Player p = byId.get(id);
        p.setRetired(hasAnyClubSpell.get(id) && !hasOpenClubSpell.get(id));
        players.add(p);
    }
    return players;
}

    private JsonObject getJson(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 429) {
            Thread.sleep(3000);   // asked to slow down: wait 3 seconds, try once more
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        }
        if (response.statusCode() != 200) {
            throw new IOException("HTTP " + response.statusCode());
        }
        return JsonParser.parseString(response.body()).getAsJsonObject();
    }

    private String value(JsonObject row, String field) {
        if (!row.has(field)) {
            return null;
        }
        return row.getAsJsonObject(field).get("value").getAsString();
    }
    
    private String lastPart(String url) {
        return url.substring(url.lastIndexOf('/') + 1);
    }
}