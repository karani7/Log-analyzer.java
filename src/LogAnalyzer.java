import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class LogAnalyzer {

    // Map to store error types and their counts
    private Map<String, Integer> errorCounts;

    // Map to store error messages for each type
    private Map<String, List<String>> errorMessages;

    // Store log entries for detailed analysis
    private List<LogEntry> logEntries;

    public LogAnalyzer() {
        errorCounts = new HashMap<>();
        errorMessages = new HashMap<>();
        logEntries = new ArrayList<>();
    }

    // Inner class to represent a log entry
    static class LogEntry {
        String timestamp;
        String level;
        String message;

        LogEntry(String timestamp, String level, String message) {
            this.timestamp = timestamp;
            this.level = level;
            this.message = message;
        }

        @Override
        public String toString() {
            return String.format("[%s] %s: %s", timestamp, level, message);
        }
    }

    /**
     * Parse and analyze a log file
     */
    public void analyzeLogFile(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            int lineNum = 0;

            while ((line = br.readLine()) != null) {
                lineNum++;
                parseLine(line, lineNum);
            }

            System.out.println("✓ Successfully analyzed " + filename);
            System.out.println("  Total entries: " + logEntries.size());

        } catch (FileNotFoundException e) {
            System.err.println("Error: File not found - " + filename);
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }

    /**
     * Parse a single log line
     * Expected format: [timestamp] LEVEL: message
     */
    private void parseLine(String line, int lineNum) {
        try {
            // Skip empty lines
            if (line.trim().isEmpty()) return;

            // Parse timestamp
            int timestampEnd = line.indexOf(']');
            if (timestampEnd == -1) return;

            String timestamp = line.substring(1, timestampEnd);

            // Parse level
            String rest = line.substring(timestampEnd + 2);
            int levelEnd = rest.indexOf(':');
            if (levelEnd == -1) return;

            String level = rest.substring(0, levelEnd).trim();
            String message = rest.substring(levelEnd + 1).trim();

            // Create log entry
            LogEntry entry = new LogEntry(timestamp, level, message);
            logEntries.add(entry);

            // Count errors
            if (level.equals("ERROR") || level.equals("FATAL")) {
                String errorType = extractErrorType(message);
                errorCounts.put(errorType, errorCounts.getOrDefault(errorType, 0) + 1);

                // Store error message
                errorMessages.computeIfAbsent(errorType, k -> new ArrayList<>()).add(message);
            }

        } catch (Exception e) {
            System.err.println("Warning: Could not parse line " + lineNum + ": " + line);
        }
    }

    /**
     * Extract error type from message
     */
    private String extractErrorType(String message) {
        // Look for common error patterns
        if (message.contains("NullPointerException")) return "NullPointerException";
        if (message.contains("FileNotFoundException")) return "FileNotFoundException";
        if (message.contains("IOException")) return "IOException";
        if (message.contains("SQLException")) return "SQLException";
        if (message.contains("Connection")) return "ConnectionError";
        if (message.contains("Timeout")) return "TimeoutError";
        if (message.contains("Authentication")) return "AuthenticationError";
        if (message.contains("Permission")) return "PermissionError";
        if (message.contains("OutOfMemory")) return "OutOfMemoryError";

        // Generic error
        return "GeneralError";
    }

    /**
     * Generate and display summary report
     */
    public void generateReport() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("              LOG ANALYSIS REPORT");
        System.out.println("=".repeat(60));

        // Overall statistics
        long errorCount = logEntries.stream()
                .filter(e -> e.level.equals("ERROR") || e.level.equals("FATAL"))
                .count();
        long warningCount = logEntries.stream()
                .filter(e -> e.level.equals("WARN"))
                .count();
        long infoCount = logEntries.stream()
                .filter(e -> e.level.equals("INFO"))
                .count();

        System.out.println("\n📊 OVERALL STATISTICS");
        System.out.println("-".repeat(60));
        System.out.println("Total log entries:     " + logEntries.size());
        System.out.println("Errors (ERROR/FATAL):  " + errorCount);
        System.out.println("Warnings:              " + warningCount);
        System.out.println("Info messages:         " + infoCount);

        // Error breakdown
        if (!errorCounts.isEmpty()) {
            System.out.println("\n🔴 ERROR BREAKDOWN");
            System.out.println("-".repeat(60));

            // Sort errors by frequency
            List<Map.Entry<String, Integer>> sortedErrors = errorCounts.entrySet()
                    .stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .collect(Collectors.toList());

            for (Map.Entry<String, Integer> entry : sortedErrors) {
                System.out.printf("%-30s : %d occurrences\n",
                        entry.getKey(), entry.getValue());
            }

            // Most frequent issue
            System.out.println("\n⚠️  MOST FREQUENT ISSUE");
            System.out.println("-".repeat(60));
            Map.Entry<String, Integer> topError = sortedErrors.get(0);
            System.out.println("Type: " + topError.getKey());
            System.out.println("Count: " + topError.getValue());
            System.out.println("\nExample messages:");

            List<String> messages = errorMessages.get(topError.getKey());
            int samplesToShow = Math.min(3, messages.size());
            for (int i = 0; i < samplesToShow; i++) {
                System.out.println("  " + (i + 1) + ". " + messages.get(i));
            }

            // Recommendations
            System.out.println("\n💡 RECOMMENDATIONS");
            System.out.println("-".repeat(60));
            provideRecommendations(topError.getKey());
        } else {
            System.out.println("\n✅ No errors found in the log files!");
        }

        System.out.println("\n" + "=".repeat(60));
    }

    /**
     * Provide recommendations based on error type
     */
    private void provideRecommendations(String errorType) {
        switch (errorType) {
            case "NullPointerException":
                System.out.println("• Add null checks before object access");
                System.out.println("• Use Optional<T> for nullable values");
                System.out.println("• Review initialization logic");
                break;
            case "ConnectionError":
                System.out.println("• Implement connection retry logic");
                System.out.println("• Check network configuration");
                System.out.println("• Verify service endpoints are accessible");
                break;
            case "TimeoutError":
                System.out.println("• Increase timeout thresholds");
                System.out.println("• Optimize slow operations");
                System.out.println("• Check for blocking operations");
                break;
            case "AuthenticationError":
                System.out.println("• Verify credentials are correct");
                System.out.println("• Check token expiration");
                System.out.println("• Review authentication flow");
                break;
            default:
                System.out.println("• Review error logs in detail");
                System.out.println("• Add better error handling");
                System.out.println("• Consider implementing monitoring alerts");
        }
    }

    /**
     * Save report to file
     */
    public void saveReportToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("LOG ANALYSIS REPORT");
            writer.println("Generated: " + new Date());
            writer.println("=".repeat(60));
            writer.println("\nTotal Entries: " + logEntries.size());
            writer.println("\nError Counts:");

            errorCounts.entrySet().stream()
                    .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                    .forEach(e -> writer.printf("  %-30s : %d\n", e.getKey(), e.getValue()));

            System.out.println("✓ Report saved to " + filename);
        } catch (IOException e) {
            System.err.println("Error saving report: " + e.getMessage());
        }
    }

    // Main method for testing
    public static void main(String[] args) {
        // Create sample log file for testing
        createSampleLogFile("application.log");

        System.out.println("🔍 Log File Analyzer\n");

        // Analyze the log file
        LogAnalyzer analyzer = new LogAnalyzer();
        analyzer.analyzeLogFile("application.log");

        // Generate report
        analyzer.generateReport();

        // Save report to file
        analyzer.saveReportToFile("analysis_report.txt");
    }

    /**
     * Create a sample log file for testing
     */
    private static void createSampleLogFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("[2025-01-09 10:15:23] INFO: Application started successfully");
            writer.println("[2025-01-09 10:15:24] INFO: Database connection established");
            writer.println("[2025-01-09 10:16:01] ERROR: NullPointerException in UserService.getUser()");
            writer.println("[2025-01-09 10:16:45] WARN: Slow query detected: 2.5s");
            writer.println("[2025-01-09 10:17:12] ERROR: Connection timeout to external API");
            writer.println("[2025-01-09 10:18:33] INFO: User login successful: user123");
            writer.println("[2025-01-09 10:19:01] ERROR: NullPointerException in OrderService.processOrder()");
            writer.println("[2025-01-09 10:20:15] ERROR: Connection timeout to payment gateway");
            writer.println("[2025-01-09 10:21:40] FATAL: OutOfMemoryError: Java heap space");
            writer.println("[2025-01-09 10:22:05] ERROR: NullPointerException in ProductService.getDetails()");
            writer.println("[2025-01-09 10:23:11] WARN: Cache miss rate: 45%");
            writer.println("[2025-01-09 10:24:30] INFO: Batch job completed: 1500 records processed");
            writer.println("[2025-01-09 10:25:15] ERROR: SQLException: Duplicate entry for key 'PRIMARY'");
            writer.println("[2025-01-09 10:26:02] ERROR: Connection refused to database server");
            writer.println("[2025-01-09 10:27:33] INFO: Application shutdown initiated");

            System.out.println("✓ Created sample log file: " + filename + "\n");
        } catch (IOException e) {
            System.err.println("Error creating sample log file: " + e.getMessage());
        }
    }
}