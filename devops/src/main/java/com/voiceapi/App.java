package com.voiceapi;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.asynchttpclient.AsyncHttpClient;
import org.asynchttpclient.DefaultAsyncHttpClient;
import org.asynchttpclient.Response;

/**
 * Voice API Client Application
 * 
 * Makes a POST request to the YourVoic text-to-speech API
 * using AsyncHttpClient to generate speech from text.
 */
public class App {

    // API endpoint
    private static final String API_URL = "https://yourvoic.com/api/generate";

    public static void main(String[] args) {
        System.out.println("=== YourVoic Text-to-Speech API Client ===\n");

        // Default values
        String text = "This speaker speaks with an English-US accent.:\ngfgfgf";
        String voice = "Zephyr";
        String language = "en-US";

        // Allow overriding via command-line arguments
        if (args.length >= 1) text = args[0];
        if (args.length >= 2) voice = args[1];
        if (args.length >= 3) language = args[2];

        // Build the JSON request body
        VoiceRequest request = new VoiceRequest(text, voice, language);
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        String jsonBody = gson.toJson(request);

        System.out.println("Request Body:");
        System.out.println(jsonBody);
        System.out.println();

        // Create AsyncHttpClient and make the request
        AsyncHttpClient client = new DefaultAsyncHttpClient();

        System.out.println("Sending request to " + API_URL + " ...\n");

        client.prepare("POST", API_URL)
                .setHeader("Content-Type", "application/json")
                .setBody(jsonBody)
                .execute()
                .toCompletableFuture()
                .thenAccept((Response response) -> {
                    System.out.println("=== Response ===");
                    System.out.println("Status Code : " + response.getStatusCode());
                    System.out.println("Status Text : " + response.getStatusText());
                    System.out.println("Content-Type: " + response.getContentType());
                    System.out.println();
                    System.out.println("Response Body:");
                    System.out.println(response.getResponseBody());
                })
                .exceptionally(throwable -> {
                    System.err.println("Request failed: " + throwable.getMessage());
                    throwable.printStackTrace();
                    return null;
                })
                .join();

        try {
            client.close();
        } catch (Exception e) {
            System.err.println("Error closing client: " + e.getMessage());
        }

        System.out.println("\n=== Done ===");
    }
}
