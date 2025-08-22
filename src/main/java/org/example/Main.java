package org.example;


import org.example.dataClass.YearData;

import java.util.HashMap;

import static org.example.UI.runGUI;

public class Main {
    public static void main(String[] args) {
        HashMap<Integer, YearData> reportsByYear = new HashMap<>();
        HashMap<Integer, YearData> reportsByMonth = new HashMap<>();
        runGUI(reportsByMonth, reportsByYear);
    }
}