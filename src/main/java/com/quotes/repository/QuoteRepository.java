package com.quotes.repository;

import com.quotes.model.Quote;
import com.quotes.model.Quote.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Quote.
 *
 * Extends JpaRepository to inherit:
 *   save(), findById(), findAll(), deleteById(), count(), etc.
 */
@Repository
public interface QuoteRepository extends JpaRepository<Quote, Long> {

    /**
     * Fetch all quotes belonging to a given category.
     * BONUS feature.
     */
    List<Quote> findByCategory(Category category);

    /**
     * Return one random quote using a native SQL expression.
     * Works with H2 and MySQL (both support RAND()).
     */
    @Query(value = "SELECT * FROM quotes ORDER BY RAND() LIMIT 1", nativeQuery = true)
    Optional<Quote> findRandomQuote();
}
