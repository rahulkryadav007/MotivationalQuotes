package com.quotes.controller;

import com.quotes.model.Quote;
import com.quotes.model.Quote.Category;
import com.quotes.service.AIQuoteGeneratorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * AIQuoteController
 *
 * Endpoint:
 *   POST /quotes/generate              → generate quote (random category)
 *   POST /quotes/generate?category=SUCCESS → generate quote for specific category
 */
@RestController
@RequestMapping("/quotes")
public class AIQuoteController {

    private final AIQuoteGeneratorService aiQuoteGeneratorService;

    public AIQuoteController(AIQuoteGeneratorService aiQuoteGeneratorService) {
        this.aiQuoteGeneratorService = aiQuoteGeneratorService;
    }

    /**
     * Generates a brand-new AI quote, saves to DB, and returns it.
     *
     * Example:
     *   POST /quotes/generate
     *   POST /quotes/generate?category=SUCCESS
     */
    @PostMapping("/generate")
    public ResponseEntity<?> generateQuote(
            @RequestParam(required = false) String category) {
        try {
            Category cat = (category != null) ? Category.valueOf(category.toUpperCase()) : null;
            Quote generated = aiQuoteGeneratorService.generateAndSave(cat);
            return ResponseEntity.ok(generated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Invalid category. Use: MOTIVATION, SUCCESS, or LIFE"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "Failed to generate quote: " + e.getMessage()));
        }
    }
}
