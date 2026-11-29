package com.example.explorecalijpa.recommendation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;

import com.example.explorecalijpa.repo.TourRatingRepository;

/**
 * Verifies the recommendation cache wiring: repeated reads are served from
 * the cache and eviction forces a fresh repository query.
 */
@SpringBootTest
public class RecommendationCachingTest {

  @Autowired
  private RecommendationService recommendationService;

  @MockBean
  private TourRatingRepository tourRatingRepository;

  @Test
  void recommendTopNIsCachedUntilEvicted() {
    when(tourRatingRepository.findTopTours(PageRequest.of(0, 5)))
        .thenReturn(List.of(summary(42, "Sunset Kayak Adventure", 4.9, 152L)));

    List<TourRecommendation> first = recommendationService.recommendTopN(5);
    List<TourRecommendation> second = recommendationService.recommendTopN(5);

    assertThat(first).hasSize(1);
    assertThat(first.get(0).tourId()).isEqualTo(42);
    // The second read must come from the cache, not the repository.
    assertThat(second).isEqualTo(first);
    verify(tourRatingRepository, times(1)).findTopTours(PageRequest.of(0, 5));

    recommendationService.evictAll();

    recommendationService.recommendTopN(5);
    verify(tourRatingRepository, times(2)).findTopTours(PageRequest.of(0, 5));
  }

  @Test
  void recommendForCustomerCachesEachCustomerAndEvictsTogether() {
    when(tourRatingRepository.findRecommendedForCustomer(123, PageRequest.of(0, 5)))
        .thenReturn(List.of(summary(18, "Coastal Bike Ride", 4.7, 44L)));
    when(tourRatingRepository.findRecommendedForCustomer(456, PageRequest.of(0, 5)))
        .thenReturn(List.of());

    recommendationService.recommendForCustomer(123, 5);
    // A repeat read for the same customer is a cache hit...
    recommendationService.recommendForCustomer(123, 5);
    // ...but a different customer gets its own cache entry.
    recommendationService.recommendForCustomer(456, 5);

    verify(tourRatingRepository, times(1))
        .findRecommendedForCustomer(123, PageRequest.of(0, 5));
    verify(tourRatingRepository, times(1))
        .findRecommendedForCustomer(456, PageRequest.of(0, 5));

    recommendationService.evictAll();

    recommendationService.recommendForCustomer(123, 5);
    verify(tourRatingRepository, times(2))
        .findRecommendedForCustomer(123, PageRequest.of(0, 5));
  }

  private TourSummary summary(Integer tourId, String title, Double averageScore,
      Long reviewCount) {
    return new TourSummary() {
      @Override
      public Integer getTourId() {
        return tourId;
      }

      @Override
      public String getTitle() {
        return title;
      }

      @Override
      public Double getAvgScore() {
        return averageScore;
      }

      @Override
      public Long getReviewCount() {
        return reviewCount;
      }
    };
  }
}
