package org.example;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.*;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.dialogs.*;
import com.googlecode.lanterna.gui2.table.Table;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import org.example.dataClass.MonthData;
import org.example.dataClass.MonthName;
import org.example.dataClass.YearData;
import org.example.utils.Pair;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;


import static org.example.AppController.processAnnualReportFile;
import static org.example.AppController.processMonthlyReportFile;
import static org.example.processor.DataReconciliation.processDataReconciliation;

public final class UI {
    public static void runGUI(HashMap<Integer, YearData> reportsByMonth, HashMap<Integer, YearData> reportsByYear) {
        Screen screen = createScreen();
        assert screen != null;
        MultiWindowTextGUI gui = new MultiWindowTextGUI(screen);
        aboutThisProgram(gui);
        menu(
                gui,
                () -> processAnnualReportFile(selectAnnualReportFile(gui), reportsByYear),
                () -> processMonthlyReportFile(selectMonthlyReportFile(gui), reportsByMonth),
                () -> Message(gui, processDataReconciliation(reportsByMonth, reportsByYear)),
                () -> displayAnnualReportInfo(gui, reportsByYear),
                () -> displayMonthlyReportsInfo(gui, reportsByMonth)
        );
        stopScreen(screen);
    }

    private static int displaySelectYears(MultiWindowTextGUI gui, HashMap<Integer, YearData> reports) {
        AtomicInteger result = new AtomicInteger(-1);
        ActionListDialogBuilder actionListDialogBuilder = new ActionListDialogBuilder()
                .setTitle("Select Years")
                .setCloseAutomaticallyOnAction(true);

        for (Integer year : reports.keySet()) {
            actionListDialogBuilder.addAction(year.toString(), () -> result.set(year));
        }
        if (!reports.isEmpty()) {
            actionListDialogBuilder.build().showDialog(gui);
        } else {
            new MessageDialogBuilder()
                    .setText("No years found. Please add reports first.")
                    .build()
                    .showDialog(gui);
        }
        return result.get();
    }

    private static void displayMonthlyReportsInfo(MultiWindowTextGUI gui, HashMap<Integer, YearData> reportsByMonth) {
        int year = displaySelectYears(gui, reportsByMonth);

        Window oldWindow = gui.getActiveWindow();
        oldWindow.setVisible(false);

        BasicWindow tableWindow = new BasicWindow(String.valueOf(year));
        tableWindow.setHints(Set.of(Window.Hint.CENTERED));

        Panel panel = new Panel();
        panel.setLayoutManager((new GridLayout(1)).setLeftMarginSize(1).setRightMarginSize(1));

        Table<String> table = new Table<>(
                "Month",
                "Revenue",
                "Cost",
                "Top Profit",
                "Qty",
                "Top Expense",
                "Amount"
        );

        if (year != -1) {
            MonthData[] monthData = reportsByMonth.get(year).months();
            for (int i = 0; i < 12; i++) {
                if (monthData[i] != null) {
                    table.getTableModel().addRow(
                            MonthName.fromIndex(i + 1).toString(),
                            String.valueOf(monthData[i].totalRevenue()),
                            String.valueOf(monthData[i].totalCost()),
                            monthData[i].profitLeaderName(),
                            monthData[i].profitLeaderQuantity().toString(),
                            monthData[i].largestExpenseName(),
                            monthData[i].largestExpenseAmount().toString()
                    );
                }
            }
            panel.addComponent(table);
            panel.addComponent(new EmptySpace());
            showTableWithCancelButton(gui, oldWindow, tableWindow, panel);
        } else {
            oldWindow.setVisible(true);
        }
    }

    private static void displayAnnualReportInfo(MultiWindowTextGUI gui, HashMap<Integer, YearData> reportsByYear) {
        int year = displaySelectYears(gui, reportsByYear);

        Window oldWindow = gui.getActiveWindow();
        oldWindow.setVisible(false);

        BasicWindow tableWindow = new BasicWindow(String.valueOf(year));
        tableWindow.setHints(Set.of(Window.Hint.CENTERED));

        Panel panel = new Panel();
        panel.setLayoutManager((new GridLayout(1)).setLeftMarginSize(1).setRightMarginSize(1));

        Table<String> table = new Table<>(
                "Month",
                "Total Profit"
        );

        if (year != -1) {
            MonthData[] monthData = reportsByYear.get(year).months();
            for (int i = 0; i < 12; i++) {
                if (monthData[i] != null) {
                    table.getTableModel().addRow(
                            MonthName.fromIndex(i + 1).toString(),
                            String.valueOf(monthData[i].totalRevenue() - monthData[i].totalCost())
                    );
                }
            }
            panel.addComponent(table);
            panel.addComponent(new EmptySpace());
            panel.addComponent(new Label("Average Monthly Revenue: " + reportsByYear.get(year).averageMonthlyRevenue()));
            panel.addComponent(new Label("Average Monthly Expense: " + reportsByYear.get(year).averageMonthlyExpense()));
            showTableWithCancelButton(gui, oldWindow, tableWindow, panel);
        } else {
            oldWindow.setVisible(true);
        }
    }

