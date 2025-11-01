package capstone.cardway.global.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@Builder
@JsonPropertyOrder({"code", "status", "message", "data"})
public class BaseResponse<T> {

    private final String code;
    private final HttpStatus status;
    private final String message;

    @JsonInclude(JsonInclude.Include.NON_NULL) // data가 null일 경우 JSON에서 제외
    private final T data;

    // 성공 응답
    public static <T> BaseResponse<T> onSuccess(ResponseCode responseCode, T data) {
        return BaseResponse.<T>builder()
                .code(responseCode.getCode())
                .status(responseCode.getStatus())
                .message(responseCode.getMessage())
                .data(data)
                .build();
    }

    public static <T> BaseResponse<T> onSuccess(ResponseCode responseCode) {
        return BaseResponse.<T>builder()
                .code(responseCode.getCode())
                .status(responseCode.getStatus())
                .message(responseCode.getMessage())
                .build();
    }

    // 실패 응답
    public static <T> BaseResponse<T> onFailure(ResponseCode responseCode) {
        return BaseResponse.<T>builder()
                .code(responseCode.getCode())
                .status(responseCode.getStatus())
                .message(responseCode.getMessage())
                .build();
    }

    public static <T> BaseResponse<T> onFailure(ResponseCode responseCode, String message) {
        return BaseResponse.<T>builder()
                .code(responseCode.getCode())
                .status(responseCode.getStatus())
                .message(message) // 파라미터로 받은 커스텀 메시지 사용
                .build();
    }
}

