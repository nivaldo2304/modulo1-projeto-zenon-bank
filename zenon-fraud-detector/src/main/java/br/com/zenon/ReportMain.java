package br.com.zenon;

public class ReportMain {

    static void main() {
        var report = new TransactionReport();
        TransactionReport.Statistic statistic = report.generateReport("data/PS_20174392719_1491204439457_log.csv");
        IO.println("""
                Total de linhas: %d
                Total de fraudes: %d
                Valor total transacionado: %.2f
                """.formatted(statistic.totalTransactions(), statistic.totalFrauds(), statistic.totalAmount()));
    }
}
