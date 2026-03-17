package com.quotes.service;

import com.quotes.model.Quote;
import com.quotes.model.Quote.Category;
import com.quotes.repository.QuoteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * QuoteService — Business Logic Layer.
 *
 * Responsibilities:
 *  - Delegate persistence to QuoteRepository
 *  - Encapsulate random-quote selection
 *  - Handle "not found" scenarios with clear exceptions
 */
@Service
public class QuoteService {

    private final QuoteRepository quoteRepository;

    // Constructor injection (preferred over @Autowired field injection)
    public QuoteService(QuoteRepository quoteRepository) {
        this.quoteRepository = quoteRepository;
    }

    // ── Core Endpoints ────────────────────────────────────────────────────────

    /**
     * Returns all quotes stored in the database.
     */
    public List<Quote> getAllQuotes() {
        return quoteRepository.findAll();
    }

    /**
     * Adds a new quote after basic validation.
     */
    public Quote addQuote(Quote quote) {
        // Default category if omitted in request body
        if (quote.getCategory() == null) {
            quote.setCategory(Category.MOTIVATION);
        }
        return quoteRepository.save(quote);
    }

    /**
     * Returns a single random quote.
     * Throws RuntimeException if no quotes exist yet.
     */
    public Quote getRandomQuote() {
        return quoteRepository.findRandomQuote()
                .orElseThrow(() -> new RuntimeException("No quotes found. Please add some quotes first!"));
    }

    // ── BONUS Features ────────────────────────────────────────────────────────

    /**
     * BONUS: Fetch quotes filtered by category.
     */
    public List<Quote> getQuotesByCategory(Category category) {
        return quoteRepository.findByCategory(category);
    }

    /**
     * BONUS: Delete a quote by ID.
     * Throws RuntimeException if the ID does not exist.
     */
    public void deleteQuote(Long id) {
        if (!quoteRepository.existsById(id)) {
            throw new RuntimeException("Quote with id " + id + " not found.");
        }
        quoteRepository.deleteById(id);
    }
}
