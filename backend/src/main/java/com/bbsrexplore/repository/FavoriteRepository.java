package com.bbsrexplore.repository;
import com.bbsrexplore.entity.Favorite;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    /** Rows of [placeId, number of users who favorited it]. */
    @Query("select f.place.placeId, count(f) from Favorite f group by f.place.placeId")
    List<Object[]> countFavoritesPerPlace();
}
