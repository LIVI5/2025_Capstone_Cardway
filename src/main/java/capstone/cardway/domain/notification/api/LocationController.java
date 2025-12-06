package capstone.cardway.domain.notification.api;

import capstone.cardway.domain.notification.service.LocationBenefitService;
import capstone.cardway.external.oauth.CustomOAuth2User;
import capstone.cardway.global.response.BaseResponse;
import capstone.cardway.global.response.ResponseCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/location")
@RequiredArgsConstructor
public class LocationController {

    private final LocationBenefitService locationBenefitService;

    @PostMapping("/check-benefits")
    public ResponseEntity<BaseResponse<LocationBenefitDTO.Response>> checkNearbyBenefits(
            @AuthenticationPrincipal CustomOAuth2User principal,
            @RequestBody LocationBenefitDTO.Request request
    ) {
        log.info("[API] 위치 기반 혜택 조회 요청 - lat={}, lon={}",
                request.getLatitude(), request.getLongitude());

        // 입력 검증
        if (request.getLatitude() == null || request.getLongitude() == null) {
            return ResponseEntity.badRequest()
                    .body(BaseResponse.onFailure(
                            ResponseCode.BAD_REQUEST,
                            "위도와 경도는 필수 입력값입니다."));
        }

        // 위도, 경도 범위 검증
        if (request.getLatitude() < -90 || request.getLatitude() > 90) {
            return ResponseEntity.badRequest()
                    .body(BaseResponse.onFailure(
                            ResponseCode.BAD_REQUEST,
                            "위도는 -90 ~ 90 사이의 값이어야 합니다."));
        }

        if (request.getLongitude() < -180 || request.getLongitude() > 180) {
            return ResponseEntity.badRequest()
                    .body(BaseResponse.onFailure(
                            ResponseCode.BAD_REQUEST,
                            "경도는 -180 ~ 180 사이의 값이어야 합니다."));
        }

        Integer userId = principal.getUser().getUserId();

        LocationBenefitDTO.Response response = locationBenefitService.checkNearbyBenefits(
                userId,
                request.getLatitude(),
                request.getLongitude()
        );

        return ResponseEntity.ok(
                BaseResponse.onSuccess(ResponseCode.SUCCESS, response)
        );
    }
}
