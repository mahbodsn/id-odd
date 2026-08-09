package io.github.mahbodsn.isodd;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;
import java.util.Objects;

/**
 * Asks a large language model whether a number is odd, instead of computing {@code n % 2 != 0}.
 *
 * <p>Backed by Groq's free-tier, OpenAI-compatible chat completions API. Sign up for a free
 * API key at <a href="https://console.groq.com">console.groq.com</a> and pass it to the
 * constructor.
 */
public final class IsOddAi {

    private static final String DEFAULT_BASE_URL = "https://api.groq.com/openai/v1/chat/completions";
    private static final String DEFAULT_MODEL = "llama-3.1-8b-instant";
    private static final String SYSTEM_PROMPT =
            "You are a strict number classifier. Given an integer from the user, respond with "
                    + "exactly one word and nothing else: \"true\" if the number is odd, or "
                    + "\"false\" if the number is even.";

    private final String apiKey;
    private final String baseUrl;
    private final String model;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public IsOddAi(String apiKey) {
        this(apiKey, DEFAULT_MODEL, DEFAULT_BASE_URL);
    }

    public IsOddAi(String apiKey, String model) {
        this(apiKey, model, DEFAULT_BASE_URL);
    }

    public IsOddAi(String apiKey, String model, String baseUrl) {
        this.apiKey = Objects.requireNonNull(apiKey, "apiKey must not be null");
        this.model = Objects.requireNonNull(model, "model must not be null");
        this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl must not be null");
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    /**
     * Asks the AI whether {@code number} is odd.
     *
     * @throws IOException          if the request fails or the API returns a non-2xx response
     * @throws InterruptedException if the calling thread is interrupted while waiting
     * @throws IllegalStateException if the AI's answer cannot be parsed as true/false
     */
    public boolean isOdd(long number) throws IOException, InterruptedException {
        String requestBody = buildRequestBody(number);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() / 100 != 2) {
            throw new IOException("AI request failed with status " + response.statusCode()
                    + ": " + response.body());
        }

        String content = extractContent(response.body());
        return parseVerdict(content);
    }

    private String buildRequestBody(long number) throws IOException {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("model", model);
        root.put("temperature", 0);

        ArrayNode messages = root.putArray("messages");

        ObjectNode systemMessage = messages.addObject();
        systemMessage.put("role", "system");
        systemMessage.put("content", SYSTEM_PROMPT);

        ObjectNode userMessage = messages.addObject();
        userMessage.put("role", "user");
        userMessage.put("content", String.valueOf(number));

        return objectMapper.writeValueAsString(root);
    }

    private String extractContent(String responseBody) throws IOException {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode content = root.path("choices").path(0).path("message").path("content");
        if (content.isMissingNode() || content.isNull()) {
            throw new IOException("AI response did not contain a message: " + responseBody);
        }
        return content.asText();
    }

    /** Package-private for testing: parses a free-form AI answer into a boolean verdict. */
    static boolean parseVerdict(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalStateException("AI returned an empty response");
        }

        String normalized = content.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
        boolean saysOdd = normalized.contains("true") || normalized.contains("odd");
        boolean saysEven = normalized.contains("false") || normalized.contains("even");

        if (saysOdd && !saysEven) {
            return true;
        }
        if (saysEven && !saysOdd) {
            return false;
        }
        throw new IllegalStateException("Could not parse AI response as odd/even: \"" + content + "\"");
    }
}
