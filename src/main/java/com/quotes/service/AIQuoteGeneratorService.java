package com.quotes.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quotes.model.Quote;
import com.quotes.model.Quote.Category;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * AIQuoteGeneratorService
 *
 * Calls the Anthropic Claude API to generate a brand-new motivational quote,
 * then saves it to the database via QuoteService so it's persisted forever.
 */
@Service
public class AIQuoteGeneratorService {

    private final QuoteService quoteService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Value("${anthropic.api.key}")
    private String apiKey;

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String MODEL   = "claude-opus-4-6";

    public AIQuoteGeneratorService(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    /**
     * Generates a fresh motivational quote using Claude AI,
     * saves it to MySQL, and returns it.
     *
     * @param category optional category hint (null = random category)
     */
    public Quote generateAndSave(Category category) throws Exception {

        String categoryHint = (category != null) ? category.name() : "any (MOTIVATION, SUCCESS, or LIFE)";

        String prompt = """
            Generate a unique, original motivational quote.
            Category: %s

            Rules:
            - Must be an ORIGINAL quote, not a famous existing quote
            - Inspiring, concise (max 20 words)
            - Must feel authentic and human

            Respond ONLY in this exact JSON format, no extra text:
            {
              "quote": "your generated quote here",
              "author": "AI Generated",
              "category": "MOTIVATION"
            }
            category value must be one of: MOTIVATION, SUCCESS, LIFE
            """.formatted(categoryHint);

        String requestBody = objectMapper.writeValueAsString(new java.util.LinkedHashMap<>() {{
            put("model", MODEL);
            put("max_tokens", 200);
            put("messages", java.util.List.of(
                new java.util.LinkedHashMap<>() {{
                    put("role", "user");
                    put("content", prompt);
                }}
            ));
        }});

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(API_URL))
            .header("Content-Type", "application/json")
            .header("x-api-key", apiKey)
            .header("anthropic-version", "2023-06-01")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Anthropic API error: " + response.statusCode() + " - " + response.body());
        }

        // Parse Claude's response
        JsonNode root    = objectMapper.readTree(response.body());
        String   content = root.path("content").get(0).path("text").asText().trim();

        // Strip markdown code fences if present
        content = content.replaceAll("```json|```", "").trim();

        JsonNode quoteJson = objectMapper.readTree(content);

        Quote quote = new Quote();
        quote.setQuote(quoteJson.path("quote").asText());
        quote.setAuthor(quoteJson.path("author").asText("AI Generated"));

        String cat = quoteJson.path("category").asText("MOTIVATION");
        quote.setCategory(Category.valueOf(cat.toUpperCase()));

        // Save to MySQL and return
        return quoteService.addQuote(quote);
    }
}
