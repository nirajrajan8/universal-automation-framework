package com.automation.utils;

import com.automation.exceptions.AutomationException;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ReportManager {

    private static final Logger logger = LogManager.getLogger(ReportManager.class);
    private static ReportManager instance;
    private ExtentReports extentReports;
    private String reportPath;
    private ConfigManager config;

    private ReportManager() {
        config = ConfigManager.getInstance();
        initializeExtentReports();
    }

    public static synchronized ReportManager getInstance() {
        if (instance == null) {
            instance = new ReportManager();
        }
        return instance;
    }

    /**
     * Initialize Extent Reports
     */
    private void initializeExtentReports() {
        try {
            // Create reports directory if it doesn't exist
            String reportsDir = config.getProperty("reports.directory", "test-output/reports");
            new File(reportsDir).mkdirs();

            // Generate report file name with timestamp
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            reportPath = reportsDir + "/ExtentReport_" + timestamp + ".html";

            // Configure Spark Reporter
            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
            configureSparkReporter(sparkReporter);

            // Initialize Extent Reports
            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);

            // Add system information
            addSystemInformation();

            logger.info("Extent Reports initialized successfully. Report path: {}", reportPath);

        } catch (Exception e) {
            logger.error("Failed to initialize Extent Reports", e);
            throw new AutomationException("Failed to initialize reports", e);
        }
    }

    /**
     * Configure Spark Reporter settings
     */
    private void configureSparkReporter(ExtentSparkReporter sparkReporter) {
        sparkReporter.config().setTheme(Theme.STANDARD);
        sparkReporter.config().setDocumentTitle(config.getProperty("report.title", "Automation Test Report"));
        sparkReporter.config().setReportName(config.getProperty("report.name", "Test Execution Report"));
        sparkReporter.config().setTimeStampFormat("dd-MM-yyyy HH:mm:ss");

        // Custom CSS for better appearance
//        String css = """
//            .test-info { background-color: #f8f9fa; padding: 10px; border-radius: 5px; margin: 10px 0; }
//            .step-info { background-color: #e3f2fd; padding: 8px; border-left: 4px solid #2196f3; margin: 5px 0; }
//            .error-info { background-color: #ffebee; padding: 8px; border-left: 4px solid #f44336; margin: 5px 0; }
//            """;
//        sparkReporter.config().setCss(css);

//        // JavaScript for enhanced functionality
//        String js = """
//            $(document).ready(function() {
//                $('[data-toggle="tooltip"]').tooltip();
//            });
//            """;
//        sparkReporter.config().setJs(js);
    }

    /**
     * Add system information to the report
     */
    private void addSystemInformation() {
        extentReports.setSystemInfo("Operating System", System.getProperty("os.name"));
        extentReports.setSystemInfo("OS Version", System.getProperty("os.version"));
        extentReports.setSystemInfo("Java Version", System.getProperty("java.version"));
        extentReports.setSystemInfo("User Name", System.getProperty("user.name"));
        extentReports.setSystemInfo("Environment", config.getProperty("test.environment", "Not Specified"));
        extentReports.setSystemInfo("Browser", config.getProperty("browser.name", "Not Specified"));
        extentReports.setSystemInfo("Execution Mode", config.getProperty("execution.mode", "Local"));

        String buildNumber = config.getProperty("build.number");
        if (buildNumber != null) {
            extentReports.setSystemInfo("Build Number", buildNumber);
        }

        String buildUrl = config.getProperty("build.url");
        if (buildUrl != null) {
            extentReports.setSystemInfo("Build URL", buildUrl);
        }
    }

    /**
     * Create a new test in the report
     */
    public ExtentTest createTest(String testName) {
        return createTest(testName, "");
    }

    /**
     * Create a new test with description
     */
    public ExtentTest createTest(String testName, String description) {
        try {
            ExtentTest test = extentReports.createTest(testName, description);
            logger.debug("Created test in report: {}", testName);
            return test;
        } catch (Exception e) {
            logger.error("Failed to create test in report: {}", testName, e);
            throw new AutomationException("Failed to create test in report", e);
        }
    }

    /**
     * Create a new test with categories
     */
    public ExtentTest createTest(String testName, String description, String... categories) {
        try {
            ExtentTest test = extentReports.createTest(testName, description);
            for (String category : categories) {
                test.assignCategory(category);
            }
            logger.debug("Created test with categories in report: {}", testName);
            return test;
        } catch (Exception e) {
            logger.error("Failed to create test with categories in report: {}", testName, e);
            throw new AutomationException("Failed to create test in report", e);
        }
    }

    /**
     * Log info message to test
     */
    public void logInfo(ExtentTest test, String message) {
        if (test != null) {
            test.log(Status.INFO, message);
        }
    }

    /**
     * Log pass message to test
     */
    public void logPass(ExtentTest test, String message) {
        if (test != null) {
            test.log(Status.PASS, message);
        }
    }

    /**
     * Log fail message to test
     */
    public void logFail(ExtentTest test, String message) {
        if (test != null) {
            test.log(Status.FAIL, message);
        }
    }

    /**
     * Log warning message to test
     */
    public void logWarning(ExtentTest test, String message) {
        if (test != null) {
            test.log(Status.WARNING, message);
        }
    }

    /**
     * Log skip message to test
     */
    public void logSkip(ExtentTest test, String message) {
        if (test != null) {
            test.log(Status.SKIP, message);
        }
    }

    /**
     * Add screenshot to test
     */
    public void addScreenshot(ExtentTest test, String screenshotPath) {
        addScreenshot(test, screenshotPath, "Screenshot");
    }

    /**
     * Add screenshot with custom title
     */
    public void addScreenshot(ExtentTest test, String screenshotPath, String title) {
        try {
            if (test != null) {
                test.addScreenCaptureFromPath(screenshotPath, title);
            }
        } catch (Exception e) {
            logger.error("Failed to add screenshot to report", e);
        }
    }

    /**
     * Add base64 screenshot to test
     */
    public void addBase64Screenshot(ExtentTest test, String base64Screenshot) {
        addBase64Screenshot(test, base64Screenshot, "Screenshot");
    }

    /**
     * Add base64 screenshot with custom title
     */
    public void addBase64Screenshot(ExtentTest test, String base64Screenshot, String title) {
        try {
            if (test != null) {
                test.addScreenCaptureFromBase64String(base64Screenshot, title);
            }
        } catch (Exception e) {
            logger.error("Failed to add base64 screenshot to report", e);
        }
    }

    /**
     * Create a child test (for grouped tests)
     */
    public ExtentTest createChildTest(ExtentTest parentTest, String childTestName) {
        return createChildTest(parentTest, childTestName, "");
    }

    /**
     * Create a child test with description
     */
    public ExtentTest createChildTest(ExtentTest parentTest, String childTestName, String description) {
        try {
            ExtentTest childTest = parentTest.createNode(childTestName, description);
            logger.debug("Created child test: {}", childTestName);
            return childTest;
        } catch (Exception e) {
            logger.error("Failed to create child test: {}", childTestName, e);
            throw new AutomationException("Failed to create child test", e);
        }
    }

    /**
     * Flush the reports (save all data)
     */
    public void flush() {
        try {
            if (extentReports != null) {
                extentReports.flush();
                logger.info("Extent Reports flushed successfully");
            }
        } catch (Exception e) {
            logger.error("Failed to flush Extent Reports", e);
        }
    }

    /**
     * Get the ExtentReports instance
     */
    public ExtentReports getExtentReports() {
        return extentReports;
    }

    /**
     * Get the report file path
     */
    public String getReportPath() {
        return reportPath;
    }

    /**
     * Generate PDF report (basic implementation)
     */
    public void generatePDFReport() {
        try {
            String pdfPath = reportPath.replace(".html", ".pdf");

            // This is a placeholder for PDF generation
            // You would need to implement HTML to PDF conversion
            // using libraries like iText, OpenPDF, or Puppeteer

            logger.info("PDF report generation initiated: {}", pdfPath);

            // Basic PDF generation implementation would go here
            // For now, we'll just log that it's requested
            logger.warn("PDF report generation not fully implemented. HTML report available at: {}", reportPath);

        } catch (Exception e) {
            logger.error("Failed to generate PDF report", e);
        }
    }

    /**
     * Archive old reports (keep only last N reports)
     */
    public void archiveOldReports(int maxReportsToKeep) {
        try {
            String reportsDir = config.getProperty("reports.directory", "test-output/reports");
            File reportsDirFile = new File(reportsDir);

            if (!reportsDirFile.exists()) {
                return;
            }

            File[] reportFiles = reportsDirFile.listFiles((dir, name) ->
                    name.startsWith("ExtentReport_") && name.endsWith(".html"));

            if (reportFiles != null && reportFiles.length > maxReportsToKeep) {
                // Sort by last modified date
                java.util.Arrays.sort(reportFiles,
                        (f1, f2) -> Long.compare(f1.lastModified(), f2.lastModified()));

                // Delete older reports
                int filesToDelete = reportFiles.length - maxReportsToKeep;
                for (int i = 0; i < filesToDelete; i++) {
                    if (reportFiles[i].delete()) {
                        logger.debug("Archived old report: {}", reportFiles[i].getName());
                    }
                }

                logger.info("Archived {} old reports", filesToDelete);
            }

        } catch (Exception e) {
            logger.error("Failed to archive old reports", e);
        }
    }
}