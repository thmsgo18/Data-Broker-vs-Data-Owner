package com.brokervsowner.api;

import com.brokervsowner.api.model.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import okhttp3.*;

import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * HTTP client for the rAIson reasoning platform.
 * Sends facts and options via POST to /executions/{appId}/latest and returns the reasoning results.
 */
public class RaisonApiClient {

    private static final String BASE_URL = "https://api.ai-raison.com";
    private static final String CONFIG_FILE = "config.properties";

    private final String appId;
    private final String apiKey;
    private final OkHttpClient httpClient;
    private final Gson gson;

    public RaisonApiClient(String appId) {
        this.appId = appId;
        this.apiKey = loadApiKey();
        this.httpClient = new OkHttpClient();
        this.gson = new Gson();
    }

    private static String loadApiKey() {
        return loadProperty("raison.api.key");
    }

    public static String loadProperty(String key) {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
            String value = props.getProperty(key);
            if (value == null || value.isBlank()) {
                throw new RuntimeException(key + " not found in " + CONFIG_FILE);
            }
            return value;
        } catch (IOException e) {
            throw new RuntimeException("Cannot read " + CONFIG_FILE + ". Create it from config.properties.example.", e);
        }
    }

    /**
     * Submits facts and options to Raison via POST and returns the reasoning results.
     *
     * @param elements facts to submit (with parameters if needed)
     * @param options  options to evaluate
     * @return one {@link RaisonResult} per option, indicating whether it is a solution
     * @throws IOException on HTTP or network error
     */
    public List<RaisonResult> reason(List<RaisonElement> elements, List<RaisonOption> options) throws IOException {
        String url = BASE_URL + "/executions/" + appId + "/latest";

        Map<String, Object> bodyMap = new HashMap<>();
        bodyMap.put("elements", elements);
        bodyMap.put("options", options);
        String jsonBody = gson.toJson(bodyMap);

        RequestBody body = RequestBody.create(
                jsonBody,
                MediaType.parse("application/json")
        );

        Request request = new Request.Builder()
                .url(url)
                .header("x-api-key", apiKey)
                .post(body)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body().string();
            if (!response.isSuccessful()) {
                throw new IOException("Raison API error (POST) " + response.code() + ": " + responseBody);
            }

            Type listType = new TypeToken<List<RaisonResult>>(){}.getType();
            return gson.fromJson(responseBody, listType);
        }
    }

}
