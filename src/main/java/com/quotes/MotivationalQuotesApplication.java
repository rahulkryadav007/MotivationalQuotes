package com.quotes;

import com.quotes.model.Quote;
import com.quotes.model.Quote.Category;
import com.quotes.repository.QuoteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Entry point for the Motivational Quotes Spring Boot Application.
 *
 * On startup, the dataLoader bean pre-populates the database with
 * a set of well-known motivational quotes so the API is ready to use
 * immediately without any manual POST requests.
 */
@SpringBootApplication
public class MotivationalQuotesApplication {

    public static void main(String[] args) {
        SpringApplication.run(MotivationalQuotesApplication.class, args);
    }

    /**
     * Seeds the database with sample quotes on every startup.
     * (Only runs when the table is empty, keeping idempotent re-runs clean.)
     */
    @Bean
    public CommandLineRunner dataLoader(QuoteRepository repo) {
        return args -> {
            if (repo.count() > 0) return; // already seeded

            repo.save(new Quote(
                "Success is not final, failure is not fatal: it is the courage to continue that counts.",
                "Winston Churchill",
                Category.SUCCESS
            ));
            repo.save(new Quote(
                "Believe you can and you're halfway there.",
                "Theodore Roosevelt",
                Category.MOTIVATION
            ));
            repo.save(new Quote(
                "It does not matter how slowly you go as long as you do not stop.",
                "Confucius",
                Category.MOTIVATION
            ));
            repo.save(new Quote(
                "In the middle of every difficulty lies opportunity.",
                "Albert Einstein",
                Category.SUCCESS
            ));
            repo.save(new Quote(
                "Life is what happens when you're busy making other plans.",
                "John Lennon",
                Category.LIFE
            ));
            repo.save(new Quote(
                "The purpose of our lives is to be happy.",
                "Dalai Lama",
                Category.LIFE
            ));
            repo.save(new Quote(
                "Get busy living or get busy dying.",
                "Stephen King",
                Category.MOTIVATION
            ));
            repo.save(new Quote(
                "You only live once, but if you do it right, once is enough.",
                "Mae West",
                Category.LIFE
            ));

            System.out.println("✅  Seeded " + repo.count() + " quotes into the database.");
        };
    }
}
