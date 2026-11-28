
package com.syncguard.syncguard.DTO;

import java.util.List;

public class CsvImportResult {

    private int totalRows;
    private int importedCount;
    private int failedCount;
    private List<String> errors;

    private long parseValidationMs;
    private long duplicateLookupMs;
    private long databaseSaveMs;
    private long totalProcessingMs;

    public CsvImportResult(
            int totalRows,
            int importedCount,
            int failedCount,
            List<String> errors,
            long parseValidationMs,
            long duplicateLookupMs,
            long databaseSaveMs,
            long totalProcessingMs
    ) {
        this.totalRows = totalRows;
        this.importedCount = importedCount;
        this.failedCount = failedCount;
        this.errors = errors;
        this.parseValidationMs = parseValidationMs;
        this.duplicateLookupMs = duplicateLookupMs;
        this.databaseSaveMs = databaseSaveMs;
        this.totalProcessingMs = totalProcessingMs;
    }

    public int getTotalRows() {
        return totalRows;
    }

    public int getImportedCount() {
        return importedCount;
    }

    public int getFailedCount() {
        return failedCount;
    }

    public List<String> getErrors() {
        return errors;
    }

    public long getParseValidationMs() {
        return parseValidationMs;
    }

    public long getDuplicateLookupMs() {
        return duplicateLookupMs;
    }

    public long getDatabaseSaveMs() {
        return databaseSaveMs;
    }

    public long getTotalProcessingMs() {
        return totalProcessingMs;
    }
}
