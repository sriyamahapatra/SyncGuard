package com.syncguard.syncguard.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.syncguard.syncguard.Entity.ImportJob;

public interface ImportJobRepository extends JpaRepository<ImportJob, Long> {
    
}
