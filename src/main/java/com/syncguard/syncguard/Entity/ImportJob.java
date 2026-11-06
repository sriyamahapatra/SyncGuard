package com.syncguard.syncguard.Entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity 
@Table(name = "import_jobs")

public class ImportJob {
    @Id 
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    
    private Integer importedCount=0;
    private String fileName;
    private String status;

    private LocalDateTime createdAt;

    public ImportJob(){

    }
    public ImportJob(String fileName, String status) {
        this.fileName = fileName;
        this.status = status;
        this.importedCount = 0;
        this.createdAt = LocalDateTime.now();
    }

    public Integer getImportedCount() {
        return importedCount;
    }
    public void setImportedCount(Integer importedCount) {
        this.importedCount = importedCount;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getFileName() {
        return fileName;
    }
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
        
}
