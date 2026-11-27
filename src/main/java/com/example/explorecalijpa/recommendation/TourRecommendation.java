package com.example.explorecalijpa.recommendation;

/**
 * A tour recommendation returned by the API.
 *
 * @param tourId       tour identifier
 * @param title        tour title
 * @param averageScore average rating across reviews
 * @param reviewCount  number of reviews
 */
public record TourRecommendation(
    Integer tourId,
    String title,
    Double averageScore,
    Long reviewCount
) {
}
