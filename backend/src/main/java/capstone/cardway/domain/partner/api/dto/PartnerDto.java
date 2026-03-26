package capstone.cardway.domain.partner.api.dto;

import capstone.cardway.domain.partner.domain.entity.Partner;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PartnerDto {
    private String partnerName;
    private String categoryCode;
}
