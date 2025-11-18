package capstone.cardway.domain.card.domain.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CardCompanyConverter implements AttributeConverter<CardCompany, String> {
    /**
     * Enum -> DB (String)
     * (엔티티를 DB에 저장할 때)
     */
    @Override
    public String convertToDatabaseColumn(CardCompany attribute) {
        if (attribute == null) {
            return null;
        }
        // Enum의 'description' 값을 DB에 저장
        return attribute.getDescription();
    }

    /**
     * DB (String) -> Enum
     * (DB에서 엔티티를 조회할 때)
     */
    @Override
    public CardCompany convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return CardCompany.findByDescription(dbData);
    }
}
