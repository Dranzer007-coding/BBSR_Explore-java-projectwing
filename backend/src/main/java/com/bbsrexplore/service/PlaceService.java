package com.bbsrexplore.service;

import com.bbsrexplore.dto.*;
import com.bbsrexplore.entity.Place;
import com.bbsrexplore.entity.PlaceImage;
import com.bbsrexplore.exception.BadRequestException;
import com.bbsrexplore.exception.ResourceNotFoundException;
import com.bbsrexplore.repository.PlaceImageRepository;
import com.bbsrexplore.repository.PlaceRepository;
import com.bbsrexplore.repository.ReviewRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PlaceService {

    private static final Logger log = LoggerFactory.getLogger(PlaceService.class);

    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 50;

    /** Public sort keys mapped to entity property and default direction. */
    private enum SortKey {
        NAME("placeName", Sort.Direction.ASC),
        RATING("averageRating", Sort.Direction.DESC),
        PRICE("minPrice", Sort.Direction.ASC),
        NEWEST("createdAt", Sort.Direction.DESC);

        private final String property;
        private final Sort.Direction defaultDirection;

        SortKey(String property, Sort.Direction defaultDirection) {
            this.property = property;
            this.defaultDirection = defaultDirection;
        }
    }

    private final PlaceRepository placeRepository;
    private final PlaceImageRepository placeImageRepository;
    private final ReviewRepository reviewRepository;
    private final ObjectMapper objectMapper;

    public PlaceService(PlaceRepository placeRepository,
                        PlaceImageRepository placeImageRepository,
                        ReviewRepository reviewRepository,
                        ObjectMapper objectMapper) {
        this.placeRepository = placeRepository;
        this.placeImageRepository = placeImageRepository;
        this.reviewRepository = reviewRepository;
        this.objectMapper = objectMapper;
    }

    public PageResponse<PlaceSummaryDto> getPlaces(int page, int size, String sort,
                                                   String order, Integer categoryId) {
        if (page < 0) {
            throw new BadRequestException("page must be 0 or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("size must be between 1 and " + MAX_PAGE_SIZE);
        }
        SortKey sortKey = parseSortKey(sort);
        Sort.Direction direction = parseDirection(order, sortKey);

        // placeId as tie-breaker keeps pagination stable
        Sort springSort = Sort.by(direction, sortKey.property)
                .and(Sort.by(Sort.Direction.ASC, "placeId"));
        Pageable pageable = PageRequest.of(page, size, springSort);

        Page<Place> result = categoryId == null
                ? placeRepository.findByActiveTrue(pageable)
                : placeRepository.findByActiveTrueAndCategory_CategoryId(categoryId, pageable);

        List<PlaceSummaryDto> content = summarize(result.getContent());

        return new PageResponse<>(content, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages(),
                result.isFirst(), result.isLast());
    }

    /** Maps places to list items, loading all primary images with a single query. */
    public List<PlaceSummaryDto> summarize(List<Place> places) {
        List<Long> placeIds = places.stream().map(Place::getPlaceId).toList();
        Map<Long, String> primaryImages = placeIds.isEmpty() ? Map.of()
                : placeImageRepository.findByPlace_PlaceIdInAndPrimaryTrue(placeIds).stream()
                        .collect(Collectors.toMap(
                                img -> img.getPlace().getPlaceId(),
                                PlaceImage::getImageUrl,
                                (first, second) -> first));

        return places.stream()
                .map(p -> toSummary(p, primaryImages.get(p.getPlaceId())))
                .toList();
    }

    public PlaceDetailDto getPlaceById(Long id) {
        Place place = placeRepository.findByPlaceIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Place not found with id: " + id));

        List<ImageDto> images = placeImageRepository
                .findByPlace_PlaceIdOrderByPrimaryDescImageIdAsc(id).stream()
                .map(i -> new ImageDto(i.getImageId(), i.getImageUrl(), i.getCaption(),
                        Boolean.TRUE.equals(i.getPrimary())))
                .toList();

        return toDetail(place, images, reviewRepository.countByPlace_PlaceId(id));
    }

    // ---- helpers -------------------------------------------------------

    private SortKey parseSortKey(String sort) {
        try {
            return SortKey.valueOf(sort.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new BadRequestException("sort must be one of: name, rating, price, newest");
        }
    }

    private Sort.Direction parseDirection(String order, SortKey sortKey) {
        if (order == null || order.isBlank()) {
            return sortKey.defaultDirection;
        }
        return Sort.Direction.fromOptionalString(order.trim())
                .orElseThrow(() -> new BadRequestException("order must be 'asc' or 'desc'"));
    }

    private PlaceSummaryDto toSummary(Place p, String primaryImageUrl) {
        return new PlaceSummaryDto(
                p.getPlaceId(),
                p.getPlaceName(),
                p.getCategory().getCategoryId(),
                p.getCategory().getCategoryName(),
                p.getAddress(),
                p.getMinPrice(),
                p.getMaxPrice(),
                p.getAverageRating(),
                primaryImageUrl);
    }

    private PlaceDetailDto toDetail(Place p, List<ImageDto> images, long reviewCount) {
        boolean hasCoordinates = p.getLatitude() != null && p.getLongitude() != null;
        boolean hasPrice = p.getMinPrice() != null || p.getMaxPrice() != null;
        Map<String, Object> hours = parseOpeningHours(p.getOpeningHours());

        return new PlaceDetailDto(
                p.getPlaceId(),
                p.getPlaceName(),
                p.getDescription(),
                new CategoryRefDto(p.getCategory().getCategoryId(), p.getCategory().getCategoryName()),
                new LocationDto(p.getAddress(), p.getLatitude(), p.getLongitude(), hasCoordinates),
                new PriceRangeDto(p.getMinPrice(), p.getMaxPrice(), hasPrice),
                hours,
                hours != null,
                new AmenitiesDto(
                        Boolean.TRUE.equals(p.getWheelchairAccessible()),
                        Boolean.TRUE.equals(p.getHasParking()),
                        Boolean.TRUE.equals(p.getHasRestroom())),
                new ContactDto(
                        blankToNull(p.getContactNumber()), isPresent(p.getContactNumber()),
                        blankToNull(p.getWebsiteUrl()), isPresent(p.getWebsiteUrl())),
                images,
                new RatingSummaryDto(p.getAverageRating(), reviewCount));
    }

    /** opening_hours is stored as JSON text; returns null when unknown or unreadable. */
    private Map<String, Object> parseOpeningHours(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(json);
            if (node.isTextual()) { // tolerate a double-encoded JSON string
                node = objectMapper.readTree(node.asText());
            }
            if (!node.isObject() || node.isEmpty()) {
                return null;
            }
            return objectMapper.convertValue(node, new com.fasterxml.jackson.core.type.TypeReference<LinkedHashMap<String, Object>>() { });
        } catch (JsonProcessingException e) {
            log.warn("Could not parse opening_hours JSON: {}", e.getOriginalMessage());
            return null;
        }
    }

    private static boolean isPresent(String s) {
        return s != null && !s.isBlank();
    }

    private static String blankToNull(String s) {
        return isPresent(s) ? s : null;
    }
}
