
package com.syncguard.syncguard.Controller;

import com.syncguard.syncguard.Entity.ImportJob;
import com.syncguard.syncguard.Services.ImportJobService;
import com.syncguard.syncguard.Services.CustomerService;
import com.syncguard.syncguard.ImportJobRequest;
import com.syncguard.syncguard.DTO.CsvImportResult;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.UUID;
import java.util.Optional;
import java.util.Map;
import java.util.Set;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/import-jobs")
public class ImportJobController {

    private final ImportJobService importJobService;
    private final CustomerService customerService;

    private static final Set<String> VALID_STATUSES =
            Set.of("PENDING", "PROCESSING", "COMPLETED", "FAILED");

    public ImportJobController(
            ImportJobService importJobService,
            CustomerService customerService) {

        this.importJobService = importJobService;
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<ImportJob> createJob(
            @RequestBody ImportJobRequest request) {

        ImportJob job =
                importJobService.createJob(request.getFileName());

        return ResponseEntity.status(HttpStatus.CREATED).body(job);
    }

    @GetMapping
    public List<ImportJob> getAllJobs() {
        return importJobService.getAllJobs();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ImportJob> getJobById(
            @PathVariable Long id) {

        Optional<ImportJob> job =
                importJobService.getJobById(id);

        return job.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ImportJob> updateJobStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        String status = request.get("status");

        if (status == null || !VALID_STATUSES.contains(status)) {
            return ResponseEntity.badRequest().build();
        }

        return importJobService.updateJobStatus(id, status)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadCsv(
            @RequestParam("file") MultipartFile file) {

        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Please upload a CSV file");
        }

        String originalFilename = file.getOriginalFilename();

        if (originalFilename == null
                || !originalFilename.toLowerCase(Locale.ROOT)
                .endsWith(".csv")) {

            return ResponseEntity.badRequest()
                    .body("Only CSV files are allowed");
        }

        String fileName = UUID.randomUUID() + ".csv";

        Path uploadDir = Paths.get("uploads");
        Path filePath = uploadDir.resolve(fileName);

        ImportJob job = importJobService.createJob(fileName);

        try {

            Files.createDirectories(uploadDir);

            try (var inputStream = file.getInputStream()) {
                Files.copy(inputStream, filePath);
            }

            importJobService.updateJobStatus(
                    job.getId(),
                    "PROCESSING"
            );

            CsvImportResult result =
                    customerService.processCsvWithReport(filePath);

            importJobService.updateImportedCount(
                    job.getId(),
                    result.getImportedCount()
            );

            importJobService.updateJobStatus(
                    job.getId(),
                    "COMPLETED"
            );

            return ResponseEntity.ok(result);

        } catch (Exception e) {

            importJobService.updateJobStatus(
                    job.getId(),
                    "FAILED"
            );

            return ResponseEntity.internalServerError()
                    .body("Import failed: " + e.getMessage());

        } finally {

            try {
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
            }
        }
    }
}
