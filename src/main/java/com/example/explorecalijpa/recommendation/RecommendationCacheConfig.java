package com.example.explorecalijpa.recommendation;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enables Spring's annotation-driven cache management and task scheduling for
 * recommendations.
 */
@Configuration
@EnableCaching
@EnableScheduling
public class RecommendationCacheConfig {

  /**
   * Name shared by every recommendation cache annotation.
   */
  public static final String CACHE_NAME = "topTourRecs";
}
