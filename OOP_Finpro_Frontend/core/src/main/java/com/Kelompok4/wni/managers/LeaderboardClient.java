
package com.Kelompok4.wni.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

public class LeaderboardClient {

    private static final String API_URL =
        "https://wni-simulator-production-7c889aec.up.railway.app/api/scores";

    public interface Callback {
        void onSuccess(Array<ScoreEntry> scores);
        void onFailure(String message);
    }

    public static class ScoreEntry {
        public String username;
        public int highestScore;
        public int balance;
        public float elapsedTime;
    }

    public interface SubmitCallback {
        void onSuccess(String response);
        void onFailure(String message);
    }

    private static class ScorePayload {
        public String username;
        public int highestScore;
        public int balance;
        public float elapsedTime;
    }

    public void submitScore(

        String username,
        int highestScore,
        int balance,
        float elapsedTime,
        SubmitCallback callback
    ){
        // Validasi username.
        if (username == null || username.trim().isEmpty()) {
            callback.onFailure("Username tidak boleh kosong.");
            return;
        }

        String validUsername = username.trim();

        if (validUsername.length() > 20) {
            callback.onFailure(
                "Username maksimal 20 karakter. Panjang saat ini: "
                    + validUsername.length()
            );
            return;
        }

        // Validasi score.
        if (highestScore < 0) {
            callback.onFailure("Score tidak boleh negatif.");
            return;
        }

        ScorePayload payload = new ScorePayload();

        payload.username = username;
        payload.highestScore = highestScore;
        payload.balance = balance;
        payload.elapsedTime = elapsedTime;

        Gdx.app.log("Leaderboard", "Mengirim data:");
        Gdx.app.log("Leaderboard", "Username: " + validUsername);
        Gdx.app.log("Leaderboard", "Username length: " + validUsername.length());
        Gdx.app.log("Leaderboard", "Score: " + highestScore);
        Gdx.app.log("Leaderboard", "Balance: " + balance);
        Gdx.app.log("Leaderboard", "Elapsed Time: " + elapsedTime);

        Json json = new Json();

        // Gunakan format JSON standar.
        json.setOutputType(JsonWriter.OutputType.json);

        String requestBody = json.toJson(payload);

        Gdx.app.log("Leaderboard", "Request JSON: " + requestBody);

        Net.HttpRequest request =
            new Net.HttpRequest(Net.HttpMethods.POST);

        request.setUrl(API_URL);
        request.setHeader("Content-Type", "application/json");
        request.setContent(requestBody);
        request.setTimeOut(10000);

        Gdx.net.sendHttpRequest(
            request,
            new Net.HttpResponseListener() {

                @Override
                public void handleHttpResponse(
                    Net.HttpResponse response
                ) {
                    String body = response.getResultAsString();
                    int status = response.getStatus().getStatusCode();

                    Gdx.app.postRunnable(() -> {
                        if (status >= 200 && status < 300) {
                            callback.onSuccess(body);
                        } else {
                            callback.onFailure(
                                "HTTP " + status + ": " + body
                            );
                        }
                    });
                }

                @Override
                public void failed(Throwable t) {
                    Gdx.app.postRunnable(() ->
                        callback.onFailure(t.getMessage())
                    );
                }

                @Override
                public void cancelled() {
                    Gdx.app.postRunnable(() ->
                        callback.onFailure("Request dibatalkan.")
                    );
                }
            }
        );
    }

    public void fetchScores(Callback callback) {

        Net.HttpRequest request =
            new Net.HttpRequest(Net.HttpMethods.GET);

        request.setUrl(API_URL);
        request.setTimeOut(10000);

        Gdx.net.sendHttpRequest(
            request,
            new Net.HttpResponseListener() {

                @Override
                public void handleHttpResponse(
                    Net.HttpResponse response
                ) {
                    String body = response.getResultAsString();

                    int status =
                        response.getStatus().getStatusCode();

                    Gdx.app.postRunnable(() -> {

                        if (status < 200 || status >= 300) {
                            callback.onFailure(
                                "HTTP Error: " + status
                            );
                            return;
                        }

                        try {
                            JsonValue root =
                                new JsonReader().parse(body);

                            Array<ScoreEntry> result =
                                new Array<>();

                            if (!root.isArray()) {
                                throw new IllegalArgumentException(
                                    "Format JSON bukan array."
                                );
                            }

                            for (
                                JsonValue item = root.child;
                                item != null;
                                item = item.next
                            ) {
                                ScoreEntry entry =
                                    new ScoreEntry();

                                entry.username =
                                    item.getString(
                                        "username",
                                        "Unknown"
                                    );

                                entry.highestScore =
                                    item.getInt(
                                        "highestScore",
                                        0
                                    );

                                entry.balance =
                                    item.getInt(
                                        "balance",
                                        0
                                    );

                                entry.elapsedTime =
                                    item.getFloat(
                                        "elapsedTime",
                                        0f
                                    );

                                result.add(entry);
                            }

                            callback.onSuccess(result);

                        } catch (Exception e) {
                            callback.onFailure(
                                "Gagal membaca data: "
                                    + e.getMessage()
                            );
                        }
                    });
                }

                @Override
                public void failed(Throwable t) {
                    Gdx.app.postRunnable(() ->
                        callback.onFailure(
                            "Koneksi gagal: " + t.getMessage()
                        )
                    );
                }

                @Override
                public void cancelled() {
                    Gdx.app.postRunnable(() ->
                        callback.onFailure(
                            "Request dibatalkan."
                        )
                    );
                }
            }
        );
    }
}
