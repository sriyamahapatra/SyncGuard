package com.syncguard.syncguard.Services;
import org.springframework.stereotype.Service;
import com.syncguard.syncguard.Entity.ImportJob;
import java.util.Optional;
import com.syncguard.syncguard.Repository.ImportJobRepository;

@Service

public class ImportJobService {
    private final ImportJobRepository importJobRepository;
     
    public ImportJobService(ImportJobRepository importJobRepository) {
        this.importJobRepository = importJobRepository;
    }
    public ImportJob createJob(String fileName) {
        ImportJob job = new ImportJob(fileName, "PENDING");
        return importJobRepository.save(job);
    }
    public java.util.List<ImportJob> getAllJobs() {
        return importJobRepository.findAll();
    }

    public Optional<ImportJob> getJobById(Long id) {
        return importJobRepository.findById(id);
    }

    public Optional<ImportJob> updateJobStatus(Long id, String status) {
        Optional<ImportJob> job = importJobRepository.findById(id);
        if(job.isPresent()) {
            ImportJob importJob= job.get();
            importJob.setStatus(status);
            return Optional.of(importJobRepository.save(importJob));
        }
        return Optional.empty();
    }
    public void updateImportedCount(Long id, Integer count) {
        Optional<ImportJob> job = importJobRepository.findById(id);
        if(job.isPresent()) {
            ImportJob importJob= job.get();
            importJob.setImportedCount(count);
            importJobRepository.save(importJob);
        }
    }
    
}
