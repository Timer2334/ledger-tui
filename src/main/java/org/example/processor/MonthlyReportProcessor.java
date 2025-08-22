package org.example.processor;

import org.example.dataClass.MonthData;
import org.example.dataClass.MonthName;
import org.example.dataClass.MonthlyReport;
import org.example.dataClass.YearData;
import org.example.utils.Pair;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;

import static org.example.utils.Utils.readFileContentsOrNull;

public final class MonthlyReportProcessor {

    public static void processMonthlyReportFile(Path path, HashMap<Integer, YearData> reportsByMonth) {

        Pair<Integer, Byte> yearMonth = extractYearMonth(path);
        int year = yearMonth.first();
        Byte month = yearMonth.second();

        MonthData monthData = calculateMonthData(getDataFromFile(path));

        if (!reportsByMonth.containsKey(year)) {
            reportsByMonth.put(year, new YearData(new MonthData[12]));
        }
        YearData yearData = reportsByMonth.get(year);
        if (yearData.months()[month - 1] != null) {
            if (!yearData.months()[month - 1].equals(monthData))
                throw new IllegalStateException("Несостыковка данных " + MonthName.fromIndex(month) + " " + year);
        } else {
            yearData.months()[month - 1] = monthData;
        }
    }

    private static MonthData calculateMonthData(ArrayList<MonthlyReport> arrayList) {
        long totalRevenue = 0L;
        long totalCost = 0L;
        String profitLeaderName = "";
        int profitLeaderQuantity = 0;
        String largestExpenseName = "";
        long largestExpenseAmount = 0;
        long profitLeaderAmount = 0;
        for (MonthlyReport monthlyReport : arrayList) {
            long sum = ((long) monthlyReport.sumOfOne()) * monthlyReport.quantity();
            if (monthlyReport.isExpense()) {
                totalCost += sum;
                if (largestExpenseAmount < sum) {
                    largestExpenseAmount = sum;
                    largestExpenseName = monthlyReport.itemName();
                }
            } else {
                totalRevenue += sum;
                if (profitLeaderAmount < sum) {
                    profitLeaderAmount = sum;
                    profitLeaderQuantity = monthlyReport.quantity();
                    profitLeaderName = monthlyReport.itemName();
                }
            }
        }
        return new MonthData(totalRevenue, totalCost, profitLeaderName, profitLeaderQuantity, largestExpenseName, largestExpenseAmount);
    }

    private static Pair<Integer, Byte> extractYearMonth(Path path) {
        String nameFile = path.getFileName().toString().substring(2, 8);
        int year = Short.parseShort(nameFile.substring(0, 4));
        byte month = Byte.parseByte(nameFile.substring(4, 6));
        return new Pair<>(year, month);
    }

    private static ArrayList<MonthlyReport> getDataFromFile(Path path) {
        String string = readFileContentsOrNull(path);
        try (BufferedReader reader = new BufferedReader(new StringReader(string))) {
            String line;
            reader.readLine();
            ArrayList<MonthlyReport> arrayList = new ArrayList<>();
            while ((line = reader.readLine()) != null) {
                String[] matrix = line.split(",");
                MonthlyReport monthlyReport = new MonthlyReport(
                        matrix[0],
                        matrix[1].trim().equals("TRUE"),
                        Integer.parseInt(matrix[2].trim()),
                        Integer.parseInt(matrix[3].trim())
                );
                arrayList.add(monthlyReport);
            }
            return arrayList;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private MonthlyReportProcessor() {
        throw new AssertionError("Cannot instantiate utility class");
    }
}