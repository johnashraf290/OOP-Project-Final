package com.semiramis.repo;

public interface ReportRepository {
    ReportTable invoiceTotals();
    ReportTable agencyCommissions();
    ReportTable drawerVariances();
    ReportTable stockValue();
}
