package com.example.explorecalijpa.recommendation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import com.example.explorecalijpa.repo.TourRatingRepository;

@ExtendWith(MockitoExtension.class)
public class RecommendationServiceTest {

  @Mock
  private TourRatingRepository repository;

  @InjectMocks
  private RecommendationService service;

  @Test
  void recommendTopNMapsProjectionFieldsAndPreservesOrder() {
    when(repository.findTopTours(PageRequest.of(0, 5)))
        .thenReturn(List.of(
            summary(42, "Sunset Kayak Adventure", 4.9, 152L),
            summary(7, "Redwood Hike", 4.8, 87L)));

    List<TourRecommendation> recommendations = service.recommendTopN(5);

    assertThat(recommendations).containsExactly(
        new TourRecommendation(42, "Sunset Kayak Adventure", 4.9, 152L),
        new TourRecommendation(7, "Redwood Hike", 4.8, 87L));
    verify(repository).findTopTours(PageRequest.of(0, 5));
    verifyNoMoreInteractions(repository);
  }

  @Test
  void recommendTopNReturnsEmptyListWhenNoRatingsExist() {
    when(repository.findTopTours(PageRequest.of(0, 5))).thenReturn(List.of());

    assertThat(service.recommendTopN(5)).isEmpty();

    verify(repository).findTopTours(PageRequest.of(0, 5));
  }

  @Test
  void recommendForCustomerMapsProjectionFieldsAndPreservesOrder() {
    when(repository.findRecommendedForCustomer(123, PageRequest.of(0, 5)))
        .thenReturn(List.of(
            summary(18, "Coastal Bike Ride", 4.7, 44L),
            summary(25, "Wine Country Day Trip", 4.6, 62L)));

    List<TourRecommendation> recommendations = service.recommendForCustomer(123, 5);

    assertThat(recommendations).containsExactly(
        new TourRecommendation(18, "Coastal Bike Ride", 4.7, 44L),
        new TourRecommendation(25, "Wine Country Day Trip", 4.6, 62L));
    verify(repository).findRecommendedForCustomer(123, PageRequest.of(0, 5));
    verifyNoMoreInteractions(repository);
  }

  @Test
  void recommendForCustomerReturnsEmptyListWhenCustomerRatedEverything() {
    when(repository.findRecommendedForCustomer(123, PageRequest.of(0, 5)))
        .thenReturn(List.of());

    assertThat(service.recommendForCustomer(123, 5)).isEmpty();

    verify(repository).findRecommendedForCustomer(123, PageRequest.of(0, 5));
  }

  @Test
  void recommendForCustomerUsesRequestedLimit() {
    when(repository.findRecommendedForCustomer(123, PageRequest.of(0, 2)))
        .thenReturn(List.of());

    service.recommendForCustomer(123, 2);

    verify(repository).findRecommendedForCustomer(123, PageRequest.of(0, 2));
  }

  private TourSummary summary(Integer tourId, String title, Double averageScore, Long reviewCount) {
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
