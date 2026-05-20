package br.com.zenon;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FraudAnalyzer {

    private final List<Transaction> transactions;

    public FraudAnalyzer(List<Transaction> transactions) {
        Objects.requireNonNull(transactions);
        this.transactions = transactions;
    }

    public long countFrauds() {
        return getFraudsStream()
                .count();
    }

    public List<BigDecimal> findHighestValueFraudsAmount(int limit) {
        return highValueFraudStream()
                .limit(limit)
                .map(Transaction::amount)
                .toList();
    }

    public List<String> findTopSuspiciousClients(int limit) {
        return highValueFraudStream()
                .map(transaction -> transaction.origin().name())
                .distinct()
                .limit(limit)
                .toList();
    }

    private Stream<Transaction> highValueFraudStream() {
        return getFraudsStream()
                .sorted(Comparator.comparing(Transaction::amount).reversed());
    }

    public BigDecimal calculateTotalFraudLoss() {
        return getFraudsStream()
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<TransactionType, Long> countFraudsByType() {
        return getFraudsStream()
                .collect(Collectors.groupingBy(Transaction::type, Collectors.counting()));
    }

    private Stream<Transaction> getFraudsStream() {
        return transactions
                .stream()
                .filter(Transaction::isFraud);
    }
}
