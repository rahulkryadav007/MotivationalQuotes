package com.quotes.controller;

import com.quotes.model.Quote;
import com.quotes.model.Quote.Category;
import com.quotes.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * QuoteController — REST API Layer.
 *
 * Endpoints:
 *  GET  /quote/random          → random quote
 *  GET  /quotes                → all quotes
 *  POST /quotes                → add a new quote
 *
 * BONUS endpoints:
 *  GET    /quotes/category/{category}  → quotes by category
 *  DELETE /quotes/{id}                 → delete a quote
 */
@RestController
@RequestMapping
public class QuoteController {

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    // ── 1. GET /quote/random ──────────────────────────────────────────────────

    /**
     * Returns one random motivational quote.
     *
     * Example response:
     * {
     *   "quote": "Success is not final, failure is not fatal.",
     *   "author": "Winston Churchill"
     * }
     */
    @GetMapping("/quote/random")
    public ResponseEntity<Quote> getRandomQuote() {
        Quote randomQuote = quoteService.getRandomQuote();
        return ResponseEntity.ok(randomQuote);
    }

    // ── 2. GET /quotes ────────────────────────────────────────────────────────

    /**
     * Returns a list of ALL stored quotes.
     */
    @GetMapping("/quotes")
    public ResponseEntity<List<Quote>> getAllQuotes() {
        List<Quote> quotes = quoteService.getAllQuotes();
        return ResponseEntity.ok(quotes);
    }

    // ── 3. POST /quotes ───────────────────────────────────────────────────────

    /**
     * Adds a new quote.
     *
     * Request body:
     * {
     *   "quote": "Believe you can and you're halfway there.",
     *   "author": "Theodore Roosevelt",
     *   "category": "MOTIVATION"   ← optional, defaults to MOTIVATION
     * }
     *
     * Response: "Quote added successfully"
     */
    @PostMapping("/quotes")
    public ResponseEntity<String> addQuote(@Valid @RequestBody Quote quote) {
        quoteService.addQuote(quote);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Quote added successfully");
    }

    // ── BONUS 1: GET /quotes/category/{category} ──────────────────────────────

    /**
     * BONUS: Filters quotes by category (MOTIVATION | SUCCESS | LIFE).
     *
     * Example: GET /quotes/category/SUCCESS
     */
    @GetMapping("/quotes/category/{category}")
    public ResponseEntity<List<Quote>> getQuotesByCategory(@PathVariable String category) {
        Category cat = Category.valueOf(category.toUpperCase());
        List<Quote> quotes = quoteService.getQuotesByCategory(cat);
        return ResponseEntity.ok(quotes);
    }

    // ── BONUS 2: DELETE /quotes/{id} ─────────────────────────────────────────

    /**
     * BONUS: Deletes the quote with the given ID.
     *
     * Example: DELETE /quotes/3
     */
    @DeleteMapping("/quotes/{id}")
    public ResponseEntity<String> deleteQuote(@PathVariable Long id) {
        quoteService.deleteQuote(id);
        return ResponseEntity.ok("Quote deleted successfully");
    }

    // ── Global Error Handler ─────────────────────────────────────────────────

    /**
     * Catches any RuntimeException thrown by the service layer and
     * returns a 404 with a JSON error body.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", ex.getMessage()));
    }

    /**
     * Handles invalid enum values in the category path variable.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "Invalid category. Use: MOTIVATION, SUCCESS, or LIFE"));
    }
}
