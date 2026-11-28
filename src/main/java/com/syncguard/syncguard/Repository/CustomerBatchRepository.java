
package com.syncguard.syncguard.Repository;

import com.syncguard.syncguard.Entity.Customer;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class CustomerBatchRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final int BATCH_SIZE = 500;

    private static final String INSERT_SQL = """
            INSERT INTO customers
            (customer_id, name, email, city, status)
            VALUES (?, ?, ?, ?, ?)
            """;

    public CustomerBatchRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void saveBatch(List<Customer> customers) {

        for (int start = 0;
             start < customers.size();
             start += BATCH_SIZE) {

            int end = Math.min(
                    start + BATCH_SIZE,
                    customers.size()
            );

            List<Object[]> batchArguments = new ArrayList<>();

            for (Customer customer : customers.subList(start, end)) {

                batchArguments.add(new Object[]{
                        customer.getCustomerId(),
                        customer.getName(),
                        customer.getEmail(),
                        customer.getCity(),
                        customer.getStatus()
                });
            }

            jdbcTemplate.batchUpdate(
                    INSERT_SQL,
                    batchArguments
            );
        }
    }
}
