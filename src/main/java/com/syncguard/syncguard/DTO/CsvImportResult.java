
package com.syncguard.syncguard.DTO;

import java.util.List;

public class CsvImportResult {

    private int totalRows;
    private int importedCount;
    private int failedCount;
    private List<String> errors;

    public CsvImportResult(int totalRows, int importedCount,
                           int failedCount, List<String> errors) {
        this.totalRows = totalRows;
        this.importedCount = importedCount;
        this.failedCount = failedCount;
        this.errors = errors;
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
}
