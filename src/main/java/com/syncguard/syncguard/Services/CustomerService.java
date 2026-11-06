
package com.syncguard.syncguard.Services;

import com.syncguard.syncguard.Entity.Customer;
import com.syncguard.syncguard.DTO.CsvImportResult;
import com.syncguard.syncguard.Repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.Locale;
import java.util.Map;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer saveCustomer(Customer customer) {
        if (customerRepository
                .findByCustomerId(customer.getCustomerId())
                .isPresent()) {
            throw new IllegalArgumentException(
                    "Duplicate customer ID: " + customer.getCustomerId()
            );
        }

        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    public List<Customer> saveCustomers(List<Customer> customers){
        return customerRepository.saveAll(customers);     
    }

   
public int processCsv(Path filePath) throws IOException {
    return processCsvWithReport(filePath).getImportedCount();
}

public CsvImportResult processCsvWithReport(Path filePath)
        throws IOException {

    List<Customer> customers = new ArrayList<>();
    List<String> errors = new ArrayList<>();
    Set<Long> customerIds = new HashSet<>();

    int totalRows = 0;

    try (var reader = Files.newBufferedReader(filePath);
         CSVParser parser = CSVFormat.DEFAULT.builder()
                 .setHeader()
                 .setSkipHeaderRecord(true)
                 .build()
                 .parse(reader)) {

        Map<String, Integer> headers = parser.getHeaderMap();

        List<String> requiredHeaders = List.of(
                "customer_id", "name", "email", "city", "status"
        );

        for (String header : requiredHeaders) {
            if (!headers.containsKey(header)) {
                throw new IllegalArgumentException(
                        "Missing CSV header: " + header
                );
            }
        }

        for (CSVRecord record : parser) {

            totalRows++;

            try {
                Long customerId = Long.parseLong(
                        record.get("customer_id").trim()
                );

                if (customerId <= 0) {
                    throw new IllegalArgumentException(
                            "Customer ID must be positive"
                    );
                }

                if (!customerIds.add(customerId)) {
                    throw new IllegalArgumentException(
                            "Duplicate ID inside CSV: " + customerId
                    );
                }

                if (customerRepository
                        .findByCustomerId(customerId).isPresent()) {
                    throw new IllegalArgumentException(
                            "Customer already exists: " + customerId
                    );
                }

                String name = record.get("name").trim();
                String email = record.get("email").trim();
                String city = record.get("city").trim();

                String status = record.get("status")
                        .trim().toUpperCase(Locale.ROOT);

                if (name.isEmpty()) {
                    throw new IllegalArgumentException("Name is empty");
                }

                if (email.isEmpty() ||
                        !Pattern.matches(
                                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                                email)) {
                    throw new IllegalArgumentException(
                            "Invalid email: " + email
                    );
                }

                if (city.isEmpty()) {
                    throw new IllegalArgumentException("City is empty");
                }

                if (!List.of("ACTIVE", "INACTIVE", "PENDING")
                        .contains(status)) {
                    throw new IllegalArgumentException(
                            "Invalid customer status: " + status
                    );
                }

                Customer customer = new Customer(
                        customerId, name, email, city, status
                );

                customers.add(customer);

            } catch (RuntimeException e) {

                errors.add(
                        "Row " + record.getRecordNumber()
                                + ": " + e.getMessage()
                );
            }
        }
    }

    customerRepository.saveAll(customers);

    return new CsvImportResult(
            totalRows,
            customers.size(),
            errors.size(),
            errors
    );
}


}
