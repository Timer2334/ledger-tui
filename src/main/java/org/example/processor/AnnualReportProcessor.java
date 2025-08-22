package org.example.processor;

import org.example.dataClass.MonthData;
import org.example.dataClass.MonthName;
import org.example.dataClass.YearData;
import org.example.dataClass.YearlyReport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;

import static org.example.utils.Utils.readFileContentsOrNull;

public final class AnnualReportProcessor {
    public static void processAnnualReportFile(Path path, HashMap<Integer, YearData> reportsByYear) {
        int year = extractYear(path);
        YearData yearData = calculateYearlyData(getDataFromFile(path));
        if (reportsByYear.containsKey(year)) {
            if (!reportsByYear.get(year).equals(yearData)) {
                throw new IllegalStateException("Несостыковка данных " + year);
            }
        } else {
            reportsByYear.put(year, yearData);
        }
    }

    private static YearData calculateYearlyData(ArrayList<YearlyReport> arrayList) {
        YearData yearData = new YearData(new MonthData[12]);
        Long totalRevenue = null;
        Long totalCost = null;
        for (YearlyReport item : arrayList) {
            if (item.isExpense()) {
                totalCost = item.amount();
            } else {
                totalRevenue = item.amount();
            }
            if (totalCost != null && totalRevenue != null) {
                yearData.months()[item.month().getIndex() - 1] = new MonthData(
                        totalRevenue,
                        totalCost,
                        null,
                        null,
                        null,
                        null
                );
            }
        }
        return yearData;
    }

    private static ArrayList<YearlyReport> getDataFromFile(Path path) {
        String string = readFileContentsOrNull(path);
        try (BufferedReader reader = new BufferedReader(new StringReader(string))) {
            String line;
            reader.readLine();
            ArrayList<YearlyReport> arrayList = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                String[] matrix = line.split(",");
                YearlyReport yearlyReport = new YearlyReport(
                        MonthName.fromIndex(Integer.parseInt(matrix[0].trim())),
                        Long.parseLong(matrix[1].trim()),
                        matrix[2].trim().equals("true")
                );
                arrayList.add(yearlyReport);
            }
            return arrayList;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static int extractYear(Path path) {
        return Short.parseShort(path.getFileName().toString().substring(2, 6));
    }

    private AnnualReportProcessor() {
        throw new AssertionError("Cannot instantiate this class");
    }

}
