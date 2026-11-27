package com.example.explorecalijpa.recommendation;

/**
 * Projection for rating aggregates used to build tour recommendations.
 */
public interface TourSummary {

  /**
   * Return the tour identifier.
   *
   * @return tour identifier
   */
  Integer getTourId();

  /**
   * Return the tour title.
   *
   * @return tour title
   */
  String getTitle();

  /**
   * Return the average rating score.
   *
   * @return average rating score
   */
  Double getAvgScore();

  /**
   * Return the number of ratings.
   *
   * @return number of ratings
   */
  Long getReviewCount();
}
