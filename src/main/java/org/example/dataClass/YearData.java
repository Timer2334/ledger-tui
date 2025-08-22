package org.example.dataClass;

import java.util.Arrays;

public record YearData(MonthData[] months) {

    public long[] monthlyProfit() {
        long[] monthlyProfit = new long[12];
        for (int index = 0; index < 12; index++) {
            MonthData month = months[index];
            if (month != null) {
                monthlyProfit[index] = month.totalRevenue() - month.totalCost();
            }
        }
        return monthlyProfit;
    }

    public long averageMonthlyExpense() {
        long averageMonthlyExpense = 0L;
        int count = 0;

        for (MonthData month : months) {
            if (month != null) {
                count++;
            }
        }

        for (MonthData month : months) {
            if (month != null) {
                averageMonthlyExpense += month.totalCost() / count;
            }
        }
        return averageMonthlyExpense;
    }

    public long averageMonthlyRevenue() {
        long averageMonthlyRevenue = 0L;
        int count = 0;

        for (MonthData month : months) {
            if (month != null) {
                count++;
            }
        }

        for (MonthData month : months) {
            if (month != null) {
                averageMonthlyRevenue += month.totalRevenue() / count;
            }
        }
        return averageMonthlyRevenue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        YearData yearData = (YearData) o;
        return Arrays.equals(months, yearData.months);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(months);
    }
}
