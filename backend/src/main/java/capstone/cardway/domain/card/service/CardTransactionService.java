package capstone.cardway.domain.card.service;

import capstone.cardway.domain.card.domain.dto.CardTransactionRequest;
import capstone.cardway.domain.card.domain.dto.CardTransactionResponse;
import capstone.cardway.domain.card.domain.entity.CardTransaction;
import capstone.cardway.domain.card.repository.CardTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CardTransactionService {
    private final CardTransactionRepository cardTransactionRepository;

    @Transactional(readOnly = true)
    public List<CardTransactionResponse>getTransactionsByDateRange(int userId, CardTransactionRequest request) {
        LocalDateTime startDateTime = request.startDate().atStartOfDay(); // 00:00:00
        LocalDateTime endDateTime = request.endDate().atTime(23, 59, 59); // 23:59:59

        List<CardTransaction> transactions = cardTransactionRepository.findTransactionsByUserIdAndDateRange(
                userId,
                startDateTime,
                endDateTime
        );

        return transactions.stream()
                .map(CardTransactionResponse::from)
                .toList();
    }
}

