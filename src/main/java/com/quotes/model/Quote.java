package com.quotes.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/**
 * Quote Entity — maps to the "quotes" table in the database.
 *
 * Bonus features included:
 *  - category  (e.g. MOTIVATION, SUCCESS, LIFE)
 */
@Entity
@Table(name = "quotes")
public class Quote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Quote text must not be blank")
    @Column(nullable = false, length = 1000)
    private String quote;

    @NotBlank(message = "Author must not be blank")
    @Column(nullable = false)
    private String author;

    /**
     * BONUS: Quote category.
     * Defaults to MOTIVATION if not provided.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category = Category.MOTIVATION;

    // ── Constructors ─────────────────────────────────────────────────────────

    public Quote() {}

    public Quote(String quote, String author, Category category) {
        this.quote    = quote;
        this.author   = author;
        this.category = category;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public Long getId()           { return id; }
    public void setId(Long id)    { this.id = id; }

    public String getQuote()               { return quote; }
    public void   setQuote(String quote)   { this.quote = quote; }

    public String getAuthor()              { return author; }
    public void   setAuthor(String author) { this.author = author; }

    public Category getCategory()                  { return category; }
    public void     setCategory(Category category) { this.category = category; }

    // ── Inner Enum ────────────────────────────────────────────────────────────

    /**
     * BONUS: Supported quote categories.
     */
    public enum Category {
        MOTIVATION,
        SUCCESS,
        LIFE
    }
}
