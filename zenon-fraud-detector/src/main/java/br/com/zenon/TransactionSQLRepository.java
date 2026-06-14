package br.com.zenon;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class TransactionSQLRepository implements TransactionRepository{

    public static final int JDBC_BATCH_SIZE = 1_000;

    @Override
    public void save(Transaction transaction) {
        String sql = """
                INSERT INTO zenon_frauds.transactions
                ( step, `type`, amount, name_origin, old_balance_origin, new_balance_origin, name_recipient, old_balance_recipient, new_balance_recipient, is_fraud, is_flagged_fraud)
                VALUES( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, transaction.step());
            ps.setString(2, transaction.type().name());
            ps.setBigDecimal(3, transaction.amount());

            ps.setString(4, transaction.origin().name());
            ps.setBigDecimal(5, transaction.origin().oldBalance());
            ps.setBigDecimal(6, transaction.origin().newBalance());

            ps.setString(7, transaction.recipient().name());
            ps.setBigDecimal(8, transaction.recipient().oldBalance());
            ps.setBigDecimal(9, transaction.recipient().newBalance());

            ps.setBoolean(10, transaction.isFraud());
            ps.setBoolean(11, transaction.isFlaggedFraud());

            ps.execute();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar nova transação",e);
        }

    }

    @Override
    public Optional<Transaction> findByOriginName(String originName) {
        String sql = """
                SELECT id, step, `type`, amount, name_origin, old_balance_origin, 
                new_balance_origin, name_recipient, old_balance_recipient, new_balance_recipient, 
                is_fraud, is_flagged_fraud 
                FROM zenon_frauds.transactions where name_origin = ?
                order by step 
                limit 1
                """;

        try (Connection conn = ConnectionFactory.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, originName);
            try(ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    
                    var transaction = mapResultSetToTransaction(rs);
                    return Optional.of(transaction);
                }else{
                    IO.println("Não encontrado");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return Optional.empty();
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) {
        try {
            int step = rs.getInt("step");
            TransactionType type = TransactionType.valueOf(rs.getString("type"));
            BigDecimal amount = rs.getBigDecimal("amount");

            TransactionCustomer origin = new TransactionCustomer(rs.getString("name_origin"), rs.getBigDecimal("old_balance_origin"), rs.getBigDecimal("new_balance_origin"));
            TransactionCustomer recipient = new TransactionCustomer(rs.getString("name_recipient"), rs.getBigDecimal("old_balance_recipient"), rs.getBigDecimal("new_balance_recipient"));

            boolean isFraud = rs.getBoolean("is_fraud");
            boolean isFagged = rs.getBoolean("is_flagged_fraud");

            return new Transaction(step, type, amount, origin, recipient, isFraud, isFagged);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void saveAll(List<Transaction> transactions) {
        String sql = """
                INSERT INTO zenon_frauds.transactions
                ( step, `type`, amount, name_origin, old_balance_origin, new_balance_origin, name_recipient, old_balance_recipient, new_balance_recipient, is_fraud, is_flagged_fraud)
                VALUES( ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);
                """;
        try (Connection conn = ConnectionFactory.getConnection()){
            conn.setAutoCommit(false);

            int count = 0;
            try (PreparedStatement ps = conn.prepareStatement(sql)){
                for(Transaction transaction : transactions){
                    ps.setInt(1, transaction.step());
                    ps.setString(2, transaction.type().name());
                    ps.setBigDecimal(3, transaction.amount());

                    ps.setString(4, transaction.origin().name());
                    ps.setBigDecimal(5, transaction.origin().oldBalance());
                    ps.setBigDecimal(6, transaction.origin().newBalance());

                    ps.setString(7, transaction.recipient().name());
                    ps.setBigDecimal(8, transaction.recipient().oldBalance());
                    ps.setBigDecimal(9, transaction.recipient().newBalance());

                    ps.setBoolean(10, transaction.isFraud());
                    ps.setBoolean(11, transaction.isFlaggedFraud());

                    IO.println("Adicionando nova transacao no BATCH...");

                    ps.addBatch();
                    count++;

                    if(count % JDBC_BATCH_SIZE == 0){
                        ps.executeBatch();
                        IO.println("Salvando transacoes no BATCH...");
                        conn.commit();
                    }
                }

                IO.println("Executando BATCH final...");
                ps.executeBatch();
                conn.commit();
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                try {
                    conn.rollback();
                }catch (SQLException ex){
                    throw new RuntimeException("Erro ao tentar rollback",ex);
                }
                throw new RuntimeException("Erro ao salvar nova transação",e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro na conexão com o BD: ",e);
        }

    }
}
