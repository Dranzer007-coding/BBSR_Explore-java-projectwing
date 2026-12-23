package com.bbsrexplore.repository;

import com.bbsrexplore.entity.Review;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    long countByPlace_PlaceId(Long placeId);

    /** Rows of [placeId, average rating, review count] for reviews written since the given time. */
    @Query("select r.place.placeId, avg(r.rating), count(r) from Review r "
            + "where r.createdAt >= :since group by r.place.placeId")
    List<Object[]> findRecentRatingStats(@Param("since") LocalDateTime since);

    /** Rows of [placeId, total review count]. */
    @Query("select r.place.placeId, count(r) from Review r group by r.place.placeId")
    List<Object[]> countReviewsPerPlace();
}
