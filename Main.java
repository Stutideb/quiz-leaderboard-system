import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import com.google.gson.*;

public class Main {

    static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    static final String REG_NO = "REGRA2311030010067"; // your reg no

    public static void main(String[] args) throws Exception {

        HttpClient client = HttpClient.newHttpClient();

        // To track unique events
        Set<String> seen = new HashSet<>();

        // To store scores
        Map<String, Integer> scores = new HashMap<>();

        Gson gson = new Gson();

        for (int i = 0; i < 10; i++) {

            String url = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + i;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JsonObject json = gson.fromJson(response.body(), JsonObject.class);
            JsonArray events = json.getAsJsonArray("events");

            for (JsonElement e : events) {
                JsonObject obj = e.getAsJsonObject();

                String roundId = obj.get("roundId").getAsString();
                String participant = obj.get("participant").getAsString();
                int score = obj.get("score").getAsInt();

                String key = roundId + "_" + participant;

                // ONLY process if not seen before
                if (seen.add(key)) {
                    scores.put(participant,
                            scores.getOrDefault(participant, 0) + score);
                }
            }

            // mandatory delay
            Thread.sleep(5000);
        }

        // Sort leaderboard
        List<Map.Entry<String, Integer>> leaderboard = new ArrayList<>(scores.entrySet());
        leaderboard.sort((a, b) -> b.getValue() - a.getValue());

        // Print leaderboard
        System.out.println("Leaderboard:");
        for (Map.Entry<String, Integer> entry : leaderboard) {
            System.out.println(entry.getKey() + " : " + entry.getValue());
        }

        // Prepare JSON
        JsonArray leaderboardJson = new JsonArray();

        int total = 0;

        for (Map.Entry<String, Integer> entry : leaderboard) {
            JsonObject obj = new JsonObject();
            obj.addProperty("participant", entry.getKey());
            obj.addProperty("totalScore", entry.getValue());
            leaderboardJson.add(obj);

            total += entry.getValue();
        }

        JsonObject finalBody = new JsonObject();
        finalBody.addProperty("regNo", REG_NO);
        finalBody.add("leaderboard", leaderboardJson);

        // POST request
        HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/quiz/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(finalBody.toString()))
                .build();

        HttpResponse<String> postResponse = client.send(postRequest, HttpResponse.BodyHandlers.ofString());

        System.out.println("\nSubmission Response:");
        System.out.println(postResponse.body());
    }
}