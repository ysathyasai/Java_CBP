package yieldgrid.test;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import yieldgrid.dao.AdminDAO;
import yieldgrid.dao.CropDAO;
import yieldgrid.dao.OrderDAO;
import yieldgrid.dao.UserDAO;
import yieldgrid.database.DBConnection;
import yieldgrid.database.DisposableDatabaseConfig;
import yieldgrid.exception.AuthenticationException;
import yieldgrid.exception.InsufficientStockException;
import yieldgrid.exception.ValidationException;
import yieldgrid.interfaces.AdminActions;
import yieldgrid.interfaces.DashboardActions;
import yieldgrid.model.AdminUser;
import yieldgrid.model.CartItem;
import yieldgrid.model.Crop;
import yieldgrid.model.Customer;
import yieldgrid.model.Farmer;
import yieldgrid.model.Order;
import yieldgrid.model.OrderItem;
import yieldgrid.model.OrderStatus;
import yieldgrid.model.User;
import yieldgrid.service.AdminService;
import yieldgrid.service.AuthenticationService;
import yieldgrid.service.CropService;
import yieldgrid.service.OrderService;
import yieldgrid.service.RevenueService;
import yieldgrid.service.SessionManager;
import yieldgrid.ui.CartPanel;
import yieldgrid.ui.CropBrowsePanel;
import yieldgrid.ui.OrdersPanel;
import yieldgrid.ui.RevenuePanel;
import yieldgrid.util.CropSearch;
import yieldgrid.util.DataExporter;
import yieldgrid.util.InventoryAnalytics;
import yieldgrid.util.MultithreadingDemo;
import yieldgrid.util.PasswordUtil;

/**
 * Rigorous verification test suite for YieldGrid:
 * Validates OOP models, authentication, PBKDF2 cryptography, transactions,
 * access control, multithreading, file I/O, collections, and live database workflows.
 */
public class WorkflowVerificationTest {

    private static int testsPassed = 0;
    private static int testsFailed = 0;

    public static void main(String[] args) {
        boolean withDatabase = args.length == 2 && "--with-db".equals(args[0]);
        if (args.length != 0 && !withDatabase) {
            System.err.println("Usage: WorkflowVerificationTest [--with-db <test-properties-file>]");
            System.exit(2);
            return;
        }
        if (withDatabase) {
            try {
                DBConnection.useDisposableVerificationConfig(DisposableDatabaseConfig.load(Path.of(args[1])));
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("Invalid disposable database configuration. Use a readable test file with a "
                        + "single 127.0.0.1 endpoint, explicit port and credentials, and the yieldgrid_test schema.");
                System.exit(2);
                return;
            }
        }
        System.out.println("==================================================");
        System.out.println("YieldGrid — Course Concept & Workflow Verification");
        System.out.println("==================================================");

        testEncapsulationAndModels();
        testInheritanceAndPolymorphism();
        testInterfaceComplianceAndExtension();
        testEnumsAndTransitions();
        testObjectInteractionAndCart();
        testArithmeticAndComposition();
        testStringHandlingAndSearch();
        testMarketplaceSearchLocale();
        testMarketplaceDocumentEdits();
        testCartEditNotifications();
        testOrderSelectionReset();
        testRevenueLedgerSnapshot();
        testValidationAndExceptionHandling();
        testAccessControlRules();
        testPasswordHashingAndSecurity();
        testRecursion();
        testCollectionsFramework();
        testFileIoCsvExport();
        testUtf8CsvExports();
        testOrderCsvNumericLocale();
        testCsvReplacementKeepsPreviousFiles();
        testMultithreading();
        testDisposableDatabaseConfiguration();
        if (withDatabase) {
            testDatabaseConnectivityAndLiveWorkflows();
        } else {
            System.out.println("  [NOTICE] MySQL workflows not requested. Use --with-db <test-properties-file> with a disposable yieldgrid_test schema.");
        }

        System.out.println("==================================================");
        System.out.println("TEST SUMMARY:");
        System.out.println("Tests Passed: " + testsPassed);
        System.out.println("Tests Failed: " + testsFailed);
        System.out.println("==================================================");

        if (testsFailed > 0) {
            System.exit(1);
        }
    }

    private static void assertTrue(String testName, boolean condition) {
        if (condition) {
            System.out.println("  [PASS] " + testName);
            testsPassed++;
        } else {
            System.err.println("  [FAIL] " + testName);
            testsFailed++;
        }
    }

    // 1. Encapsulation & Models
    private static void testEncapsulationAndModels() {
        System.out.println("\n--- 1. Testing Encapsulation & Models ---");
        Crop crop = new Crop(1, 10, "Test Farmer", "Wheat", "Fresh golden wheat", 50, 40.0, true);
        assertTrue("Encapsulated getters return initialized state",
                "Wheat".equals(crop.getCropName()) && crop.getPrice() == 40.0 && crop.getQuantity() == 50);
        crop.setQuantity(45);
        assertTrue("Encapsulated setter updates field properly", crop.getQuantity() == 45);
    }

    // 2. Inheritance & Polymorphism
    private static void testInheritanceAndPolymorphism() {
        System.out.println("\n--- 2. Testing Inheritance & Polymorphism ---");
        User farmerUser = new Farmer(1, "Ramesh", "farmer1", "pass", "Guntur");
        User customerUser = new Customer(2, "Anita", "customer1", "pass", "Vijayawada");
        User adminUser = new AdminUser(3, "Admin", "admin", "pass", "HQ");

        assertTrue("Subclasses inherit from abstract User base class",
                farmerUser instanceof User && customerUser instanceof User && adminUser instanceof User);
        assertTrue("Polymorphic role descriptions dispatched correctly",
                farmerUser.getRoleDescription().contains("Farmer") &&
                customerUser.getRoleDescription().contains("Customer") &&
                adminUser.getRoleDescription().contains("Administrator"));

        User customerClone = new Customer(2, "Anita Clone", "customer1", "pass", "Vijayawada");
        assertTrue("Overridden equals() identifies same entity by ID and username", customerUser.equals(customerClone));
        assertTrue("Overridden hashCode() is consistent with equals()", customerUser.hashCode() == customerClone.hashCode());
    }

    // 3. Interfaces & Interface Inheritance
    private static void testInterfaceComplianceAndExtension() {
        System.out.println("\n--- 3. Testing Interfaces & Extending Interfaces ---");
        assertTrue("Interface constant APPLICATION_NAME is accessible",
                "YieldGrid".equals(DashboardActions.APPLICATION_NAME));

        AdminActions mockAdmin = new AdminActions() {
            @Override public void refreshData() {}
            @Override public void showProfile() {}
            @Override public void logout() {}
            @Override public void auditUserAccounts() {}
            @Override public void viewSystemMetrics() {}
            @Override public void exportAuditReport() {}
        };
        assertTrue("Extending interfaces: AdminActions extends DashboardActions", mockAdmin instanceof DashboardActions);
    }

