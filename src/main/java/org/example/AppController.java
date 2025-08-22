package org.example;

import org.example.dataClass.YearData;
import org.example.processor.AnnualReportProcessor;
import org.example.processor.MonthlyReportProcessor;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;


public class AppController {
    public static void processAnnualReportFile(
            File annualReport,
            HashMap<Integer, YearData> reportsByYear
    ) {
        if (annualReport != null) {
            Path path = Path.of(annualReport.getPath());
            if (Files.exists(path)) {
                if (Files.isRegularFile(path)) {
                    if (path.getFileName().toString().startsWith("y")) {
                        AnnualReportProcessor.processAnnualReportFile(path, reportsByYear);
                    }
                }
            }
        }
    }

    public static void processMonthlyReportFile(
            File monthlyReport,
            HashMap<Integer, YearData> reportsByMonth
    ) {
        if (monthlyReport != null) {
            Path path = Path.of(monthlyReport.getPath());
            if (Files.exists(path)) {
                if (Files.isDirectory(path)) {
                    try (DirectoryStream<Path> stream = Files.newDirectoryStream(path)) {
                        for (Path childPath : stream) {
                            if (Files.isRegularFile(childPath) && childPath.getFileName().toString().startsWith("m")) {
                                MonthlyReportProcessor.processMonthlyReportFile(childPath, reportsByMonth);
                            }
                        }
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    }

    private AppController() {
            throw new AssertionError("Cannot instantiate this class");
        }
    }
