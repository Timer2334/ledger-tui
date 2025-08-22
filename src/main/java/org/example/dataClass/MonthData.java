package org.example.dataClass;
import java.util.Objects;

public record MonthData(
        long totalRevenue,
        long totalCost,
        String profitLeaderName,
        Integer profitLeaderQuantity,
        String largestExpenseName,
        Long largestExpenseAmount
) {

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MonthData that = (MonthData) o;
        return totalRevenue == that.totalRevenue &&
                totalCost == that.totalCost;
    }

    @Override
    public int hashCode() {
        return Objects.hash(totalRevenue, totalCost);
    }
}