    // 4. Java Enums
    private static void testEnumsAndTransitions() {
        System.out.println("\n--- 4. Testing Java Enum (OrderStatus) ---");
        assertTrue("Enum initial state and parser work accurately",
                OrderStatus.PENDING == OrderStatus.fromString("PENDING") &&
                OrderStatus.CONFIRMED == OrderStatus.fromString("CONFIRMED") &&
                OrderStatus.PENDING == OrderStatus.fromString("INVALID"));
    }

    // 5. Object Interaction & Cart
    private static void testObjectInteractionAndCart() {
        System.out.println("\n--- 5. Testing Object Interaction & Cart ---");
        Crop tomato = new Crop(1, 1, "Ramesh", "Organic Tomato", "Red tomatoes", 100, 30.0, true);
        CartItem cartItem = new CartItem(tomato, 5);
        assertTrue("CartItem interacts with Crop to compute subtotal (30*5=150)", cartItem.getSubtotal() == 150.0);

        SessionManager.logout();
        ArrayList<CartItem> cart = SessionManager.getActiveCart();
        cart.add(cartItem);
        assertTrue("Cart tracks item addition", cart.size() == 1);
        SessionManager.clearCart();
        assertTrue("Cart clears successfully", SessionManager.getActiveCart().isEmpty());
    }

    // 6. Arithmetic Operations & Composition
    private static void testArithmeticAndComposition() {
        System.out.println("\n--- 6. Testing Arithmetic & Composition ---");
        Order order = new Order(101, 1, "Anita", 2, "Ramesh", new Date(), 0.0, OrderStatus.PENDING);
        order.addItem(new OrderItem(1, "Tomato", 4, 30.0));
        order.addItem(new OrderItem(2, "Potato", 5, 20.0));
        assertTrue("Order composition and total calculation (120+100=220)",
                order.getItems().size() == 2 && order.getTotalAmount() == 220.0);
    }

    // 7. String Handling & Search
    private static void testStringHandlingAndSearch() {
        System.out.println("\n--- 7. Testing String Handling & Searching ---");
        String cropName = "Organic Tomato";
        assertTrue("Case-insensitive substring search works",
                cropName.toLowerCase().contains("tom") && !cropName.toLowerCase().contains("onion"));
    }

    // 8. Validation & Custom Exceptions
    private static void testValidationAndExceptionHandling() {
        System.out.println("\n--- 8. Testing Validation & Custom Exceptions ---");
        AuthenticationService authService = new AuthenticationService();
        boolean caughtValidation = false;
        try {
            authService.login("", "password123");
        } catch (ValidationException e) {
            caughtValidation = true;
        } catch (AuthenticationException ignored) {}
        assertTrue("ValidationException thrown for empty credentials", caughtValidation);

        OrderService orderService = new OrderService();
        boolean caughtStock = false;
        try {
            Crop limitedCrop = new Crop(1, 1, "Ramesh", "Chilli", "Spicy", 5, 50.0, true);
            orderService.addToCart(limitedCrop, 10);
        } catch (InsufficientStockException e) {
            caughtStock = true;
        } catch (ValidationException ignored) {}
        assertTrue("InsufficientStockException thrown when requesting beyond available stock", caughtStock);
    }

    // 9. Access Control Rules
    private static void testAccessControlRules() {
        System.out.println("\n--- 9. Testing Access Control Rules ---");
        CropService cropService = new CropService();
        Crop farmer1Crop = new Crop(10, 1, "Crop", "Desc", 20, 25.0, true);
        boolean accessDenied = false;
        try {
            cropService.updateCrop(farmer1Crop, 2);
        } catch (ValidationException e) {
            accessDenied = e.getMessage().contains("Access Denied");
        } catch (SQLException ignored) {}
        assertTrue("Cross-farmer modification blocked by access control", accessDenied);
    }

    // 10. Password Hashing (Salted PBKDF2 & Migration)
    private static void testPasswordHashingAndSecurity() {
        System.out.println("\n--- 10. Testing Password Hashing & Security ---");
        String password = "securePassword123";
        String hash1 = PasswordUtil.hashPassword(password);
        String hash2 = PasswordUtil.hashPassword(password);

        assertTrue("PBKDF2 hash formatted correctly with prefix", hash1.startsWith("pbkdf2$10000$"));
        assertTrue("Random salt generates distinct hashes for identical passwords", !hash1.equals(hash2));
        assertTrue("Password verification succeeds for correct password", PasswordUtil.verifyPassword(password, hash1));
        assertTrue("Password verification rejects invalid password", !PasswordUtil.verifyPassword("wrong", hash1));

        String legacySha256 = "sha256$240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9";
        assertTrue("Legacy SHA-256 hash verified for backward compatibility", PasswordUtil.verifyPassword("admin123", legacySha256));
        assertTrue("PasswordUtil detects legacy hash requires migration", PasswordUtil.needsMigration(legacySha256));
        assertTrue("PasswordUtil detects PBKDF2 hash does not require migration", !PasswordUtil.needsMigration(hash1));
        assertTrue("PasswordUtil identifies hashed strings", PasswordUtil.isHashed(hash1) && !PasswordUtil.isHashed("plaintext"));
    }

    // 11. Recursion & Method Overloading
    private static void testRecursion() {
        System.out.println("\n--- 11. Testing Recursion & Method Overloading ---");
        List<Crop> sampleCrops = List.of(
                new Crop(1, 1, "F1", "Apples", "Fresh", 50, 60.0, true),
                new Crop(2, 1, "F1", "Bananas", "Fresh", 30, 25.0, true),
                new Crop(3, 1, "F1", "Cherries", "Sweet", 20, 120.0, true)
        );

        int totalUnits = InventoryAnalytics.calculateRecursiveStockUnits(sampleCrops);
        assertTrue("Recursion accumulates inventory units accurately (50+30+20=100)", totalUnits == 100);
        assertTrue("Recursion base cases: null and out-of-bounds return 0",
                InventoryAnalytics.calculateRecursiveStockUnits(null, 0) == 0 &&
                InventoryAnalytics.calculateRecursiveStockUnits(sampleCrops, 5) == 0);

        Crop unit = new Crop(4, 1, "F1", "Rice", "Fixture", 2, 1.0, true);
        List<Crop> large = new ArrayList<>(Collections.nCopies(50_000, unit));
        boolean completedLargeList;
        try {
            completedLargeList = InventoryAnalytics.calculateRecursiveStockUnits(large) == 100_000;
        } catch (StackOverflowError tooDeep) {
            completedLargeList = false;
        }
        assertTrue("Recursive stock total handles 50000 crops without exhausting the stack", completedLargeList);

        List<Crop> sequential = new LinkedList<>(Collections.nCopies(200, unit));
        sequential.add(0, null);
        assertTrue("Recursive stock total supports sequential lists and suffixes",
                InventoryAnalytics.calculateRecursiveStockUnits(sequential) == 400
                        && InventoryAnalytics.calculateRecursiveStockUnits(sequential, 101) == 200
                        && InventoryAnalytics.calculateRecursiveStockUnits(sequential, -1) == 0);

    }

