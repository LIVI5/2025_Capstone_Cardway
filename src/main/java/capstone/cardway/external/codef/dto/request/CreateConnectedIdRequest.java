package capstone.cardway.external.codef.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateConnectedIdRequest {
    private String cardCompany;
    private String loginId;
    private String loginPw;
}
