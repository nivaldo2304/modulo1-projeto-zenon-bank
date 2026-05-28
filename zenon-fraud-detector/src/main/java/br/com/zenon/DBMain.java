package br.com.zenon;

import java.sql.Connection;
import java.util.List;

public class DBMain {

    void main() {
        Connection connection = ConnectionFactory.getConnection();

        IO.println("Conectado ao banco de dados!");

        var transactionRepository = new TransactionSQLRepository();
        long startTimeSQL = System.nanoTime();

        var transactionIngestor = new TransactionIngestor();
        List<Transaction> transactions = transactionIngestor.read("data/PS_20174392719_1491204439457_log.csv");
        IO.println(transactions.size());

        IO.println("Iniciando adicao de transacoes no banco de dados");
        transactions.forEach(transactionRepository::save);

        String existingOriginName = "C1231006815";
        transactionRepository.findByOriginName(existingOriginName).ifPresentOrElse(IO::println, () -> IO.println("Transação não encontrada para: " + existingOriginName));
        long endTimeList = System.nanoTime();
        IO.println("Tempo de busca - SQL (ms): " + (endTimeList - startTimeSQL) / 1_000_000.0);

    }
}
