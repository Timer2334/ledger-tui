package org.example.dataClass;

public enum MonthName {
    JANUARY(1),
    FEBRUARY(2),
    MARCH(3),
    APRIL(4),
    MAY(5),
    JUNE(6),
    JULY(7),
    AUGUST(8),
    SEPTEMBER(9),
    OCTOBER(10),
    NOVEMBER(11),
    DECEMBER(12);

    private final int i;

    MonthName(int i) {
        this.i = i;
    }

    public int getIndex() {
        return i;
    }

    public static MonthName fromIndex(int index) {
        for (MonthName month : values()) {
            if (month.getIndex() == index) {
                return month;
            }
        }
        throw new IllegalArgumentException("Invalid month index: " + index);
    }
}