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
    private String sanitizeComment(String comment) {
        if (comment == null) return "";
        return comment.replaceAll("\\(\\)$", "").trim();
    }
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

        List<PartnerDto> partners = getPartnersForUserBenefits(userId);
        if (partners.isEmpty()) return Collections.emptyList();

        UserCard mainCard = userCardRepository.findByUserAndIsMainTrue(user)
                .orElseThrow(() -> new IllegalArgumentException("Main Card not found"));

        List<Benefit> benefits = benefitRepository.findAllByCard(mainCard.getCard());
        if (benefits.isEmpty()) return Collections.emptyList();

        Map<String, List<String>> benefitMap = benefits.stream()
                .collect(Collectors.groupingBy(
                        b -> b.getCategory().getCategoryCode(),
                        Collectors.mapping(Benefit::getBenefitComment, Collectors.toList())
                ));

        List<PartnerResponse> result = new ArrayList<>();
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "KakaoAK " + apiKey);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // 카테고리별 파트너 그룹핑
        Map<String, List<PartnerDto>> partnerByCategory =
                partners.stream().collect(Collectors.groupingBy(PartnerDto::getCategoryCode));

        for (String categoryCode : partnerByCategory.keySet()) {

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl)
                    .queryParam("category_group_code", categoryCode)
                    .queryParam("x", request.getX())
                    .queryParam("y", request.getY())
                    .queryParam("radius", 1000)
                    .queryParam("sort", "distance");

            ResponseEntity<PartnerSearchResponse> responseEntity = restTemplate.exchange(
                    builder.build(false).encode().toUri(),
                    HttpMethod.GET,
                    entity,
                    PartnerSearchResponse.class
            );

            PartnerSearchResponse response = responseEntity.getBody();
            if (response == null || response.getDocuments() == null) continue;

            List<PartnerSearchResponse.Document> nearbyPlaces = response.getDocuments();

            // 동일 카테고리 파트너만 매칭
            List<PartnerDto> categoryPartners = partnerByCategory.get(categoryCode);

            for (PartnerSearchResponse.Document doc : nearbyPlaces) {

                String place = doc.getPlaceName().replace(" ", "");

                for (PartnerDto partner : categoryPartners) {

                    String brand = partner.getPartnerName().replace(" ", "");

                    if (place.contains(brand) || place.startsWith(brand)) {
                        List<String> comments = benefitMap.get(categoryCode);
                        String rawComment = (comments != null && !comments.isEmpty()) ? comments.get(0) : "";
                        String commentStr = sanitizeComment(rawComment);


                        result.add(
                                PartnerResponse.builder()
                                        .partnerName(doc.getPlaceName())
                                        .addressName(doc.getAddressName())
                                        .benefit(commentStr)
                                        .position(PartnerResponse.buildPosition(doc))
                                        .build()
                        );
                    }
                }
            }
        }

        result.sort(Comparator.comparingInt(r -> r.getPosition().getDistance()));
        return result.stream()
                .sorted(Comparator.comparingInt(r -> r.getPosition().getDistance()))
                .limit(10)
                .collect(Collectors.toList());
    }

}