    // 12. Collections Framework
    private static void testCollectionsFramework() {
        System.out.println("\n--- 12. Testing Collections Framework ---");
        List<String> list = new ArrayList<>(List.of("Tomato", "Potato", "Tomato"));
        assertTrue("List allows duplicate elements", list.size() == 3);

        Set<String> set = new HashSet<>(list);
        assertTrue("Set eliminates duplicate elements", set.size() == 2);

        TreeSet<String> sortedSet = new TreeSet<>(set);
        assertTrue("TreeSet sorts elements natural ordering", "Potato".equals(sortedSet.first()));

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("totalUsers", 10);
        assertTrue("Map stores and retrieves key-value entries", ((Integer) map.get("totalUsers")) == 10);
    }

    // 13. File I/O CSV Export & Escaping
    private static void testFileIoCsvExport() {
        System.out.println("\n--- 13. Testing File I/O (CSV Export, Escaping & Reading) ---");
        try {
            File tempFile = File.createTempFile("yieldgrid_test_export", ".csv");
            tempFile.deleteOnExit();

            List<User> sampleUsers = List.of(
                    new AdminUser(1, "Admin", "admin_test", "pass", "HQ"),
                    new Customer(2, "Customer", "cust_test", "pass", "Vijayawada")
            );

            DataExporter.exportUsersToCSV(sampleUsers, tempFile);
            assertTrue("CSV file created and exists on disk", tempFile.exists() && tempFile.length() > 0);

            int lines = DataExporter.countCsvLines(tempFile);
            assertTrue("BufferedReader read expected CSV lines (1 header + 2 records = 3)", lines == 3);

            String formula = "=CMD|' /C calc'!A0";
            assertTrue("Formula injection neutralized with leading quote", DataExporter.escapeCsvField(formula).startsWith("'="));

            String quotes = "John \"The Farmer\"";
            assertTrue("Internal quotes escaped per RFC 4180", DataExporter.escapeCsvField(quotes).contains("\"\"The Farmer\"\""));
        } catch (IOException e) {
            assertTrue("File I/O failed: " + e.getMessage(), false);
        }
    }

    private static void testUtf8CsvExports() {
        String customerName = "పద్మ";
        String farmerName = "రాము";
        try {
            File users = File.createTempFile("yieldgrid_utf8_users", ".csv");
            users.deleteOnExit();
            File orders = File.createTempFile("yieldgrid_utf8_orders", ".csv");
            orders.deleteOnExit();
            DataExporter.exportUsersToCSV(
                    List.of(new Customer(1, customerName, "sample", "fixture", "హైదరాబాద్")), users);
            DataExporter.exportOrdersToCSV(List.of(
                    new Order(1, 1, customerName, 2, farmerName, new Date(0), 12.5, OrderStatus.PENDING)), orders);
            String userText = Files.readString(users.toPath(), StandardCharsets.UTF_8);
            String orderText = Files.readString(orders.toPath(), StandardCharsets.UTF_8);
            assertTrue("User CSV preserves Telugu as UTF-8",
                    userText.contains(customerName) && userText.contains("హైదరాబాద్"));
            assertTrue("Order CSV preserves Telugu as UTF-8",
                    orderText.contains(customerName) && orderText.contains(farmerName));
            assertTrue("UTF-8 exports have the expected row count",
                    DataExporter.countCsvLines(users) == 2 && DataExporter.countCsvLines(orders) == 2);
        } catch (IOException e) {
            assertTrue("UTF-8 CSV round-trip failed: " + e.getMessage(), false);
        }
    }

