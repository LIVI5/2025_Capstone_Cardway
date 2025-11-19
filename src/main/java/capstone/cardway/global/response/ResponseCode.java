package capstone.cardway.global.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ResponseCode {

    // GENERAL
    SUCCESS("GEN-000", HttpStatus.OK, "Success"),
    BAD_REQUEST("GEN-001", HttpStatus.BAD_REQUEST, "Bad Request"),
    UNAUTHORIZED("GEN-002", HttpStatus.UNAUTHORIZED, "Unauthorized"),

    // USER
    USER_NOT_FOUND("USR-001", HttpStatus.NOT_FOUND, "User not found"),
    CARD_NOT_FOUND("USR-002", HttpStatus.NOT_FOUND, "Card not found"),

    // CODEF
    CODEF_CONNECTED_ID_NOT_FOUND("CDF-001", HttpStatus.NOT_FOUND, "CODEF ConnectedID가 등록되지 않은 사용자입니다. 본인인증이 필요합니다."),
    CODEF_API_ERROR("CDF-002", HttpStatus.INTERNAL_SERVER_ERROR, "CODEF API 호출에 실패했습니다."),
    DATA_PROCESSING_ERROR("CDF-003", HttpStatus.INTERNAL_SERVER_ERROR,  "데이터 처리 중 오류가 발생했습니다."),
    INVALID_PARAMETER("CDF-004", HttpStatus.BAD_REQUEST, "잘못된 파라미터입니다."),

    // USER CARD
    FAIL_TO_SET_MAIN_CARD("UCR-001", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to set main card");

    private final String code;
    private final HttpStatus status;
    private final String message;
}