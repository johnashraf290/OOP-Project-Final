package com.semiramis.repo;

import java.util.ArrayList;

public interface AnalyticsRepository {
    ArrayList<SaleFact> sales();
    ArrayList<LineFact> lines();
}
