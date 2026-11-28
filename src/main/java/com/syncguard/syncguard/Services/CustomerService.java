
package com.syncguard.syncguard.Services;

import com.syncguard.syncguard.Entity.Customer;
import com.syncguard.syncguard.DTO.CsvImportResult;
import com.syncguard.syncguard.Repository.CustomerRepository;
import com.syncguard.syncguard.Repository.CustomerBatchRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerBatchRepository customerBatchRepository;

    // Independent batch sizes for lookup and insertion
    private static final int DUPLICATE_LOOKUP_BATCH_SIZE = 5000;

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final Set<String> VALID_STATUSES =
            Set.of("ACTIVE", "INACTIVE", "PENDING");

    private static final List<String> REQUIRED_HEADERS = List.of(
            "customer_id",
            "name",
            "email",
            "city",
            "status"
    );

    public CustomerService(
            CustomerRepository customerRepository,
            CustomerBatchRepository customerBatchRepository) {

        this.customerRepository = customerRepository;
        this.customerBatchRepository = customerBatchRepository;
    }

    private record Candidate(Customer customer, long rowNumber) {}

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

    public List<Customer> saveCustomers(List<Customer> customers) {
        return customerRepository.saveAll(customers);
    }

    public int processCsv(Path filePath) throws IOException {
        return processCsvWithReport(filePath).getImportedCount();
    }

    @Transactional
    public CsvImportResult processCsvWithReport(Path filePath)
            throws IOException {

        long totalStart = System.nanoTime();

        List<Candidate> candidates = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        Set<Long> customerIds = new HashSet<>();

        int totalRows = 0;

        // PHASE 1: CSV Parsing and Validation
        try (
                var reader = Files.newBufferedReader(
                        filePath,
                        StandardCharsets.UTF_8
                );

                CSVParser parser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .build()
                        .parse(reader)
        ) {

            Map<String, Integer> headers = parser.getHeaderMap();

            for (String header : REQUIRED_HEADERS) {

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

                    String name = record.get("name").trim();
                    String email = record.get("email").trim();
                    String city = record.get("city").trim();

                    String status = record.get("status")
                            .trim()
                            .toUpperCase(Locale.ROOT);

                    if (name.isEmpty()) {
                        throw new IllegalArgumentException(
                                "Name is empty"
                        );
                    }

                    if (email.isEmpty()
                            || !EMAIL_PATTERN.matcher(email).matches()) {

                        throw new IllegalArgumentException(
                                "Invalid email: " + email
                        );
                    }

                    if (city.isEmpty()) {
                        throw new IllegalArgumentException(
                                "City is empty"
                        );
                    }

                    if (!VALID_STATUSES.contains(status)) {
                        throw new IllegalArgumentException(
                                "Invalid customer status: " + status
                        );
                    }

                    Customer customer = new Customer(
                            customerId,
                            name,
                            email,
                            city,
                            status
                    );

                    candidates.add(
                            new Candidate(
                                    customer,
                                    record.getRecordNumber()
                            )
                    );

                } catch (RuntimeException e) {

                    errors.add(
                            "Row " + record.getRecordNumber()
                                    + ": " + e.getMessage()
                    );
                }
            }
        }

        long parseValidationMs =
                (System.nanoTime() - totalStart) / 1_000_000;

        // PHASE 2: Optimized Duplicate Lookup
        long duplicateStart = System.nanoTime();

        List<Customer> customersToSave = new ArrayList<>();

        for (int start = 0;
             start < candidates.size();
             start += DUPLICATE_LOOKUP_BATCH_SIZE) {

            int end = Math.min(
                    start + DUPLICATE_LOOKUP_BATCH_SIZE,
                    candidates.size()
            );

            List<Candidate> batch = candidates.subList(start, end);

            Set<Long> batchIds = new HashSet<>();

            for (Candidate candidate : batch) {
                batchIds.add(candidate.customer().getCustomerId());
            }

            Set<Long> existingIds =
                    customerRepository.findExistingCustomerIds(batchIds);

            for (Candidate candidate : batch) {

                Long customerId =
                        candidate.customer().getCustomerId();

                if (existingIds.contains(customerId)) {

                    errors.add(
                            "Row " + candidate.rowNumber()
                                    + ": Customer already exists: "
                                    + customerId
                    );

                } else {

                    customersToSave.add(candidate.customer());
                }
            }
        }

        long duplicateLookupMs =
                (System.nanoTime() - duplicateStart) / 1_000_000;

        // PHASE 3: JDBC Batch Insertion
        long databaseStart = System.nanoTime();

        customerBatchRepository.saveBatch(customersToSave);

        long databaseSaveMs =
                (System.nanoTime() - databaseStart) / 1_000_000;

        // PHASE 4: Total Processing Time
        long totalProcessingMs =
                (System.nanoTime() - totalStart) / 1_000_000;

        System.out.println("========== SYNCGUARD PERFORMANCE ==========");
        System.out.println("Total Rows: " + totalRows);
        System.out.println("Imported Rows: " + customersToSave.size());
        System.out.println("Failed Rows: " + errors.size());
        System.out.println("CSV Parsing + Validation: " + parseValidationMs + " ms");
        System.out.println("Duplicate Lookup: " + duplicateLookupMs + " ms");
        System.out.println("Database Save: " + databaseSaveMs + " ms");
        System.out.println("Total Processing: " + totalProcessingMs + " ms");
        System.out.println("============================================");

        return new CsvImportResult(
                totalRows,
                customersToSave.size(),
                errors.size(),
                errors,
                parseValidationMs,
                duplicateLookupMs,
                databaseSaveMs,
                totalProcessingMs
        );
    }
}
