package capstone.cardway.domain.card.domain.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum CardCompany {
    // CODEF 카드사 코드 기준
    SHINHAN("0301", "신한카드"),
    KOOKMIN("0302", "KB국민카드"),
    HYUNDAI("0304", "현대카드"),
    SAMSUNG("0303", "삼성카드"),
    LOTTE("0305", "롯데카드"),
    WOORI("0308", "우리카드"),
    HANA("0306", "하나카드"),
    NH("0307", "NH농협카드"),
    IBK("0309", "IBK기업은행"),
    BC("0310", "BC카드");

    private final String code;
    private final String description;

    // Codef 응답 (Description)을 Enum으로 변환
    public static CardCompany findByDescription(String description) {
        return Arrays.stream(values())
                .filter(company -> company.getDescription().equals(description))
                .findFirst()
                .orElse(null);
    }

    public static CardCompany findByCode(String code) {
        if (code == null) return null;
        return Arrays.stream(values())
                .filter(c -> c.getCode().equals(code))
                .findFirst()
                .orElse(null);
    }

}


