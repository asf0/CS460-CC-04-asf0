package com.example.explorecalijpa.recommendation;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageRequest;

import com.example.explorecalijpa.business.TourPackageService;
import com.example.explorecalijpa.business.TourService;
import com.example.explorecalijpa.model.Tour;
import com.example.explorecalijpa.model.TourRating;
import com.example.explorecalijpa.repo.TourRatingRepository;
import com.example.explorecalijpa.repo.TourRepository;

/**
 * Executes the recommendation JPQL queries against the Flyway-seeded H2
 * database so aggregation, ordering, and customer exclusion are verified
 * end to end.
 */
@DataJpaTest
public class RecommendationRepositoryTest {

  @Autowired
  private TourRatingRepository tourRatingRepository;

  @Autowired
  private TourRepository tourRepository;

  // The main application class field-injects these services on startup.
  @MockBean
  private TourPackageService tourPackageService;

  @MockBean
  private TourService tourService;

  @Test
  void findTopToursOrdersByAverageThenCountThenTitle() {
    // Seed data gives tour 1 an average of 4.0 over 8 reviews and tour 2 an
    // average of 5.0 over 1 review. Tours 3 and 4 each get two 5-star reviews
    // so they tie with each other, which exercises every sort rule.
    rateTour(3, 901, 5);
    rateTour(3, 902, 5);
    rateTour(4, 903, 5);
    rateTour(4, 904, 5);

    List<TourSummary> top = tourRatingRepository.findTopTours(PageRequest.of(0, 4));

    assertThat(top).extracting(TourSummary::getTourId)
        .containsExactly(3, 4, 2, 1);
    assertThat(top.get(0).getAvgScore()).isEqualTo(5.0);
    assertThat(top.get(0).getReviewCount()).isEqualTo(2L);
    // Tie on average and count: "The Death Valley..." sorts before
    // "The Mt. Whitney..." by the title ascending rule.
    assertThat(top.get(0).getTitle()).isEqualTo("The Death Valley Survivor's Trek");
    assertThat(top.get(1).getTitle()).isEqualTo("The Mt. Whitney Climbers Tour");
    assertThat(top.get(3).getAvgScore()).isEqualTo(4.0);
    assertThat(top.get(3).getReviewCount()).isEqualTo(8L);
  }

  @Test
  void findTopToursHonorsLimit() {
    List<TourSummary> top = tourRatingRepository.findTopTours(PageRequest.of(0, 1));

    assertThat(top).hasSize(1);
    // Tour 2 averages 5.0 while tour 1 averages 4.0.
    assertThat(top.get(0).getTourId()).isEqualTo(2);
  }

  @Test
  void findRecommendedForCustomerExcludesToursTheCustomerRated() {
    // Customer 4 rated tour 1 in the seed data.
    List<TourSummary> recommended = tourRatingRepository
        .findRecommendedForCustomer(4, PageRequest.of(0, 10));

    assertThat(recommended).extracting(TourSummary::getTourId)
        .containsExactly(2);
    assertThat(recommended.get(0).getTitle()).isEqualTo("In the Steps of John Muir");
  }

  @Test
  void findRecommendedForCustomerReturnsEveryRatedTourForUnknownCustomer() {
    List<TourSummary> recommended = tourRatingRepository
        .findRecommendedForCustomer(999, PageRequest.of(0, 10));

    assertThat(recommended).extracting(TourSummary::getTourId)
        .containsExactly(2, 1);
  }

  @Test
  void findTopToursReturnsEmptyListWhenNoRatingsExist() {
    tourRatingRepository.deleteAll();

    assertThat(tourRatingRepository.findTopTours(PageRequest.of(0, 5))).isEmpty();
    assertThat(tourRatingRepository
        .findRecommendedForCustomer(4, PageRequest.of(0, 5))).isEmpty();
  }

  private void rateTour(int tourId, int customerId, int score) {
    Tour tour = tourRepository.findById(tourId).orElseThrow();
    tourRatingRepository.save(new TourRating(tour, customerId, score));
  }
}
