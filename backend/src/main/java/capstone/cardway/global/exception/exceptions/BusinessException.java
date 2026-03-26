package capstone.cardway.global.exception.exceptions;

import capstone.cardway.global.response.ResponseCode;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException{
    private ResponseCode responseCode;

    public BusinessException(ResponseCode responseCode) {
        this.responseCode = responseCode;
    }

    public BusinessException(ResponseCode responseCode, String customMessage) {
        super(customMessage);
        this.responseCode = responseCode;
    }

}
