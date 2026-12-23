package com.bbsrexplore.repository;
import com.bbsrexplore.entity.RecommendationInteraction;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface RecommendationInteractionRepository extends JpaRepository<RecommendationInteraction, Long> {

    /** Rows of [placeId, interaction count] for the given interaction types since the given time. */
    @Query("select i.place.placeId, count(i) from RecommendationInteraction i "
            + "where i.interactedAt >= :since and i.interactionType in :types "
            + "group by i.place.placeId")
    List<Object[]> countInteractionsSince(@Param("since") LocalDateTime since,
                                          @Param("types") Collection<String> types);
}
