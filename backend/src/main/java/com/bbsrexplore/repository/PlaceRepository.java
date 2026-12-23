package com.bbsrexplore.repository;

import com.bbsrexplore.entity.Place;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PlaceRepository extends JpaRepository<Place, Long>, JpaSpecificationExecutor<Place> {
    @EntityGraph(attributePaths = "category")
    Page<Place> findByActiveTrue(Pageable pageable);
    @EntityGraph(attributePaths = "category")
    Page<Place> findByActiveTrueAndCategory_CategoryId(Integer categoryId, Pageable pageable);
    @EntityGraph(attributePaths = "category")
    Optional<Place> findByPlaceIdAndActiveTrue(Long placeId);
    @EntityGraph(attributePaths = "category")
    List<Place> findAllByActiveTrue();
    @EntityGraph(attributePaths = "category")
    List<Place> findByActiveTrueAndHiddenGemTrue();
}
