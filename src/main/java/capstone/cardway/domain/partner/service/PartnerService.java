package capstone.cardway.domain.partner.service;

import capstone.cardway.domain.partner.api.dto.PartnerDto;
import capstone.cardway.domain.partner.api.dto.req.PartnerSearchRequest;
import capstone.cardway.domain.partner.api.dto.res.PartnerSearchResponse;
import capstone.cardway.domain.partner.api.dto.res.PartnerResponse;
import capstone.cardway.domain.partner.domain.entity.Partner;
import capstone.cardway.domain.partner.repository.PartnerRepository;
import capstone.cardway.domain.user.domain.entity.User;
import capstone.cardway.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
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

    public List<PartnerDto> getPartnersForUserBenefits(int userId) {
        User user = userRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + userId));

        List<Partner> partners = partnerRepository.findPartnersWithBenefitsByUser(user);

        List<PartnerDto> partnerNameList = partners.stream()
                .map(partner -> new PartnerDto(partner.getPartnerName()))
                .collect(Collectors.toList());
        return partnerNameList;
    }

    @Transactional(readOnly = true)
    public List<PartnerResponse> findNearbyBenefitPartners(int userId, PartnerSearchRequest request) {
        List<PartnerDto> partnerNameList = getPartnersForUserBenefits(userId);
        if (partnerNameList.isEmpty()) {
            return Collections.emptyList();
        }

        List<PartnerResponse> result = new ArrayList<>();
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "KakaoAK " + apiKey);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        for (PartnerDto partnerDto : partnerNameList) {
            String query = partnerDto.getPartnerName();
            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl)
                    .queryParam("query", query)
                    .queryParam("x", request.getX())   // longitude
                    .queryParam("y", request.getY())   // latitude
                    .queryParam("radius", 1000)        // 반경 1km
                    .queryParam("sort", "distance");   // 거리순

            ResponseEntity<PartnerSearchResponse> responseEntity = restTemplate.exchange(
                    builder.build(false).encode().toUri(),
                    HttpMethod.GET,
                    entity,
                    PartnerSearchResponse.class
            );

            PartnerSearchResponse response = responseEntity.getBody();

            if (response == null || response.getDocuments() == null) {
                return Collections.emptyList();
            }

            // KakaoMap 응답 -> PartnerResponse로 변환
            for (PartnerSearchResponse.Document document : response.getDocuments()) {
                PartnerResponse.Position position = PartnerResponse.buildPosition(document);

                PartnerResponse responseItem = PartnerResponse.builder()
                        .partnerId(null)
                        .partnerName(document.getPlaceName())
                        .partnerImageUrl(null)
                        .categoryName(null)
                        .position(position)
                        .build();

                result.add(responseItem);
            }
        }
        result.sort(Comparator.comparingInt(PartnerResponse -> PartnerResponse.getPosition().getDistance()));
        log.info("최종 정렬된 파트너 리스트: {}", result.stream());

        return result;
    }
}
