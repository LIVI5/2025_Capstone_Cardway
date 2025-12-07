package capstone.cardway.domain.notification.service;

import capstone.cardway.domain.notification.api.FindPartnerResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FindPartnerService {
    @Value("${kakao.map.api-key}")
    private String apiKey;

    @Value("${kakao.map.api-url}")
    private String apiUrl;

    private final RestTemplate restTemplate;
    public List<FindPartnerResponse.Document> searchPlacesByCategory(
            Double latitude,
            Double longitude,
            String categoryCode,
            Integer radius) {

        log.debug("[KAKAO-MAP] 장소 검색 - lat={}, lon={}, category={}, radius={}m",
                latitude, longitude, categoryCode, radius);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "KakaoAK " + apiKey);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(apiUrl)
                    .queryParam("category_group_code", categoryCode)
                    .queryParam("x", longitude)  // 카카오는 경도가 x
                    .queryParam("y", latitude)   // 위도가 y
                    .queryParam("radius", radius)
                    .queryParam("sort", "distance");

            ResponseEntity<FindPartnerResponse> responseEntity = restTemplate.exchange(
                    builder.build(false).encode().toUri(),
                    HttpMethod.GET,
                    entity,
                    FindPartnerResponse.class
            );

            FindPartnerResponse response = responseEntity.getBody();

            if (response == null || response.getDocuments() == null) {
                log.warn("[KAKAO-MAP] 응답이 비어있음 - category={}", categoryCode);
                return new ArrayList<>();
            }

            log.info("[KAKAO-MAP] 장소 검색 성공 - category={}, 결과 수={}",
                    categoryCode, response.getDocuments().size());

            return response.getDocuments();

        } catch (Exception e) {
            log.error("[KAKAO-MAP] 장소 검색 실패 - category={}, error={}",
                    categoryCode, e.getMessage(), e);
            return new ArrayList<>();
        }
    }
}
