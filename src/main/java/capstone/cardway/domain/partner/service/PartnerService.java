package capstone.cardway.domain.partner.service;

import capstone.cardway.domain.card.repository.UserCardRepository;
import capstone.cardway.domain.partner.api.dto.req.PartnerKeywordSearchRequest;
import capstone.cardway.domain.partner.api.dto.res.PartnerKeywordSearchResponse;
import capstone.cardway.domain.partner.api.dto.res.PartnerResponse;
import capstone.cardway.domain.user.domain.entity.UserCard;
import lombok.RequiredArgsConstructor;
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
import java.util.List;

@Service
@RequiredArgsConstructor
public class PartnerService {
    @Value("${kakao.map.api-key}")
    private String apiKey;

    @Value("${kakao.map.api-url}")
    private String apiUrl;

    private final RestTemplate restTemplate;

    @Transactional(readOnly = true)
    public List<PartnerResponse> findNearbyCU(PartnerKeywordSearchRequest request) {
        String query = "CU";

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl)
                .queryParam("query", query)
                .queryParam("x", request.getX())   // longitude
                .queryParam("y", request.getY())   // latitude
                .queryParam("radius", 1000)        // 반경 1km
                .queryParam("sort", "distance");   // 거리순

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "KakaoAK " + apiKey);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<PartnerKeywordSearchResponse> responseEntity = restTemplate.exchange(
                builder.build(false).encode().toUri(),
                HttpMethod.GET,
                entity,
                PartnerKeywordSearchResponse.class
        );

        PartnerKeywordSearchResponse response = responseEntity.getBody();

        if (response == null || response.getDocuments() == null) {
            return Collections.emptyList();
        }

        // KakaoMap 응답 -> PartnerResponse로 변환
        List<PartnerResponse> result = new ArrayList<>();
        for (PartnerKeywordSearchResponse.Document document : response.getDocuments()) {

            // 카테고리 필터링 (편의점 + CU)
            if (document.getCategoryName() == null ||
                    !document.getCategoryName().contains("편의점") ||
                    !document.getPlaceName().toUpperCase().contains("CU")) {
                continue;
            }

            PartnerResponse.Position position = PartnerResponse.buildPosition(document);

            PartnerResponse responseItem = PartnerResponse.builder()
                    .partnerId(null)
                    .partnerName(document.getPlaceName())
                    .partnerImageUrl(null)
                    .category(null)
                    .position(position)
                    .build();

            result.add(responseItem);
        }

        return result;
    }

//    public List<String> getCategoryNameByUser() {
//        UserCard userCard = UserCardRepository.findByUserAndCard(UserId);
//    }
}
