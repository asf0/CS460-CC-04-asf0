package com.example.explorecalijpa.recommendation;

import java.util.List;

import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.explorecalijpa.repo.TourRatingRepository;

/**
 * Builds tour recommendations from rating aggregates.
 */
@Service
@CacheConfig(cacheNames = RecommendationCacheConfig.CACHE_NAME)
public class RecommendationService {

  private final TourRatingRepository tourRatingRepository;

  /**
   * Construct the recommendation service.
   *
   * @param tourRatingRepository repository used to query rating aggregates
   */
  public RecommendationService(TourRatingRepository tourRatingRepository) {
    this.tourRatingRepository = tourRatingRepository;
  }

  /**
   * Return the top-rated tours across all customers.
   *
   * @param limit maximum number of recommendations
   * @return recommendations ordered by average score, review count, and title
   */
  @Cacheable(key = "'top:' + #limit")
  @Transactional(readOnly = true)
  public List<TourRecommendation> recommendTopN(int limit) {
    return tourRatingRepository.findTopTours(PageRequest.of(0, limit))
        .stream()
        .map(this::toDto)
        .toList();
  }

  /**
   * Return the top-rated tours the customer has not rated yet.
   *
   * @param customerId customer identifier
   * @param limit      maximum number of recommendations
   * @return recommendations ordered by average score, review count, and title
   */
  @Cacheable(key = "'cust:' + #customerId + ':' + #limit")
  @Transactional(readOnly = true)
  public List<TourRecommendation> recommendForCustomer(int customerId, int limit) {
    return tourRatingRepository
        .findRecommendedForCustomer(customerId, PageRequest.of(0, limit))
        .stream()
        .map(this::toDto)
        .toList();
  }

  /**
   * Clear all cached recommendations. Runs on demand from the cache
   * management endpoint and automatically every ten minutes.
   */
  @Scheduled(fixedDelay = 600_000)
  @CacheEvict(allEntries = true)
  public void evictAll() {
    // The annotations clear the cache; no work is needed here.
  }

  private TourRecommendation toDto(TourSummary summary) {
    return new TourRecommendation(
        summary.getTourId(),
        summary.getTitle(),
        summary.getAvgScore(),
        summary.getReviewCount());
  }
}
