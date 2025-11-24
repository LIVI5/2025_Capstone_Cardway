package capstone.cardway.domain.partner.service;

import capstone.cardway.domain.benefit.domain.entity.Benefit;
import capstone.cardway.domain.benefit.repository.BenefitRepository;
import capstone.cardway.domain.card.repository.CardRepository;
import capstone.cardway.domain.card.repository.UserCardRepository;
import capstone.cardway.domain.partner.api.dto.PartnerDto;
import capstone.cardway.domain.partner.api.dto.req.PartnerSearchRequest;
import capstone.cardway.domain.partner.api.dto.res.PartnerSearchResponse;
import capstone.cardway.domain.partner.api.dto.res.PartnerResponse;
import capstone.cardway.domain.partner.domain.entity.Partner;
import capstone.cardway.domain.partner.repository.PartnerRepository;
import capstone.cardway.domain.user.domain.entity.User;
import capstone.cardway.domain.user.domain.entity.UserCard;
import capstone.cardway.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PartnerService {
    private static final Logger log = LoggerFactory.getLogger(PartnerService.class);
    @Value("${kakao.map.api-key}")
    private String apiKey;

    @Value("${kakao.map.api-url}")
    private String apiUrl;

    private final RestTemplate restTemplate;
    private final PartnerRepository partnerRepository;
    private final UserRepository userRepository;
    private final BenefitRepository benefitRepository;
    private final UserCardRepository userCardRepository;

    @Transactional
    public List<PartnerDto> getPartnersForUserBenefits(int userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        List<PartnerDto> partnerDtoList = partnerRepository.findPartnersWithBenefitsByUser(user);
        log.info("파트너 DTO 수: {}", partnerDtoList.size());

        return partnerDtoList;
    }

    @Transactional(readOnly = true)
    public List<PartnerResponse> findNearbyBenefitPartners(int userId, PartnerSearchRequest request) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        List<PartnerDto> partnerNameList = getPartnersForUserBenefits(userId);
        if (partnerNameList.isEmpty()) {
            return Collections.emptyList();
        }

        UserCard mainCard = userCardRepository.findByUserAndIsMainTrue(user)
                .orElseThrow(()-> new IllegalArgumentException("Main Card not found"));
        log.info("메인 카드 연결");

        List<Benefit> benefits = benefitRepository.findAllByCard(mainCard.getCard());
        if (benefits.isEmpty()) {
            log.warn("메인 카드({})에 대한 혜택 정보가 없습니다.", mainCard.getCard().getCardName());
            return Collections.emptyList();
        }

        Map<String, List<String>> benefitMap = benefits.stream()
                .collect(Collectors.groupingBy(
                        benefit -> benefit.getCategory().getCategoryCode(), // Category 엔티티의 CategoryCode 사용
                        Collectors.mapping(Benefit::getBenefitComment, Collectors.toList())
                ));

        List<PartnerResponse> result = new ArrayList<>();
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "KakaoAK " + apiKey);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        for (PartnerDto partnerDto : partnerNameList) {
            String query = partnerDto.getPartnerName();
            String categoryCode = partnerDto.getCategoryCode();
            log.info("파트너 이름: {}", query);

            List<String> benefitComments = benefitMap.getOrDefault(categoryCode, Collections.emptyList());

            // 혜택이 없거나 매칭되지 않으면 이 파트너를 건너뛸 수 있습니다.
            if (benefitComments.isEmpty()) {
                log.debug("파트너 {} ({})에 대한 메인 카드 혜택이 매칭되지 않습니다.", query, categoryCode);
                continue;
            }

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl)
                    .queryParam("query", query)
                    .queryParam("x", request.getX())   // longitude
                    .queryParam("y", request.getY())   // latitude
                    .queryParam("radius", 1000)        // 반경 1km
                    .queryParam("category_group_code",categoryCode) // 카테고리 코드
                    .queryParam("sort", "distance");   // 거리순

            ResponseEntity<PartnerSearchResponse> responseEntity = restTemplate.exchange(
                    builder.build(false).encode().toUri(),
                    HttpMethod.GET,
                    entity,
                    PartnerSearchResponse.class
            );

            PartnerSearchResponse response = responseEntity.getBody();

            if (response == null || response.getDocuments() == null) {
                continue;
            }

            // KakaoMap 응답 -> PartnerResponse로 변환
            for (PartnerSearchResponse.Document document : response.getDocuments()) {
                PartnerResponse.Position position = PartnerResponse.buildPosition(document);
                String combinedBenefitComment = String.join(" | ", benefitComments);
                PartnerResponse responseItem = PartnerResponse.builder()
                        .partnerId(null)
                        .partnerName(document.getPlaceName())
                        .partnerImageUrl(null)
                        .categoryName(null)
                        .position(position)
                        .addressName(document.getAddressName())
                        .benefit(combinedBenefitComment)
                        .build();

                result.add(responseItem);
            }
        }
        result.sort(Comparator.comparingInt(PartnerResponse -> PartnerResponse.getPosition().getDistance()));
        log.info("최종 정렬된 파트너 리스트: {}", result.stream());

        return result;
    }
}