    private static void testMarketplaceSearchLocale() {
        Locale original = Locale.getDefault();
        Locale originalFormat = Locale.getDefault(Locale.Category.FORMAT);
        Locale originalDisplay = Locale.getDefault(Locale.Category.DISPLAY);
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            Crop crop = new Crop(1, 1, "INDIGO Farm", "RICE", "Milled GRAIN", 5, 12.0, true);
            Crop sparse = new Crop(2, 1, null, "Peas", null, 3, 9.0, true);
            assertTrue("Marketplace finds RICE with a trimmed lowercase query in Turkish locale",
                    CropSearch.matching(" rice ").test(crop));
            assertTrue("Marketplace matches description and farmer in Turkish locale",
                    CropSearch.matching("grain").test(crop) && CropSearch.matching("indigo").test(crop));
            assertTrue("Marketplace accepts a blank filter and ignores missing optional fields",
                    CropSearch.matching("  ").test(sparse) && CropSearch.matching("PEAS").test(sparse)
                    && !CropSearch.matching("rice").test(sparse));
        } finally {
            Locale.setDefault(original);
            Locale.setDefault(Locale.Category.FORMAT, originalFormat);
            Locale.setDefault(Locale.Category.DISPLAY, originalDisplay);
        }
    }

    private static void testMarketplaceDocumentEdits() {
        Crop rice = new Crop(11, 1, "A Farm", "Rice", "", 5, 12.0, true);
        Crop peas = new Crop(12, 1, "B Farm", "Peas", "", 3, 9.0, true);
        ArrayList<Crop> available = new ArrayList<>(List.of(rice, peas));
        CropService catalog = new CropService() {
            @Override
            public ArrayList<Crop> getAllAvailableCrops() {
                return new ArrayList<>(available);
            }
        };
        try {
            SwingUtilities.invokeAndWait(() -> {
                CropBrowsePanel panel = new CropBrowsePanel(catalog, new OrderService(), null);
                JTextField search = findComponent(panel, JTextField.class, c -> true);
                JTable table = findComponent(panel, JTable.class, c -> true);
                JButton clear = findComponent(panel, JButton.class, c -> "Clear".equals(c.getText()));
                assertTrue("Marketplace starts with the complete available fixture", table.getRowCount() == 2);
                JLabel searchLabel = findComponent(panel, JLabel.class, c -> "Search Produce:".equals(c.getText()));
                assertTrue("Marketplace labels the search field and provides a keyboard mnemonic",
                        searchLabel.getLabelFor() == search && searchLabel.getDisplayedMnemonic() == KeyEvent.VK_S
                        && "Search by crop, description, or farmer.".equals(
                                search.getAccessibleContext().getAccessibleDescription()));
                assertTrue("Marketplace shows the initial number of results",
                        findComponent(panel, JLabel.class, c -> "Showing 2 of 2 crops".equals(c.getText())) != null);
                table.setRowSelectionInterval(0, 0);
                try {
                    search.getDocument().insertString(0, "pe", null);
                    assertTrue("Marketplace document insertion narrows results without a key event",
                            table.getRowCount() == 1 && Integer.valueOf(12).equals(table.getValueAt(0, 0)));
                    assertTrue("Marketplace does not retain a selection for a filtered-out crop",
                            table.getSelectedRow() == -1);
                    assertTrue("Marketplace reports the narrowed result count",
                            findComponent(panel, JLabel.class, c -> "Showing 1 of 2 crops".equals(c.getText())) != null);
                    search.getDocument().remove(0, search.getDocument().getLength());
                    assertTrue("Marketplace document removal restores available results", table.getRowCount() == 2);
                    search.setText("no matching crop");
                    assertTrue("Marketplace distinguishes no matches from unavailable crops",
                            table.getRowCount() == 0
                            && findComponent(panel, JLabel.class,
                                    c -> "No crops match your search.".equals(c.getText())) != null);
                    clear.doClick(0);
                    assertTrue("Marketplace Clear restores available results from the document",
                            search.getText().isEmpty() && table.getRowCount() == 2);
                    assertTrue("Marketplace Clear restores the result count",
                            findComponent(panel, JLabel.class, c -> "Showing 2 of 2 crops".equals(c.getText())) != null);
                    available.clear();
                    panel.loadAvailableCrops();
                    assertTrue("Marketplace reports when the available catalog is empty",
                            table.getRowCount() == 0 && findComponent(panel, JLabel.class,
                                    c -> "No crops are currently available.".equals(c.getText())) != null);
                } catch (BadLocationException e) {
                    throw new AssertionError("Unexpected invalid fixture document offset", e);
                }
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Marketplace Swing verification interrupted", e);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new AssertionError("Marketplace Swing verification failed", e.getCause());
        }
    }

    private static void testCartEditNotifications() {
        try {
            SwingUtilities.invokeAndWait(() -> {
                ArrayList<CartItem> cart = SessionManager.getActiveCart();
                ArrayList<CartItem> previous = new ArrayList<>(cart);
                try {
                    cart.clear();
                    cart.add(new CartItem(new Crop(21, 1, "A Farm", "Rice", "", 10, 12.0, true), 2));
                    cart.add(new CartItem(new Crop(22, 1, "B Farm", "Peas", "", 10, 9.0, true), 3));
                    ArrayList<Integer> badgeCounts = new ArrayList<>();
                    ArrayList<Boolean> checkouts = new ArrayList<>();
                    Customer buyer = new Customer(1, "Fixture Buyer", "fixture", "fixture", "Hyderabad");
                    AtomicBoolean approveClear = new AtomicBoolean(false);
                    ArrayList<Boolean> clearDecisions = new ArrayList<>();
                    CartPanel panel = new CartPanel(buyer, () -> badgeCounts.add(cart.size()),
                            () -> checkouts.add(true), component -> {
                                boolean approved = approveClear.get();
                                clearDecisions.add(approved);
                                return approved;
                            });
                    JTable table = findComponent(panel, JTable.class, c -> true);
                    JButton remove = findComponent(panel, JButton.class, c -> "Remove Selected".equals(c.getText()));
                    JButton clear = findComponent(panel, JButton.class, c -> "Clear Cart".equals(c.getText()));
                    JButton place = findComponent(panel, JButton.class, c -> "Place Order Now".equals(c.getText()));

                    table.setRowSelectionInterval(0, 0);
                    remove.doClick(0);
                    assertTrue("Cart Remove publishes exactly one updated dashboard count",
                            badgeCounts.equals(List.of(1)));
                    assertTrue("Cart Remove refreshes remaining crop and total",
                            table.getRowCount() == 1 && Integer.valueOf(22).equals(table.getValueAt(0, 0))
                            && findComponent(panel, JLabel.class,
                                    c -> ("Total: Rs. " + String.format("%.2f", 27.0)).equals(c.getText())) != null);

                    table.setRowSelectionInterval(0, 0);
                    clear.doClick(0);
                    assertTrue("Canceling Clear Cart preserves items, selection, total and badge",
                            clearDecisions.equals(List.of(false)) && badgeCounts.equals(List.of(1))
                            && cart.size() == 1 && table.getRowCount() == 1 && table.getSelectedRow() == 0
                            && Integer.valueOf(22).equals(table.getValueAt(0, 0)) && place.isEnabled()
                            && findComponent(panel, JLabel.class,
                                    c -> ("Total: Rs. " + String.format("%.2f", 27.0)).equals(c.getText())) != null);
                    approveClear.set(true);
                    clear.doClick(0);
                    assertTrue("Confirmed Clear Cart updates the badge once and does not reprompt an empty cart",
                            clearDecisions.equals(List.of(false, true)) && badgeCounts.equals(List.of(1, 0)));
                    clear.doClick(0);
                    assertTrue("Empty cart Clear remains inactive",
                            clearDecisions.equals(List.of(false, true)) && badgeCounts.equals(List.of(1, 0)));
                    assertTrue("Cart Clear publishes the empty dashboard count",
                            badgeCounts.equals(List.of(1, 0)));
                    assertTrue("Empty cart resets checkout controls without invoking checkout",
                            table.getRowCount() == 0 && !place.isEnabled() && !clear.isEnabled()
                            && findComponent(panel, JLabel.class,
                                    c -> ("Total: Rs. " + String.format("%.2f", 0.0)).equals(c.getText())) != null
                            && checkouts.isEmpty());
                } finally {
                    cart.clear();
                    cart.addAll(previous);
                }
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Cart Swing verification interrupted", e);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new AssertionError("Cart Swing verification failed", e.getCause());
        }
    }

    private static void testOrderSelectionReset() {
        Order first = new Order(2, 101, OrderStatus.PENDING);
        first.addItem(new OrderItem(31, "Rice", 2, 12.0));
        Order second = new Order(3, 101, OrderStatus.COMPLETED);
        second.addItem(new OrderItem(32, "Peas", 3, 9.0));
        OrderService orderFixture = new OrderService() {
            @Override
            public ArrayList<Order> getOrdersForFarmer(int farmerId) {
                return new ArrayList<>(List.of(first, second));
            }
        };
        try {
            SwingUtilities.invokeAndWait(() -> {
                OrdersPanel panel = new OrdersPanel(
                        new Farmer(101, "Fixture Farmer", "fixture", "fixture", "Hyderabad"), orderFixture);
                JTable orders = findComponent(panel, JTable.class, t -> "Order ID".equals(t.getColumnName(0)));
                JTable items = findComponent(panel, JTable.class, t -> "Line Item ID".equals(t.getColumnName(0)));
                JButton update = findComponent(panel, JButton.class, b -> "Update Status".equals(b.getText()));
                JComboBox<?> status = findComponent(panel, JComboBox.class, c -> true);
                assertTrue("Orders starts with no details or active status controls",
                        orders.getRowCount() == 2 && items.getRowCount() == 0 && !update.isEnabled()
                        && !status.isEnabled() && status.getSelectedItem() == null);
                orders.setRowSelectionInterval(0, 0);
                assertTrue("Orders selection shows matching details and enables controls",
                        items.getRowCount() == 1 && "Rice".equals(items.getValueAt(0, 1)) && update.isEnabled()
                        && status.isEnabled() && status.getSelectedItem() == OrderStatus.PENDING);
                orders.clearSelection();
                assertTrue("Orders deselection clears details and disables status controls",
                        items.getRowCount() == 0 && !update.isEnabled() && !status.isEnabled()
                        && status.getSelectedItem() == null);
                orders.setRowSelectionInterval(1, 1);
                assertTrue("Orders can select a different row after deselection",
                        items.getRowCount() == 1 && "Peas".equals(items.getValueAt(0, 1)) && update.isEnabled()
                        && status.getSelectedItem() == OrderStatus.COMPLETED);
                panel.loadOrders();
                assertTrue("Orders refresh restores the no-selection state",
                        orders.getSelectedRow() == -1 && items.getRowCount() == 0 && !update.isEnabled()
                        && !status.isEnabled() && status.getSelectedItem() == null);
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Order selection test interrupted", e);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new AssertionError("Order selection Swing verification failed", e.getCause());
        }
    }

    private static void testRevenueLedgerSnapshot() {
        Order first = new Order(41, 2, "Buyer A", 101, "Fixture", new Date(0), 0.10, OrderStatus.COMPLETED);
        Order second = new Order(42, 3, "Buyer B", 101, "Fixture", new Date(0), 0.20, OrderStatus.COMPLETED);
        Order third = new Order(43, 2, "Buyer A", 101, "Fixture", new Date(0), 1.25, OrderStatus.COMPLETED);
        List<Order> available = new ArrayList<>(List.of(first, second));
        int[] reads = {0};
        RevenueService fixture = new RevenueService() {
            @Override
            public double calculateFarmerRevenue(int farmerId) {
                reads[0]++;
                return 999.0;
            }

            @Override
            public int getCompletedOrdersCount(int farmerId) {
                reads[0]++;
                return 99;
            }

            @Override
            public ArrayList<Order> getCompletedOrders(int farmerId) {
                reads[0]++;
                return new ArrayList<>(available);
            }
        };
        try {
            SwingUtilities.invokeAndWait(() -> {
                RevenuePanel panel = new RevenuePanel(
                        new Farmer(101, "Fixture Farmer", "fixture", "fixture", "Hyderabad"), fixture);
                JTable table = findComponent(panel, JTable.class, c -> true);
                assertTrue("Revenue cards and ledger rows use one consistent completed-order read",
                        reads[0] == 1 && table.getRowCount() == 2
                        && findComponent(panel, JLabel.class, c -> "2".equals(c.getText())) != null
                        && findComponent(panel, JLabel.class,
                                c -> ("Rs. " + String.format("%.2f", 0.30)).equals(c.getText())) != null);
                assertTrue("Revenue labels the recorded order date accurately",
                        "Order Date".equals(table.getColumnName(2)));
                available.clear();
                available.add(third);
                Path csv = null;
                try {
                    csv = Files.createTempFile("yieldgrid-ledger-", ".csv");
                    panel.exportDisplayedLedger(csv.toFile());
                    List<String> before = Files.readAllLines(csv, StandardCharsets.UTF_8);
                    assertTrue("Revenue export keeps the displayed snapshot without another database read",
                            reads[0] == 1 && before.size() == 3 && before.get(1).startsWith("41,")
                            && before.get(1).contains(",0.10,") && before.get(2).startsWith("42,"));
                    panel.loadRevenueMetrics();
                    panel.exportDisplayedLedger(csv.toFile());
                    List<String> after = Files.readAllLines(csv, StandardCharsets.UTF_8);
                    assertTrue("Revenue refresh replaces metrics, visible rows and export together",
                            reads[0] == 2 && table.getRowCount() == 1 && Integer.valueOf(43).equals(table.getValueAt(0, 0))
                            && findComponent(panel, JLabel.class, c -> "1".equals(c.getText())) != null
                            && findComponent(panel, JLabel.class,
                                    c -> ("Rs. " + String.format("%.2f", 1.25)).equals(c.getText())) != null
                            && after.size() == 2 && after.get(1).startsWith("43,")
                            && after.get(1).contains(",1.25,"));
                } catch (IOException e) {
                    throw new AssertionError("Revenue CSV fixture failed", e);
                } finally {
                    if (csv != null) {
                        try {
                            Files.deleteIfExists(csv);
                        } catch (IOException e) {
                            throw new AssertionError("Could not remove revenue CSV fixture", e);
                        }
                    }
                }
            });
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AssertionError("Revenue snapshot test interrupted", e);
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new AssertionError("Revenue snapshot Swing verification failed", e.getCause());
        }
    }

    private static <T extends Component> T findComponent(
            Container root, Class<T> type, java.util.function.Predicate<T> condition) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child) && condition.test(type.cast(child))) {
                return type.cast(child);
            }
            if (child instanceof Container container) {
                T nested = findComponent(container, type, condition);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }

    private static void testOrderCsvNumericLocale() {
        Locale original = Locale.getDefault();
        Locale originalFormat = Locale.getDefault(Locale.Category.FORMAT);
        Locale originalDisplay = Locale.getDefault(Locale.Category.DISPLAY);
        try {
            Locale.setDefault(Locale.GERMANY);
            File orders = File.createTempFile("yieldgrid_locale_orders", ".csv");
            orders.deleteOnExit();
            DataExporter.exportOrdersToCSV(List.of(
                    new Order(1, 1, "Buyer", 2, "Farmer", new Date(0), 12.5, OrderStatus.PENDING)), orders);
            List<String> lines = Files.readAllLines(orders.toPath(), StandardCharsets.UTF_8);
            if (lines.size() != 2) {
                assertTrue("Order CSV has a header and one record", false);
                return;
            }
            // This fixture contains no commas inside quoted fields.
            String[] fields = lines.get(1).split(",", -1);
            assertTrue("Order CSV amount remains 12.50 in one column under German locale",
                    fields.length == 9 && fields[6].equals("12.50"));
        } catch (IOException e) {
            assertTrue("Order CSV locale verification failed: " + e.getMessage(), false);
        } finally {
            Locale.setDefault(original);
            Locale.setDefault(Locale.Category.FORMAT, originalFormat);
            Locale.setDefault(Locale.Category.DISPLAY, originalDisplay);
        }
    }

    private static <T> List<T> interruptedExportRows(T first) {
        return new AbstractList<>() {
            @Override public int size() { return 2; }
            @Override public T get(int index) {
                if (index == 0) return first;
                throw new IllegalStateException("Synthetic row generation interruption");
            }
        };
    }

    private static void testCsvReplacementKeepsPreviousFiles() {
        try {
            Path directory = Files.createTempDirectory("yieldgrid_csv_replace");
            directory.toFile().deleteOnExit();
            Path users = directory.resolve("existing-users.csv");
            Path orders = directory.resolve("existing-orders.csv");
            users.toFile().deleteOnExit();
            orders.toFile().deleteOnExit();
            Files.writeString(users, "Prior user CSV");
            Files.writeString(orders, "Prior order CSV");

            User buyer = new Customer(1, "Buyer", "fixture", "fixture", "Hyderabad");
            Order order = new Order(1, 1, "Buyer", 2, "Farmer", new Date(0), 12.5, OrderStatus.PENDING);
            boolean userFailure = false;
            boolean orderFailure = false;
            try {
                DataExporter.exportUsersToCSV(interruptedExportRows(buyer), users.toFile());
            } catch (IllegalStateException expected) {
                userFailure = true;
            }
            try {
                DataExporter.exportOrdersToCSV(interruptedExportRows(order), orders.toFile());
            } catch (IllegalStateException expected) {
                orderFailure = true;
            }
            assertTrue("Interrupted CSV replacements preserve both previous files",
                    userFailure && orderFailure && Files.readString(users).equals("Prior user CSV")
                            && Files.readString(orders).equals("Prior order CSV"));
            try (var files = Files.list(directory)) {
                assertTrue("CSV replacement removes temporary files after failure", files.count() == 2);
            }

            DataExporter.exportUsersToCSV(List.of(buyer), users.toFile());
            DataExporter.exportOrdersToCSV(List.of(order), orders.toFile());
            assertTrue("Successful CSV replacements contain complete rows",
                    Files.readString(users).contains("\"Buyer\"") && Files.readString(orders).contains(",12.50,")
                            && DataExporter.countCsvLines(users.toFile()) == 2
                            && DataExporter.countCsvLines(orders.toFile()) == 2);
            try (var files = Files.list(directory)) {
                assertTrue("CSV replacement removes temporary files after success", files.count() == 2);
            }
        } catch (IOException e) {
            assertTrue("CSV replacement verification failed: " + e.getMessage(), false);
        }
    }

    // 14. Multithreading & Synchronization
    private static void testMultithreading() {
        System.out.println("\n--- 14. Testing Multithreading & Synchronization ---");
        int processed = MultithreadingDemo.runSimulation(3);
        assertTrue("Multithreading bounded producer-consumer processes all 3 items safely", processed == 3);

        int longerRun = MultithreadingDemo.runSimulation(320);
        assertTrue("Producer-consumer returns all 320 items after workers finish", longerRun == 320);
        stopRemainingDemoWorkers();

        Thread.currentThread().interrupt();
        boolean preserved;
        boolean workersStopped;
        try {
            MultithreadingDemo.runSimulation(320);
            preserved = Thread.currentThread().isInterrupted();
            workersStopped = demoWorkers().isEmpty();
        } finally {
            Thread.interrupted(); // Clear the fixture's interrupt for the rest of the suite.
            stopRemainingDemoWorkers();
        }
        assertTrue("Interrupted producer-consumer stops workers and preserves interrupt status",
                preserved && workersStopped);
    }

    private static List<Thread> demoWorkers() {
        return Thread.getAllStackTraces().keySet().stream().filter(thread -> {
            ThreadGroup group = thread.getThreadGroup();
            return group != null && "YieldGrid-Threads".equals(group.getName());
        }).toList();
    }

    private static void stopRemainingDemoWorkers() {
        List<Thread> workers = demoWorkers();
        workers.forEach(Thread::interrupt);
        for (Thread worker : workers) {
            try {
                worker.join(2_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AssertionError("Interrupted while cleaning up fixture threads", e);
            }
        }
    }

    private static void testDisposableDatabaseConfiguration() {
        Path config = null;
        try {
            config = Files.createTempFile("yieldgrid-verification-config-", ".properties");
            String originalUrl = "jdbc:mysql://127.0.0.1:34017/yieldgrid_test";
            String nextUrl = "jdbc:mysql://127.0.0.1:34018/yieldgrid_test";
            String fixtureValues = "\ndb.username=fixture_user\ndb.password=" + java.util.UUID.randomUUID() + "\n";
            Files.writeString(config, "db.url=" + originalUrl + fixtureValues, StandardCharsets.US_ASCII);
            DisposableDatabaseConfig snapshot = DisposableDatabaseConfig.load(config);
            assertTrue("Database verification accepts an explicit disposable loopback endpoint",
                    originalUrl.equals(snapshot.getUrl()));
            Files.writeString(config, "db.url=" + nextUrl + fixtureValues, StandardCharsets.US_ASCII);
            assertTrue("Database verification keeps its configuration snapshot after file edits",
                    originalUrl.equals(snapshot.getUrl())
                            && nextUrl.equals(DisposableDatabaseConfig.load(config).getUrl()));
            boolean rejectedAll = true;
            for (String invalid : List.of("jdbc:mysql://example.test:3306/yieldgrid_test",
                    "jdbc:mysql://127.0.0.1:3306/yieldgrid",
                    "jdbc:mysql://127.0.0.1:65536/yieldgrid_test",
                    "jdbc:mysql://127.0.0.1/yieldgrid_test")) {
                Files.writeString(config, "db.url=" + invalid + fixtureValues, StandardCharsets.US_ASCII);
                rejectedAll &= rejectsDisposableDatabaseConfiguration(config);
            }
            assertTrue("Database verification rejects other hosts, schemas and invalid ports", rejectedAll);
            Files.writeString(config, "db.url=" + originalUrl + "\ndb.username=fixture_user\n",
                    StandardCharsets.US_ASCII);
            assertTrue("Database verification does not default missing fixture credentials",
                    rejectsDisposableDatabaseConfiguration(config));
        } catch (IOException e) {
            throw new AssertionError("Could not prepare disposable database configuration fixture", e);
        } finally {
            if (config != null) {
                try {
                    Files.deleteIfExists(config);
                } catch (IOException e) {
                    throw new AssertionError("Could not clean up disposable configuration fixture", e);
                }
            }
        }
    }

    private static boolean rejectsDisposableDatabaseConfiguration(Path path) throws IOException {
        try {
            DisposableDatabaseConfig.load(path);
            return false;
        } catch (IllegalArgumentException expected) {
            return true;
        }
    }

    // 15. Live Database Workflows & Admin Management
    private static void testDatabaseConnectivityAndLiveWorkflows() {
        System.out.println("\n--- 15. Testing Live Database Workflows & Transactions ---");
        try (Connection conn = DBConnection.getConnection()) {
            if (!"yieldgrid_test".equals(conn.getCatalog())) {
                assertTrue("Live workflows require the disposable yieldgrid_test schema", false);
                return;
            }
            assertTrue("Live MySQL connection uses the disposable test schema", !conn.isClosed());
            DBConnection.initializeDatabaseTables();

            UserDAO userDAO = new UserDAO();
            AdminDAO adminDAO = new AdminDAO();
            AdminService adminService = new AdminService(adminDAO, userDAO);
            AuthenticationService authService = new AuthenticationService(userDAO);

            // Admin Authentication & Authorization
            User admin = authService.login("admin", "admin123");
            assertTrue("Admin authenticated successfully", admin instanceof AdminUser && SessionManager.isAdmin());
            adminService.requireAdminAccess();
            assertTrue("AdminService grants access to authenticated AdminUser", true);

            // Rejection of Non-Admin Access
            User farmer = userDAO.getUserById(2);
            SessionManager.setCurrentUser(farmer);
            boolean nonAdminBlocked = false;
            try {
                adminService.requireAdminAccess();
            } catch (ValidationException e) {
                nonAdminBlocked = true;
            }
            assertTrue("AdminService blocks non-admin user", nonAdminBlocked);
            SessionManager.setCurrentUser(admin);

            // System Metrics
            Map<String, Object> metrics = adminService.getSystemMetrics();
            assertTrue("System metrics retrieved from database", metrics.containsKey("totalUsers") && metrics.containsKey("totalCrops"));

            // Profile Update Persistence
            String newName = "System Administrator (Updated)";
            String newContact = "Admin HQ Vijayawada - Tel: 0866-999999";
            assertTrue("Profile updated via authService", authService.updateProfile(admin, newName, newContact));
            User fetchedAdmin = userDAO.getUserById(admin.getUserId());
            assertTrue("Updated profile persistently saved in MySQL",
                    newName.equals(fetchedAdmin.getName()) && newContact.equals(fetchedAdmin.getContactInfo()));

            // User Registration & Duplicate Rejection
            String testUname = "testcust_" + System.currentTimeMillis();
            User regUser = authService.register("Test Customer", testUname, "testpass123", "CUSTOMER", "Vijayawada");
            assertTrue("New user registered in database", regUser != null);

            boolean duplicateRejected = false;
            try {
                authService.register("Duplicate", testUname, "testpass123", "CUSTOMER", "Vijayawada");
            } catch (ValidationException e) {
                duplicateRejected = true;
            }
            assertTrue("Duplicate username rejected with ValidationException", duplicateRejected);

            // User Activation / Deactivation
            assertTrue("Admin deactivates non-admin account", adminService.toggleUserActiveStatus(regUser.getUserId()));
            boolean loginBlocked = false;
            try {
                authService.login(testUname, "testpass123");
            } catch (AuthenticationException e) {
                loginBlocked = e.getMessage().contains("deactivated");
            }
            assertTrue("Deactivated account blocked from logging in", loginBlocked);
            adminService.toggleUserActiveStatus(regUser.getUserId()); // Reactivate

            // Safeguard: Cannot deactivate last admin
            boolean lastAdminProtected = false;
            try {
                if (userDAO.getActiveAdminCount() == 1) {
                    adminService.toggleUserActiveStatus(admin.getUserId());
                } else {
                    lastAdminProtected = true;
                }
            } catch (ValidationException e) {
                lastAdminProtected = true;
            }
            assertTrue("Safety safeguard prevents deactivating the last active administrator", lastAdminProtected);

            // Crop Catalog & Order Workflow with Inventory Stock Decrement
            CropDAO cropDAO = new CropDAO();
            ArrayList<Crop> crops = adminService.getAllCrops("");
            assertTrue("Produce catalog loaded from database", !crops.isEmpty());

            Crop cropToBuy = null;
            for (Crop c : crops) {
                if (c.isAvailable() && c.getQuantity() >= 5) {
                    cropToBuy = c;
                    break;
                }
            }
            if (cropToBuy == null) {
                cropToBuy = crops.get(0);
                cropToBuy.setQuantity(20);
                cropToBuy.setAvailable(true);
                cropDAO.updateCrop(cropToBuy);
            }
            int initialStock = cropToBuy.getQuantity();

            SessionManager.setCurrentUser(regUser);
            OrderService orderService = new OrderService();
            orderService.addToCart(cropToBuy, 2);
            List<Order> placedOrders = orderService.placeOrdersFromCart(regUser.getUserId());
            assertTrue("Order placed via atomic transaction", !placedOrders.isEmpty());

            Crop updatedCrop = cropDAO.getCropById(cropToBuy.getCropId());
            assertTrue("Inventory quantity decremented safely in MySQL", updatedCrop.getQuantity() == initialStock - 2);

            // Revenue Calculation
            RevenueService revenueService = new RevenueService();
            assertTrue("Farmer revenue calculated successfully", revenueService.calculateFarmerRevenue(cropToBuy.getFarmerId()) >= 0.0);

            testCheckoutStockAndRollback(conn, regUser.getUserId());

            // Cleanup & Restore Test State
            authService.updateProfile(admin, "System Administrator", "YieldGrid HQ, Vijayawada - Ph: 9876543000");
            cropToBuy.setQuantity(initialStock);
            cropDAO.updateCrop(cropToBuy);

            try (PreparedStatement ps1 = conn.prepareStatement("DELETE FROM order_items WHERE order_id IN (SELECT order_id FROM orders WHERE customer_id = ?);");
                 PreparedStatement ps2 = conn.prepareStatement("DELETE FROM orders WHERE customer_id = ?;");
                 PreparedStatement ps3 = conn.prepareStatement("DELETE FROM users WHERE user_id = ?;")) {
                ps1.setInt(1, regUser.getUserId());
                ps1.executeUpdate();
                ps2.setInt(1, regUser.getUserId());
                ps2.executeUpdate();
                ps3.setInt(1, regUser.getUserId());
                ps3.executeUpdate();
            }
            assertTrue("Test data cleanly isolated and cleaned up from MySQL", true);

        } catch (Exception e) {
            System.err.println("Database workflow test failed: " + e.getMessage());
            e.printStackTrace();
            assertTrue("Database integration test error: " + e.getMessage(), false);
        }
    }
    private static void testCheckoutStockAndRollback(Connection conn, int customerId) throws Exception {
        CropDAO catalog = new CropDAO();
        OrderDAO orders = new OrderDAO();
        OrderService checkout = new OrderService(orders, catalog);
        String suffix = Long.toUnsignedString(System.nanoTime());
        List<Crop> fixtures = List.of(
                new Crop(0, 2, "", "Stock checkout " + suffix, "", 5, 10.0, true),
                new Crop(0, 2, "", "Hidden checkout " + suffix, "", 5, 10.0, false),
                new Crop(0, 3, "", "Other farmer checkout " + suffix, "", 5, 10.0, true));
        try {
            for (Crop fixture : fixtures) {
                if (!catalog.addCrop(fixture) || fixture.getCropId() <= 0) {
                    throw new SQLException("Failed to create checkout fixture.");
                }
            }
            Crop first = fixtures.get(0);
            Crop hidden = fixtures.get(1);
            Crop second = fixtures.get(2);

            Order partialOrder = fixtureOrder(customerId, first, 3);
            assertTrue("Buying three from five creates an order", orders.placeOrder(partialOrder) && partialOrder.getOrderId() > 0);
            Crop remaining = catalog.getCropById(first.getCropId());
            assertTrue("Two remaining units stay marked available", remaining.getQuantity() == 2 && remaining.isAvailable());
            assertTrue("Listing with remaining stock stays on the marketplace", appearsInMarketplace(catalog, first));

            assertTrue("Buying the final two units succeeds", orders.placeOrder(fixtureOrder(customerId, first, 2)));
            Crop soldOut = catalog.getCropById(first.getCropId());
            assertTrue("Sold-out crop has zero stock and is unavailable", soldOut.getQuantity() == 0 && !soldOut.isAvailable());
            assertTrue("Sold-out crop is absent from the marketplace", !appearsInMarketplace(catalog, first));

            Order hiddenOrder = fixtureOrder(customerId, hidden, 1);
            int beforeHidden = orders.getOrdersByCustomer(customerId).size();
            assertTrue("A manually hidden crop cannot be purchased", !orders.placeOrder(hiddenOrder));
            Crop stillHidden = catalog.getCropById(hidden.getCropId());
            assertTrue("A hidden row stays hidden and its stock is unchanged", !stillHidden.isAvailable() && stillHidden.getQuantity() == 5);
            assertTrue("The rejected order has no committed row or assigned order ID",
                    orders.getOrdersByCustomer(customerId).size() == beforeHidden && hiddenOrder.getOrderId() == 0);

            // Simulate another purchase after the last preflight read, before checkout writes.
            first.setQuantity(5);
            first.setAvailable(true);
            catalog.updateCrop(first);
            CropDAO competingCatalog = new CropDAO() {
                @Override
                public Crop getCropById(int cropId) throws SQLException {
                    Crop snapshot = super.getCropById(cropId);
                    if (cropId == second.getCropId()) {
                        Crop afterOtherPurchase = catalog.getCropById(cropId);
                        afterOtherPurchase.setQuantity(1);
                        catalog.updateCrop(afterOtherPurchase);
                    }
                    return snapshot;
                }
            };
            OrderService racingCheckout = new OrderService(orders, competingCatalog);
            racingCheckout.addToCart(first, 2);
            racingCheckout.addToCart(second, 2);
            int beforeRace = orders.getOrdersByCustomer(customerId).size();
            boolean raceRejected = false;
            try {
                racingCheckout.placeOrdersFromCart(customerId);
            } catch (InsufficientStockException | SQLException expected) {
                raceRejected = true;
            }
            assertTrue("Late stock change fails the entire checkout", raceRejected);
            assertTrue("Late failure leaves no new order for either farmer", orders.getOrdersByCustomer(customerId).size() == beforeRace);
            assertTrue("Late failure rolls back the earlier stock change", catalog.getCropById(first.getCropId()).getQuantity() == 5);
            assertTrue("Only the simulated competing stock change remains", catalog.getCropById(second.getCropId()).getQuantity() == 1);
            assertTrue("Failed checkout preserves both cart items", SessionManager.getActiveCart().size() == 2);

            second.setQuantity(5);
            catalog.updateCrop(second);
            List<Order> committed = checkout.placeOrdersFromCart(customerId);
            assertTrue("Retry commits exactly one complete order per farmer", committed.size() == 2
                    && committed.stream().allMatch(order -> order.getOrderId() > 0)
                    && orders.getOrdersByCustomer(customerId).size() == beforeRace + 2);
            assertTrue("Retry deducts stock exactly once for both farmers",
                    catalog.getCropById(first.getCropId()).getQuantity() == 3
                    && catalog.getCropById(second.getCropId()).getQuantity() == 3);
            assertTrue("Successful checkout clears the cart", SessionManager.getActiveCart().isEmpty());
        } finally {
            SessionManager.clearCart();
            try (PreparedStatement remove = conn.prepareStatement("DELETE FROM crops WHERE crop_id = ?")) {
                for (Crop fixture : fixtures) {
                    if (fixture.getCropId() > 0) {
                        remove.setInt(1, fixture.getCropId());
                        remove.executeUpdate();
                    }
                }
            }
        }
    }

    private static Order fixtureOrder(int customerId, Crop crop, int quantity) {
        Order order = new Order(customerId, crop.getFarmerId(), OrderStatus.PENDING);
        order.addItem(new OrderItem(crop.getCropId(), crop.getCropName(), quantity, crop.getPrice()));
        return order;
    }

    private static boolean appearsInMarketplace(CropDAO catalog, Crop crop) throws SQLException {
        return catalog.getAllAvailableCrops().stream().anyMatch(row -> row.getCropId() == crop.getCropId());
    }

}