    private static void showTableWithCancelButton(MultiWindowTextGUI gui, Window oldWindow, BasicWindow tableWindow, Panel panel) {
        Panel buttonPanel = new Panel();
        buttonPanel.setLayoutManager((new GridLayout(2)).setHorizontalSpacing(1));
        buttonPanel.addComponent((new Button(LocalizedString.Cancel.toString(), () -> {
            tableWindow.close();
            oldWindow.setVisible(true);
        })).setLayoutData(GridLayout.createLayoutData(GridLayout.Alignment.CENTER, GridLayout.Alignment.CENTER, true, false)));
        (buttonPanel.setLayoutData(GridLayout.createLayoutData(GridLayout.Alignment.END, GridLayout.Alignment.CENTER, false, false))).addTo(panel);
        tableWindow.setComponent(panel);
        gui.addWindowAndWait(tableWindow);
    }

    private static File selectMonthlyReportFile(MultiWindowTextGUI gui) {
        return new DirectoryDialogBuilder()
                .setTitle("Select directory")
                .setActionLabel("Select")
                .build()
                .showDialog(gui);
    }

    private static File selectAnnualReportFile(MultiWindowTextGUI gui) {
        return new FileDialogBuilder()
                .setTitle("Select File")
                .setActionLabel("Select")
                .build()
                .showDialog(gui);
    }

    private static void menu(MultiWindowTextGUI gui, Runnable addAnnualReport, Runnable addMonthlyReport, Runnable reportReconciliation, Runnable displayAnnualReportInfo, Runnable displayMonthlyReportsInfo) {
        new ActionListDialogBuilder()
                .setTitle("Menu")
                .setDescription("Select an action")
                .addAction("Add Annual Report", addAnnualReport)
                .addAction("Add Monthly Report", addMonthlyReport)
                .addAction("Report Reconciliation", reportReconciliation)
                .addAction("View Annual Report Data", displayAnnualReportInfo)
                .addAction("View Monthly Reports Data", displayMonthlyReportsInfo)
                .setCloseAutomaticallyOnAction(false)
                .build()
                .showDialog(gui);
    }

    private static void Message(MultiWindowTextGUI gui, Pair<Integer, Integer> pair) {
        new MessageDialogBuilder()
                .setTitle("")
                .setText((pair == null) ? "No discrepancies" : "Discrepancies found: " + MonthName.fromIndex(pair.second() + 1) + " " + pair.first())
                .addButton(MessageDialogButton.Continue)
                .build()
                .showDialog(gui);
    }

    private static void aboutThisProgram(MultiWindowTextGUI gui) {
        BasicWindow window = new BasicWindow();

        window.setHints(Set.of(
                Window.Hint.CENTERED,
                Window.Hint.NO_POST_RENDERING,
                Window.Hint.NO_DECORATIONS
        ));


        Panel panel = new Panel(new LinearLayout(Direction.VERTICAL));
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));
        panel.addComponent(new Label(" Accounting Automation ").setLayoutData(LinearLayout.createLayoutData(LinearLayout.Alignment.Center)));
        panel.addComponent(new Label("Version: 0.1").setLayoutData(LinearLayout.createLayoutData(LinearLayout.Alignment.Center)));
        panel.addComponent(new Label("by Timer2334").setLayoutData(LinearLayout.createLayoutData(LinearLayout.Alignment.Center)));
        panel.addComponent(new EmptySpace(new TerminalSize(0, 1)));

        window.setComponent(panel);

        window.addWindowListener(new WindowListenerAdapter() {
            @Override
            public void onUnhandledInput(Window basePane, KeyStroke keyStroke, AtomicBoolean hasBeenHandled) {
                window.close();
                hasBeenHandled.set(true);
            }
        });

        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                window.close();
            }
        }, 1500);

        gui.addWindow(window);
        gui.waitForWindowToClose(window);
    }

    private static Screen createScreen() {
        try {
            Screen screen = new DefaultTerminalFactory().createScreen();
            screen.startScreen();
            return screen;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private static void stopScreen(Screen screen) {
        try {
            screen.stopScreen();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private UI() {
        throw new AssertionError("Cannot instantiate ui class");
    }
}
