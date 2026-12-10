package yieldgrid.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import yieldgrid.model.Order;
import yieldgrid.model.OrderItem;
import yieldgrid.model.User;

/**
 * java.io Demonstration & Utility:
 * Exports user and order datasets to CSV using staged, buffered UTF-8 writes,
 * and reads file records using BufferedReader and FileReader.
 */
public class DataExporter {

    private DataExporter() {
    }

    /**
     * Escapes CSV fields to prevent delimiter corruption and spreadsheet formula injection.
     */
    public static String escapeCsvField(String input) {
        if (input == null) {
            return "";
        }
        String field = input;
        if (!field.isEmpty()) {
            char first = field.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r') {
                field = "'" + field;
            }
        }
        field = field.replace("\r\n", " ").replace("\r", " ").replace("\n", " ");
        return field.replace("\"", "\"\"");
    }

    /**
     * Exports user accounts to a CSV file.
     */
    public static File exportUsersToCSV(List<User> users, File targetFile) throws IOException {
        if (targetFile == null) {
            targetFile = new File("yieldgrid_users_export.csv");
        }
        writeCsv(targetFile, writer -> {
            writer.println("User ID,Full Name,Username,Role,Account Status,Contact Information");
            if (users != null) {
                for (User u : users) {
                    if (u != null) {
                        writer.printf("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                                u.getUserId(),
                                escapeCsvField(u.getName()),
                                escapeCsvField(u.getUsername()),
                                escapeCsvField(u.getRole() != null ? u.getRole() : ""),
                                u.isActive() ? "ACTIVE" : "INACTIVE",
                                escapeCsvField(u.getContactInfo() != null ? u.getContactInfo() : ""));
                    }
                }
            }
        });
        return targetFile;
    }

    /**
     * Exports orders and item summaries to a CSV file.
     */
    public static File exportOrdersToCSV(List<Order> orders, File targetFile) throws IOException {
        if (targetFile == null) {
            targetFile = new File("yieldgrid_orders_export.csv");
        }
        writeCsv(targetFile, writer -> {
            writer.println("Order ID,Customer ID,Customer Name,Farmer ID,Farmer Name,Order Date,Total Amount (INR),Status,Items Summary");
            if (orders != null) {
                for (Order o : orders) {
                    if (o != null) {
                        StringBuilder items = new StringBuilder();
                        if (o.getItems() != null) {
                            for (OrderItem item : o.getItems()) {
                                if (item != null) {
                                    if (items.length() > 0) items.append("; ");
                                    items.append(item.getCropName()).append(" x").append(item.getQuantity());
                                }
                            }
                        }
                        writer.printf(Locale.ROOT, "%d,%d,\"%s\",%d,\"%s\",\"%s\",%.2f,\"%s\",\"%s\"%n",
                                o.getOrderId(),
                                o.getCustomerId(),
                                escapeCsvField(o.getCustomerName()),
                                o.getFarmerId(),
                                escapeCsvField(o.getFarmerName()),
                                o.getOrderDate() != null ? o.getOrderDate().toString() : "N/A",
                                o.getTotalAmount(),
                                o.getStatus() != null ? o.getStatus().name() : "UNKNOWN",
                                escapeCsvField(items.toString()));
                    }
                }
            }
        });
        return targetFile;
    }

    /**
     * Reads a CSV file using BufferedReader and counts the total lines.
     */
    public static int countCsvLines(File csvFile) throws IOException {
        if (csvFile == null || !csvFile.exists()) {
            return 0;
        }
        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(csvFile, StandardCharsets.UTF_8))) {
            while (reader.readLine() != null) {
                count++;
            }
        }
        return count;
    }

    private static void writeCsv(File targetFile, Consumer<PrintWriter> writeRows) throws IOException {
        Path target = targetFile.toPath().toAbsolutePath();
        Path directory = target.getParent();
        if (directory == null) {
            throw new IOException("CSV destination must name a file: " + targetFile);
        }
        Files.createDirectories(directory);
        Path staged = Files.createTempFile(directory, ".yieldgrid-csv-", ".tmp");
        try {
            try (BufferedWriter output = Files.newBufferedWriter(staged, StandardCharsets.UTF_8)) {
                // Flush and check the formatter; the underlying writer owns the close.
                PrintWriter writer = new PrintWriter(output);
                writeRows.accept(writer);
                if (writer.checkError()) {
                    throw new IOException("Could not write CSV: " + targetFile);
                }
            }
            try {
                Files.move(staged, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException | FileAlreadyExistsException unavailable) {
                // Some filesystems cannot atomically replace an existing file.
                Files.move(staged, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException | Error failure) {
            try {
                Files.deleteIfExists(staged);
            } catch (IOException cleanup) {
                failure.addSuppressed(cleanup);
            }
            throw failure;
        }
    }
}
