package com.example.explorecalijpa.recommendation;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * REST API for tour recommendations.
 */
@RestController
@RequestMapping("/recommendations")
@Validated
@Tag(name = "Recommendations", description = "Tour Recommendation API")
public class RecommendationController {

  private final RecommendationService service;

  /**
   * Construct the recommendation controller.
   *
   * @param service recommendation service
   */
  public RecommendationController(RecommendationService service) {
    this.service = service;
  }

  /**
   * Get the top-rated tours across the whole system.
   *
   * @param limit number of recommendations to return
   * @return recommendations ordered by average score, review count, and title
   */
  @Operation(summary = "Get Top N Tour Recommendations")
  @GetMapping("/top/{limit}")
  public List<TourRecommendation> top(
      @PathVariable("limit") @Min(1) @Max(100) int limit) {
    return service.recommendTopN(limit);
  }

  /**
   * Get tours the customer has not rated yet.
   *
   * @param customerId customer identifier
   * @param limit      number of recommendations to return (default 5)
   * @return recommendations ordered by average score, review count, and title
   */
  @Operation(summary = "Get Recommendations for a Customer")
  @GetMapping("/customer/{customerId}")
  public List<TourRecommendation> forCustomer(
      @PathVariable("customerId") @Min(1) int customerId,
      @RequestParam(name = "limit", defaultValue = "5") @Min(1) @Max(100) int limit) {
    return service.recommendForCustomer(customerId, limit);
  }

  /**
   * Clear all cached recommendations.
   */
  @Operation(summary = "Clear Cached Recommendations")
  @DeleteMapping("/cache")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void clearCache() {
    service.evictAll();
  }
}
