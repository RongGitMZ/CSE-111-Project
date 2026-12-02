import java.sql.*;
import java.util.Scanner;

public class CostlyCoApp {
    private final Connection connection;
    private final Scanner input = new Scanner(System.in);

    public CostlyCoApp(String database) throws Exception {
        Class.forName("org.sqlite.JDBC");
        connection = DriverManager.getConnection("jdbc:sqlite:" + database);
        connection.setAutoCommit(false);
        connection.createStatement().execute("PRAGMA foreign_keys = ON");
    }

    public void run() {
        while (true) {
            printMenu();
            String choice = input.nextLine().trim();
            if (choice.equalsIgnoreCase("0") || choice.equalsIgnoreCase("q")) {
                return;
            }

            try {
                int statement = Integer.parseInt(choice);
                if (statement < 1 || statement > 32) {
                    System.out.println("Please enter a number from 1 to 32.");
                    continue;
                }
                executeStatement(statement);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a menu number.");
            } catch (SQLException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    System.out.println("Could not roll back transaction: " + rollbackError.getMessage());
                }
                System.out.println("Database error: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== CostlyCo Warehouse Management =====");
        System.out.println("1-12  Data changes");
        System.out.println("13-22 Intermediate reports");
        System.out.println("23-32 Complex reports");
        System.out.println("Enter 1-32 to run a statement, or 0 to exit.");
        System.out.print("Selection: ");
    }

    private void executeStatement(int statement) throws Exception {
        System.out.println("\n--- Statement " + statement + " ---");
        switch (statement) {
            case 1: addMembership(); break;
            case 2: addWarehouse(); break;
            case 3: addProduct(); break;
            case 4: addSupplier(); break;
            case 5: connectProductSupplier(); break;
            case 6: addWarehouseInventory(); break;
            case 7: updateProductPrice(); break;
            case 8: restockInventory(); break;
            case 9: updateCustomerMembership(); break;
            case 10: updateOrderStatus(); break;
            case 11: deleteInventory(); break;
            case 12: deleteProductSupplier(); break;
            case 13: showCustomerMemberships(); break;
            case 14: showCustomerSales(); break;
            case 15: showWarehouseSales(); break;
            case 16: showWarehouseInventory(); break;
            case 17: showProductSuppliers(); break;
            case 18: showInventoryPerProduct(); break;
            case 19: showCustomerSpending(); break;
            case 20: showWarehouseRevenue(); break;
            case 21: showProductsWithMultipleSuppliers(); break;
            case 22: showProductsWithoutSales(); break;
            case 23: showProductInventorySummary(); break;
            case 24: showCustomersWithoutOrders(); break;
            case 25: showExpensiveSuppliedProducts(); break;
            case 26: showProductsByPrice(); break;
            case 27: compareProductPricesToAverage(); break;
            case 28: rankProductCategories(); break;
            case 29: showSharedWarehouseProducts(); break;
            case 30: showContactDirectory(); break;
            case 31: showLowStockProducts(); break;
            case 32: verifySalesTotals(); break;
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private String readText(String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }

    private void executeUpdate(String sql, Object... parameters) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            int count = statement.executeUpdate();
            connection.commit();
            System.out.println(count + " row(s) changed.");
        }
    }

    private void executeQuery(String sql, Object... parameters) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }
            try (ResultSet result = statement.executeQuery()) {
                printResultSet(result);
            }
        }
    }

    private void printResultSet(ResultSet result) throws SQLException {
        ResultSetMetaData metadata = result.getMetaData();
        int columns = metadata.getColumnCount();
        String[] headings = new String[columns];
        int[] widths = new int[columns];

        for (int i = 1; i <= columns; i++) {
            headings[i - 1] = metadata.getColumnLabel(i);
            widths[i - 1] = Math.max(headings[i - 1].length(), 12);
            System.out.printf("%-" + widths[i - 1] + "s", headings[i - 1]);
            if (i < columns) System.out.print(" | ");
        }
        System.out.println();
        for (int width : widths) {
            for (int i = 0; i < width; i++) System.out.print("-");
        }
        System.out.println();

        boolean hasRows = false;
        while (result.next()) {
            hasRows = true;
            for (int i = 1; i <= columns; i++) {
                String value = result.getString(i);
                if (value == null) value = "";
                String trimmed = value.length() > widths[i - 1]
                        ? value.substring(0, widths[i - 1])
                        : value;
                System.out.printf("%-" + widths[i - 1] + "s", trimmed);
                if (i < columns) System.out.print(" | ");
            }
            System.out.println();
        }
        if (!hasRows) System.out.println("(No rows)");
    }

    private void addMembership() throws SQLException {
        executeUpdate(
            "INSERT INTO membership (m_membershipkey, m_name, m_annualfee, m_description) VALUES (?, ?, ?, ?)",
            readInt("Membership ID: "), readText("Membership name: "),
            readDouble("Annual fee: "), readText("Description: "));
    }

    private void addWarehouse() throws SQLException {
        executeUpdate(
            "INSERT INTO warehouse (w_warehousekey, w_address, w_comment) VALUES (?, ?, ?)",
            readInt("Warehouse ID: "), readText("Address: "), readText("Comment: "));
    }

    private void addProduct() throws SQLException {
        executeUpdate(
            "INSERT INTO product (p_partkey, p_name, p_mfgr, p_brand, p_type, p_retailprice, p_comment) VALUES (?, ?, ?, ?, ?, ?, ?)",
            readInt("Product ID: "), readText("Name: "), readText("Manufacturer: "),
            readText("Brand: "), readText("Type: "), readDouble("Retail price: "),
            readText("Comment: "));
    }

    private void addSupplier() throws SQLException {
        executeUpdate("");
    }

    private void connectProductSupplier() throws SQLException {
        executeUpdate("");
    }

    private void addWarehouseInventory() throws SQLException {
        executeUpdate("");
    }

    private void updateProductPrice() throws SQLException {
        executeUpdate("");
    }

    private void restockInventory() throws SQLException {
        executeUpdate("");
    }

    private void updateCustomerMembership() throws SQLException {
        executeUpdate("");
    }

    private void updateOrderStatus() throws SQLException {
        executeUpdate("");
    }

    private void deleteInventory() throws SQLException {
        executeUpdate("");
    }

    private void deleteProductSupplier() throws SQLException {
        executeUpdate("");
    }

    private void showCustomerMemberships() throws SQLException {
        executeQuery("SELECT c.c_name, m.m_name FROM customer c JOIN membership m ON c.c_membershipkey = m.m_membershipkey");
    }
    private void showCustomerSales() throws SQLException {
        executeQuery("SELECT s.s_orderkey, c.c_name, s.s_totalprice FROM sales s JOIN customer c ON s.s_custkey = c.c_custkey");
    }
    private void showWarehouseSales() throws SQLException {
        executeQuery("SELECT s.s_orderkey, w.w_address FROM sales s JOIN warehouse w ON s.s_warehousekey = w.w_warehousekey");
    }
    private void showWarehouseInventory() throws SQLException {
        executeQuery("SELECT p.p_name, ps.st_quantity, w.w_address FROM productstock ps JOIN product p ON ps.st_prodkey = p.p_partkey JOIN warehouse w ON ps.st_warehousekey = w.w_warehousekey");
    }
    private void showProductSuppliers() throws SQLException {
        executeQuery("SELECT p.p_name, s.s_name FROM productsupply ps JOIN product p ON ps.ps_prodkey = p.p_partkey JOIN supplier s ON ps.ps_suppkey = s.s_suppkey");
    }
    private void showInventoryPerProduct() throws SQLException {
        executeQuery("");
    }
    private void showCustomerSpending() throws SQLException {
        executeQuery("");
    }
    private void showWarehouseRevenue() throws SQLException {
        executeQuery("");
    }
    private void showProductsWithMultipleSuppliers() throws SQLException {
        executeQuery("");
    }
    private void showProductsWithoutSales() throws SQLException {
        executeQuery("");
    }
    private void showProductInventorySummary() throws SQLException {
        executeQuery("");
    }
    private void showCustomersWithoutOrders() throws SQLException {
        executeQuery("");
    }
    private void showExpensiveSuppliedProducts() throws SQLException {
        executeQuery("");
    }
    private void showProductsByPrice() throws SQLException {
        executeQuery("");
    }
    private void compareProductPricesToAverage() throws SQLException {
        executeQuery("");
    }
    private void rankProductCategories() throws SQLException {
        executeQuery("");
    }
    private void showSharedWarehouseProducts() throws SQLException {
        executeQuery("");
    }
    private void showContactDirectory() throws SQLException {
        executeQuery("");
    }
    private void showLowStockProducts() throws SQLException {
        executeQuery("");
        }
    private void verifySalesTotals() throws SQLException {
        executeQuery("");
    }

    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            System.out.println("Could not close the database: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        String database = args.length > 0
            ? args[0]
            : "Checkpoint2-dbase.sqlite3";

        try {
            CostlyCoApp app = new CostlyCoApp(database);
            app.run();
            app.close();
        } catch (Exception e) {
            System.out.println("Could not open database: " + e.getMessage());
        }
    }
}
