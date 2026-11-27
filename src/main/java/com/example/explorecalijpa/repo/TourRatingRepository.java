package com.example.explorecalijpa.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.example.explorecalijpa.model.TourRating;
import com.example.explorecalijpa.recommendation.TourSummary;

/**
 * Tour Rating Repository Interface.
 *
 * Created by Mary Ellen Bowman
 */
@RepositoryRestResource(exported = false)
public interface TourRatingRepository extends JpaRepository<TourRating, Integer> {

  /**
   * Find all tours ranked by average score, review count, and title.
   *
   * @param pageable page parameters used to enforce the limit
   * @return the top-rated tours as lightweight projections
   */
  @Query("""
       select tr.tour.id as tourId,
              tr.tour.title as title,
              avg(tr.score)  as avgScore,
              count(tr.id)   as reviewCount
       from TourRating tr
       group by tr.tour.id, tr.tour.title
       order by avg(tr.score) desc, count(tr.id) desc, tr.tour.title asc
    """)
  List<TourSummary> findTopTours(Pageable pageable);

  /**
   * Find tours the given customer has not rated yet, ranked like
   * {@link #findTopTours(Pageable)}.
   *
   * @param customerId customer identifier
   * @param pageable   page parameters used to enforce the limit
   * @return the recommended tours as lightweight projections
   */
  @Query("""
       select tr.tour.id as tourId,
              tr.tour.title as title,
              avg(tr.score)  as avgScore,
              count(tr.id)   as reviewCount
       from TourRating tr
       where tr.tour.id not in (
           select r.tour.id from TourRating r where r.customerId = :customerId
       )
       group by tr.tour.id, tr.tour.title
       order by avg(tr.score) desc, count(tr.id) desc, tr.tour.title asc
    """)
  List<TourSummary> findRecommendedForCustomer(@Param("customerId") int customerId,
      Pageable pageable);

  /**
   * Lookup all the TourRatings for a tour.
   *
   * @param tourId is the tour Identifier
   * @return a List of any found TourRatings
   */
  List<TourRating> findByTourId(Integer tourId);

  /**
   * Lookup a TourRating by the TourId and Customer Id.
   *
   * @param tourId     tour identifier
   * @param customerId customer identifier
   * @return TourRating if found, null otherwise.
   */
  Optional<TourRating> findByTourIdAndCustomerId(Integer tourId, Integer customerId);
}
