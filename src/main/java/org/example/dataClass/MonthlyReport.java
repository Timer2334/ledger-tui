package org.example.dataClass;

public record MonthlyReport(
        String itemName,
        boolean isExpense,
        int quantity,
        int sumOfOne
) {

}
