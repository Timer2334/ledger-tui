package org.example.processor;

import org.example.dataClass.YearData;
import org.example.utils.Pair;

import java.util.HashMap;
import java.util.HashSet;

public class DataReconciliation {
    /**
     * Performs data reconciliation between yearly and monthly reports.
     *
     * @param reportsByYear  map of yearly reports
     * @param reportsByMonth map of monthly reports
     * @return {@link Pair} containing the year and month when a mismatch was found;
     *         the {@code first} element is the year, the {@code second} element is the month;
     *         returns {@code null} if all data matches
     */
    public static Pair<Integer, Integer> processDataReconciliation(HashMap<Integer, YearData> reportsByMonth, HashMap<Integer, YearData> reportsByYear) {
        HashSet<Integer> commonYears = new HashSet<>((reportsByMonth.size() < reportsByYear.size()) ? reportsByMonth.keySet() : reportsByYear.keySet());
        commonYears.retainAll((reportsByMonth.size() < reportsByYear.size()) ? reportsByYear.keySet() : reportsByMonth.keySet());
        for (int year : commonYears) {
            YearData firstReport = reportsByYear.get(year);
            YearData secondReport = reportsByMonth.get(year);
            for (int month = 0; month < 12; month++) {
                if (firstReport.months()[month] == null || secondReport.months()[month] == null)
                    continue;
                if (!firstReport.months()[month].equals(secondReport.months()[month])) {
                    return new Pair<>(year, month);
                }
            }
        }
        return null;
    }

    private DataReconciliation() {
        throw new AssertionError("Cannot instantiate this class");
    }
}
