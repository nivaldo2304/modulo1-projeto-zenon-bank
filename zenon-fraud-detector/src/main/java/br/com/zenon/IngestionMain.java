package br.com.zenon;

import java.sql.Connection;
import java.util.List;

public class IngestionMain {

    void main() {
        var transactionRepository = new TransactionSQLRepository();
        long startTimeSQL = System.nanoTime();

        var transactionIngestor = new EfficientTransactionIngestor();
        transactionIngestor.readAsBatch("data/PS_20174392719_1491204439457_log.csv", transactionRepository::saveAll);

        IO.println("Iniciando adicao de transacoes no banco de dados");

        long endTimeList = System.nanoTime();
        IO.println("Tempo de ingestão no BD (ms): " + (endTimeList - startTimeSQL) / 1_000_000.0);

    }
}
