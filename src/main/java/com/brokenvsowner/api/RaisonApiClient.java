package com.brokenvsowner.api;

import com.brokenvsowner.api.model.*;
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
 * Client pour la plateforme de raisonnement rAIson.
 * Deux appels :
 *   1. getStructure() — GET  /executions/{appId}/latest → récupère facts + options du projet
 *   2. reason()       — POST /executions/{appId}/latest → envoie des facts et reçoit les décisions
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
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
            props.load(fis);
            String key = props.getProperty("raison.api.key");
            if (key == null || key.isBlank()) {
                throw new RuntimeException("raison.api.key not found in " + CONFIG_FILE);
            }
            return key;
        } catch (IOException e) {
            throw new RuntimeException("Cannot read " + CONFIG_FILE + ". Create it from config.properties.example.", e);
        }
    }

    // -------------------------------------------------------------------------
    // STEP 1 — GET : récupérer la structure du projet (facts + options possibles)
    // -------------------------------------------------------------------------

    /**
     * Récupère la structure du projet Raison : les éléments (facts) et les options disponibles.
     * @return RaisonStructure contenant elements et options
     */
    public RaisonStructure getStructure() throws IOException {
        String url = BASE_URL + "/executions/" + appId + "/latest";

        Request request = new Request.Builder()
                .url(url)
                .header("x-api-key", apiKey)
                .get()
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("Erreur API Raison (GET) : " + response.code());
            }
            String body = response.body().string();
            return gson.fromJson(body, RaisonStructure.class);
        }
    }

    // -------------------------------------------------------------------------
    // STEP 2 — POST : envoyer des facts et obtenir les décisions
    // -------------------------------------------------------------------------

    /**
     * Envoie des facts (elements) avec leurs valeurs et les options à tester.
     * Retourne la liste des résultats avec isSolution et explanation pour chaque option.
     *
     * @param elements les facts à soumettre (avec paramètres si nécessaire)
     * @param options  les options dont on veut connaître la vérité
     * @return liste de RaisonResult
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

        System.out.println("[RaisonApiClient] Sending to " + appId + ": " + jsonBody);
        try (Response response = httpClient.newCall(request).execute()) {
            String responseBody = response.body().string();
            if (!response.isSuccessful()) {
                throw new IOException("Raison API error (POST) " + response.code() + ": " + responseBody);
            }

            Type listType = new TypeToken<List<RaisonResult>>(){}.getType();
            return gson.fromJson(responseBody, listType);
        }
    }

    // -------------------------------------------------------------------------
    // Utilitaire : trouver la solution dans les résultats
    // -------------------------------------------------------------------------

    /**
     * Filtre les résultats pour ne retourner que les options qui sont solution.
     */
    public List<RaisonResult> getSolutions(List<RaisonResult> results) {
        return results.stream()
                .filter(RaisonResult::isSolution)
                .toList();
    }
}
