package com.example.payment;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Service
public class PaymentService {

    private final DataSource dataSource;

    public PaymentService() {
        // ANTI-PATTERN: pool sized for an idle workload, no connectionTimeout
        // override, no leakDetectionThreshold. Combined with the synchronous
        // downstream call below (held inside the connection scope), the pool
        // starves under modest load.
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://localhost:5432/payments");
        config.setUsername("payments");
        config.setPassword("payments");
        config.setMaximumPoolSize(10);
        this.dataSource = new HikariDataSource(config);
    }

    public PaymentResult charge(String customerId, long amountCents) {
        try (Connection conn = dataSource.getConnection()) {
            // Synchronous HTTP call to processor while holding the connection.
            String authToken = ProcessorClient.authorizeBlocking(customerId, amountCents);

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO payments(customer_id, amount_cents, auth_token) VALUES (?,?,?) RETURNING id")) {
                ps.setString(1, customerId);
                ps.setLong(2, amountCents);
                ps.setString(3, authToken);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return new PaymentResult(rs.getLong(1), authToken);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("payment failed", e);
        }
    }

    public record PaymentResult(long id, String authToken) {}
}
