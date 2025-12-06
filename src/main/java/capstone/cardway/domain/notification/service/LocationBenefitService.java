package capstone.cardway.domain.notification.service;

import capstone.cardway.domain.benefit.domain.entity.Benefit;
import capstone.cardway.domain.card.domain.entity.Card;
import capstone.cardway.domain.card.repository.UserCardRepository;
import capstone.cardway.domain.category.domain.entity.Category;
import capstone.cardway.domain.notification.api.FindPartnerResponse;
import capstone.cardway.domain.notification.api.LocationBenefitDTO;
import capstone.cardway.domain.notification.entity.LocationNotification;
import capstone.cardway.domain.notification.entity.LocationNotificationRepository;
import capstone.cardway.domain.partner.domain.entity.Partner;
import capstone.cardway.domain.partner.repository.PartnerRepository;
import capstone.cardway.domain.user.domain.entity.User;
import capstone.cardway.domain.user.domain.entity.UserCard;
import capstone.cardway.domain.user.repository.UserRepository;
import capstone.cardway.global.exception.exceptions.BusinessException;
import capstone.cardway.global.response.ResponseCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LocationBenefitService {

    private static final int RADIUS_METERS = 30;  // 30m 반경

    private final UserRepository userRepository;
    private final UserCardRepository userCardRepository;
    private final PartnerRepository partnerRepository;
    private final LocationNotificationRepository locationNotificationRepository;
    private final FindPartnerService findPartnerService;

    @Transactional
    public LocationBenefitDTO.Response checkNearbyBenefits(
            Integer userId,
            Double latitude,
            Double longitude) {

        log.info("[LOCATION-BENEFIT] 조회 시작 - userId={}, lat={}, lon={}",
                userId, latitude, longitude);

        // 1. 사용자 조회
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ResponseCode.USER_NOT_FOUND));

        // 2. 사용자 카드 조회 및 메인 카드 우선 정렬
        List<UserCard> userCards = userCardRepository.findByUser(user);

        if (userCards.isEmpty()) {
            log.info("[LOCATION-BENEFIT] 등록된 카드가 없습니다.");
            return buildEmptyResponse();
        }

        // 메인 카드 우선 정렬
        userCards.sort(Comparator.comparing(UserCard::isMain).reversed());

        log.info("[LOCATION-BENEFIT] 사용자 카드 개수: {} (메인 카드 우선)", userCards.size());

        // 3. 사용자 카드의 혜택 카테고리 추출
        Set<String> benefitCategoryCodes = extractBenefitCategoryCodes(userCards);

        log.info("[LOCATION-BENEFIT] 혜택 카테고리: {}", benefitCategoryCodes);

        if (benefitCategoryCodes.isEmpty()) {
            log.info("[LOCATION-BENEFIT] 혜택이 있는 카테고리가 없습니다.");
            return buildEmptyResponse();
        }

        // 4. 카테고리별로 카카오맵 API 호출하여 주변 매장 조회
        List<FindPartnerResponse.Document> nearbyPlaces = new ArrayList<>();

        for (String categoryCode : benefitCategoryCodes) {
            List<FindPartnerResponse.Document> places = findPartnerService.searchPlacesByCategory(
                    latitude, longitude, categoryCode, RADIUS_METERS);
            nearbyPlaces.addAll(places);
        }

        log.info("[LOCATION-BENEFIT] 카카오맵 조회 결과: {}개 장소", nearbyPlaces.size());

        if (nearbyPlaces.isEmpty()) {
            log.info("[LOCATION-BENEFIT] 주변에 매장이 없습니다.");
            return buildEmptyResponse();
        }

        // 5. 카드별로 혜택 매칭 (첫 번째 매칭 발견 시 즉시 반환)
        for (UserCard userCard : userCards) {
            Card card = userCard.getCard();
            List<Benefit> benefits = card.getBenefits();

            log.debug("[LOCATION-BENEFIT] 카드 확인: {}, 혜택 개수: {}",
                    card.getCardName(), benefits.size());

            for (Benefit benefit : benefits) {
                Category benefitCategory = benefit.getCategory();

                if (benefitCategory == null || benefitCategory.getCategoryCode() == null) {
                    continue;
                }

                String categoryCode = benefitCategory.getCategoryCode();

                // 6. 해당 카테고리의 DB Partner 조회
                List<Partner> partners = partnerRepository.findByCategoryCategoryCode(categoryCode);

                // 7. 카카오맵 결과와 DB Partner 매칭
                for (FindPartnerResponse.Document place : nearbyPlaces) {
                    if (!categoryCode.equals(place.getCategoryGroupCode())) {
                        continue;  // 카테고리가 다르면 스킵
                    }

                    String placeName = place.getPlaceName().replace(" ", "");

                    for (Partner partner : partners) {
                        String partnerName = partner.getPartnerName().replace(" ", "");

                        // 이름 매칭 (포함 또는 시작)
                        if (placeName.contains(partnerName) || placeName.startsWith(partnerName)) {

                            log.info("[LOCATION-BENEFIT] 매칭 성공! place={}, partner={}",
                                    place.getPlaceName(), partner.getPartnerName());

                            // 8. 최근 1시간 이내 알림 확인
                            if (hasRecentNotification(user, partner.getPartnerId())) {
                                log.info("[LOCATION-BENEFIT] 최근 1시간 이내 알림 발송됨 - partner: {}",
                                        partner.getPartnerName());
                                continue;
                            }

                            // 9. 거리 계산
                            double distance = parseDistance(place.getDistance());

                            log.info("[LOCATION-BENEFIT] 혜택 매칭 완료! place={}, card={}, distance={}m",
                                    place.getPlaceName(), card.getCardName(),
                                    String.format("%.1f", distance));

                            // 10. 알림 이력 저장
                            saveNotificationHistory(user, partner.getPartnerId(),
                                    partner.getPartnerName(), latitude, longitude);

                            // 11. 응답 생성 및 즉시 반환
                            return buildSuccessResponse(
                                    place, card, benefit, distance, userCard.isMain());
                        }
                    }
                }
            }
        }

        log.info("[LOCATION-BENEFIT] 매칭되는 혜택이 없습니다.");
        return buildEmptyResponse();
    }

    /**
     * 사용자 카드들의 혜택 카테고리 코드를 추출합니다.
     */
    private Set<String> extractBenefitCategoryCodes(List<UserCard> userCards) {
        return userCards.stream()
                .flatMap(uc -> uc.getCard().getBenefits().stream())
                .map(Benefit::getCategory)
                .filter(Objects::nonNull)
                .map(Category::getCategoryCode)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * 최근 1시간 이내 알림 이력 확인
     */
    private boolean hasRecentNotification(User user, Long partnerId) {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        Optional<LocationNotification> recentNotification =
                locationNotificationRepository.findRecentNotification(
                        user, partnerId, oneHourAgo);
        return recentNotification.isPresent();
    }

    /**
     * 알림 이력 저장
     */
    private void saveNotificationHistory(User user, Long partnerId, String partnerName,
                                         Double latitude, Double longitude) {
        LocationNotification notification = LocationNotification.builder()
                .user(user)
                .partnerId(partnerId)
                .partnerName(partnerName)
                .notifiedAt(LocalDateTime.now())
                .latitude(latitude)
                .longitude(longitude)
                .build();

        locationNotificationRepository.save(notification);
        log.info("[LOCATION-BENEFIT] 알림 이력 저장 완료 - partner: {}", partnerName);
    }

    /**
     * 거리 문자열을 double로 파싱
     */
    private double parseDistance(String distanceStr) {
        try {
            return distanceStr != null ? Double.parseDouble(distanceStr) : 0.0;
        } catch (NumberFormatException e) {
            log.warn("[LOCATION-BENEFIT] 거리 파싱 실패: {}", distanceStr);
            return 0.0;
        }
    }

    /**
     * 성공 응답 생성
     */
    private LocationBenefitDTO.Response buildSuccessResponse(
            FindPartnerResponse.Document place,
            Card card,
            Benefit benefit,
            double distance,
            boolean isMainCard) {

        return LocationBenefitDTO.Response.builder()
                .hasAvailableBenefits(true)
                .benefit(LocationBenefitDTO.BenefitMatchInfo.builder()
                        .partnerName(place.getPlaceName())
                        .distance(Math.round(distance * 10.0) / 10.0)
                        .cardName(card.getCardName())
                        .cardImageUrl(card.getCardImageUrl())
                        .benefitTitle(benefit.getBenefitTitle())
                        .benefitComment(benefit.getBenefitComment())
                        .categoryName(benefit.getCategory().getCategoryName())
                        .isMainCard(isMainCard)
                        .build())
                .build();
    }

    /**
     * 빈 응답 생성
     */
    private LocationBenefitDTO.Response buildEmptyResponse() {
        return LocationBenefitDTO.Response.builder()
                .hasAvailableBenefits(false)
                .build();
    }
}
