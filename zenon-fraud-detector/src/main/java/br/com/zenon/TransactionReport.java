package br.com.zenon;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.stream.Stream;

public class TransactionReport {
    private record ReportTransaction (BigDecimal amoount,  boolean isFraud){    }
    public record Statistic (long totalTransactions, long totalFrauds, BigDecimal totalAmount){
        private final static Statistic ZERO = new Statistic(0,0,BigDecimal.ZERO);
        private Statistic addReportTransaction(ReportTransaction rt){
            return new Statistic(
                    totalTransactions + 1,
                    totalFrauds + (rt.isFraud ? 1 : 0),
                    totalAmount.add(rt.amoount));
        }

        private Statistic add(Statistic other){
            return new Statistic(
                    totalTransactions + other.totalTransactions,
                    totalFrauds + other.totalFrauds,
                    totalAmount.add(other.totalAmount));
        }
    }

    public Statistic generateReport(String filename){
        Path path = Path.of(filename);
        try (Stream<String> lines = Files.lines(path)){
            return lines
                    .skip(1)
                    .map(this::parseReportTransaction)
                    .filter(Optional::isPresent)
                    .map(Optional::get)
                    .reduce(Statistic.ZERO,Statistic::addReportTransaction,Statistic::add);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao ler o arquivo: " + filename, e);
        }
    }

    private Optional<ReportTransaction> parseReportTransaction(String line) {
        try {
            String[] chunks = line.split(",");

            if(chunks[2] == null || chunks[2].isEmpty()) throw new IllegalArgumentException("O valor de Amount não pode ser nulo ou vazio");
            BigDecimal amount = new BigDecimal(chunks[2]);
            boolean isFraud = "1".equals(chunks[9]);

            return Optional.of(new ReportTransaction(amount, isFraud));
        } catch (Exception e) {
            System.err.println("Error parsing line: " + line + " | " + e);
        }
        return Optional.empty();
    }
}
