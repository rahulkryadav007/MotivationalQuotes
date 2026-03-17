package com.quotes.service;

import com.quotes.model.Quote;
import com.quotes.model.Quote.Category;
import com.quotes.repository.QuoteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuoteServiceTest {

    @Mock
    private QuoteRepository quoteRepository;

    @InjectMocks
    private QuoteService quoteService;

    private Quote sampleQuote;

    @BeforeEach
    void setUp() {
        sampleQuote = new Quote(
            "Success is not final, failure is not fatal.",
            "Winston Churchill",
            Category.SUCCESS
        );
    }

    // ── getRandomQuote ────────────────────────────────────────────────────────

    @Test
    void getRandomQuote_shouldReturnQuote_whenQuotesExist() {
        when(quoteRepository.findRandomQuote()).thenReturn(Optional.of(sampleQuote));

        Quote result = quoteService.getRandomQuote();

        assertThat(result.getAuthor()).isEqualTo("Winston Churchill");
        assertThat(result.getQuote()).contains("Success");
    }

    @Test
    void getRandomQuote_shouldThrow_whenNoQuotesExist() {
        when(quoteRepository.findRandomQuote()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> quoteService.getRandomQuote())
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("No quotes found");
    }

    // ── getAllQuotes ──────────────────────────────────────────────────────────

    @Test
    void getAllQuotes_shouldReturnAllQuotes() {
        Quote q2 = new Quote("Believe you can.", "Roosevelt", Category.MOTIVATION);
        when(quoteRepository.findAll()).thenReturn(List.of(sampleQuote, q2));

        List<Quote> result = quoteService.getAllQuotes();

        assertThat(result).hasSize(2);
    }

    // ── addQuote ──────────────────────────────────────────────────────────────

    @Test
    void addQuote_shouldSaveAndReturn() {
        when(quoteRepository.save(any(Quote.class))).thenReturn(sampleQuote);

        Quote result = quoteService.addQuote(sampleQuote);

        verify(quoteRepository, times(1)).save(sampleQuote);
        assertThat(result.getAuthor()).isEqualTo("Winston Churchill");
    }

    @Test
    void addQuote_shouldDefaultCategoryToMotivation_whenCategoryIsNull() {
        Quote noCategory = new Quote("Some quote", "Someone", null);
        when(quoteRepository.save(any(Quote.class))).thenReturn(noCategory);

        quoteService.addQuote(noCategory);

        assertThat(noCategory.getCategory()).isEqualTo(Category.MOTIVATION);
    }

    // ── deleteQuote ───────────────────────────────────────────────────────────

    @Test
    void deleteQuote_shouldDelete_whenIdExists() {
        when(quoteRepository.existsById(1L)).thenReturn(true);

        quoteService.deleteQuote(1L);

        verify(quoteRepository).deleteById(1L);
    }

    @Test
    void deleteQuote_shouldThrow_whenIdNotFound() {
        when(quoteRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> quoteService.deleteQuote(99L))
            .isInstanceOf(RuntimeException.class)
            .hasMessageContaining("not found");
    }
}
