import java.sql.*;
import java.util.Scanner;

public class CostlyCoApp {
    private final Connection connection;
    private final Scanner input = new Scanner(System.in);

    // Connects the java app to the database. Enables foreign keys and 
    // Sets auto commit to false so changes can be committed or rolled back.
    public CostlyCoApp(String database) throws Exception {
        Class.forName("org.sqlite.JDBC");
        connection = DriverManager.getConnection("jdbc:sqlite:" + database);

        // Enable foreign keys before starting transactions.
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        connection.setAutoCommit(false);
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
        System.out.println("    == add ==");
        System.out.println("    1: Add membership               2: Add warehouse");
        System.out.println("    3: Add product                  4: Add supplier");
        System.out.println("    5: Connect product to supplier");
        System.out.println("    6: Add warehouse inventory");
        System.out.println("    == update ==");
        System.out.println("    7: Update product price         8: Restock inventory");
        System.out.println("    9: Update customer membership   10: Update order status");
        System.out.println("    == delete ==");
        System.out.println("    11: Delete inventory");
        System.out.println("    12: Delete product-supplier connection");
        System.out.println("13-22 Intermediate reports");
        System.out.println("    13: Show customer memberships");
        System.out.println("    14: Show customer sales");
        System.out.println("    15: Show warehouse sales");
        System.out.println("    16: Show warehouse inventory");
        System.out.println("    17: Show product suppliers");
        System.out.println("    18: Show inventory per product");
        System.out.println("    19: Show customer spending");
        System.out.println("    20: Show warehouse revenue");
        System.out.println("    21: Show products with multiple suppliers");
        System.out.println("    22: Show products without sales");
        System.out.println("23-32 Complex reports");
        System.out.println("    23: Show product inventory summary");
        System.out.println("    24: Show customers without orders");
        System.out.println("    25: Show expensive supplied products");
        System.out.println("    26: Show products by price");
        System.out.println("    27: Compare product prices to average");
        System.out.println("    28: Rank product categories");
        System.out.println("    29: Show products shared by two warehouses");
        System.out.println("    30: Show contact directory");
        System.out.println("    31: Show low stock products without sufficient backup stock");
        System.out.println("    32: Verify sales totals");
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
    // Displays query results using column widths based on their contents.
    private void printResultSet(ResultSet result) throws SQLException {
        ResultSetMetaData metadata = result.getMetaData();
        int columns = metadata.getColumnCount();
        String[] headings = new String[columns];
        int[] widths = new int[columns];
        java.util.List<String[]> rows = new java.util.ArrayList<>();

        for (int i = 1; i <= columns; i++) {
            headings[i - 1] = metadata.getColumnLabel(i);
            widths[i - 1] = Math.max(headings[i - 1].length(), 12);
        }

        while (result.next()) {
            String[] row = new String[columns];
        
            for (int i = 1; i <= columns; i++) {
                String value = result.getString(i);
                if (value == null) value = "";
            
                row[i - 1] = value;
                widths[i - 1] = Math.max(widths[i - 1], value.length());
            }
        
            rows.add(row);
        }

        for (int i = 1; i <= columns; i++) {
            System.out.printf("%-" + widths[i - 1] + "s", headings[i - 1]);
            if (i < columns) System.out.print(" | ");
        }

        System.out.println();
        for (int width : widths) {
            for (int i = 0; i < width; i++) System.out.print("-");
        }
        System.out.println();

        for (String[] row : rows) {
            for (int i = 1; i <= columns; i++) {
                System.out.printf("%-" + widths[i - 1] + "s", row[i - 1]);
                if (i < columns) System.out.print(" | ");
            }
            System.out.println();
        }
        if (rows.isEmpty()) System.out.println("(No rows)");
    }
    // Statement 1: Adds a new membership type.
    private void addMembership() throws SQLException {
        executeUpdate(
            "INSERT INTO membership (m_membershipkey, m_name, m_annualfee, m_description) VALUES (?, ?, ?, ?)",
            readInt("Membership ID: "), readText("Membership name: "),
            readDouble("Annual fee: "), readText("Description: "));
    }
    // Statement 2: Adds a new warehouse.
    private void addWarehouse() throws SQLException {
        executeUpdate(
            "INSERT INTO warehouse (w_warehousekey, w_address, w_comment) VALUES (?, ?, ?)",
            readInt("Warehouse ID: "), readText("Address: "), readText("Comment: "));
    }
    // Statement 3: Adds a new product.
    private void addProduct() throws SQLException {
        executeUpdate(
            "INSERT INTO product (p_partkey, p_name, p_mfgr, p_brand, p_type, p_retailprice, p_comment) VALUES (?, ?, ?, ?, ?, ?, ?)",
            readInt("Product ID: "), readText("Name: "), readText("Manufacturer: "),
            readText("Brand: "), readText("Type: "), readDouble("Retail price: "),
            readText("Comment: "));
    }

    // Statement 4: Adds a new supplier to the database.
    private void addSupplier() throws SQLException {
        executeUpdate("INSERT INTO supplier (s_suppkey, s_name, s_address, s_phone, s_acctbal, s_comment) VALUES (?, ?, ?, ?, ?, ?)",
        readInt("Supplier ID: "),
        readText("Supplier name: "),
        readText("Address: "),
        readText("Phone: "),
        readDouble("Account balance: "),
        readText("Comment: "));
    }

    // Statement 5: Connects an existing product to a supplier.
    private void connectProductSupplier() throws SQLException {
        executeUpdate("INSERT INTO productsupply (ps_prodkey, ps_suppkey, ps_availqty, ps_resuppcost, ps_comment) VALUES (?, ?, ?, ?, ?)",
            readInt("Product ID: "),
            readInt("Supplier ID: "),
            readInt("Available quantity: "),
            readDouble("Restocking cost: "),
            readText("Comment: "));
    }

    // Statement 6: Adds an inventory record for a product at a warehouse.
    private void addWarehouseInventory() throws SQLException {
        executeUpdate("INSERT INTO productstock (st_prodkey, st_warehousekey, st_quantity) VALUES (?, ?, ?)",
            readInt("Product ID: "),
            readInt("Warehouse ID: "),
            readInt("Quantity: "));
    }

    // Statement 7: Updates the retail price of an existing product.
    private void updateProductPrice() throws SQLException {
        executeUpdate("UPDATE product SET p_retailprice = ? WHERE p_partkey = ?",
            readDouble("New retail price: "),
            readInt("Product ID: "));
    }
    // Statement 8: Increases the quantity of a product at a warehouse.
    private void restockInventory() throws SQLException {
        int product = readInt("Product ID: ");
        int warehouse = readInt("Warehouse ID: ");
        int quantity = readInt("Quantity to add: ");

        if (quantity <= 0) {
            System.out.println("Quantity must be positive.");
            return;
        }

        executeUpdate(
            "UPDATE productstock SET st_quantity = st_quantity + ? WHERE st_prodkey = ? AND st_warehousekey = ?",
            quantity, product, warehouse);
    }
    // Statement 9: Updates a customer's membership.
    private void updateCustomerMembership() throws SQLException {
        executeUpdate(
            "UPDATE customer SET c_membershipkey = ? WHERE c_custkey = ?",
            readInt("Membership ID: "),
            readInt("Customer ID: "));
    }
    // Statement 10: Updates the status of an order.
    private void updateOrderStatus() throws SQLException {
        String status = readText("New order status (P or C): ").toUpperCase();
        if (!status.equals("P") && !status.equals("C")) {
            System.out.println("Status must be P or C.");
            return;
        }

        executeUpdate(
            "UPDATE sales SET s_orderstatus = ? WHERE s_orderkey = ?",
            status,
            readInt("Order ID: "));
    }

    // Statement 11: Removes an inventory record from a warehouse.
    private void deleteInventory() throws SQLException {
        executeUpdate(
            "DELETE FROM productstock WHERE st_prodkey = ? AND st_warehousekey = ?",
            readInt("Product ID: "),
            readInt("Warehouse ID: "));
    }
    // Statement 12: Removes a product-supplier connection.
    private void deleteProductSupplier() throws SQLException {
        executeUpdate(
            "DELETE FROM productsupply WHERE ps_prodkey = ? AND ps_suppkey = ?",
            readInt("Product ID: "),
            readInt("Supplier ID: "));
    }
    // Statement 13: Displays customer memberships.
    private void showCustomerMemberships() throws SQLException {
        executeQuery("SELECT c.c_name, m.m_name FROM customer c JOIN membership m ON c.c_membershipkey = m.m_membershipkey");
    }
    // Statement 14: Displays customer sales records.
    private void showCustomerSales() throws SQLException {
        executeQuery("SELECT s.s_orderkey, c.c_name, s.s_totalprice FROM sales s JOIN customer c ON s.s_custkey = c.c_custkey");
    }
    // Statement 15: Displays orders and their warehouses.
    private void showWarehouseSales() throws SQLException {
        executeQuery("SELECT s.s_orderkey, w.w_address FROM sales s JOIN warehouse w ON s.s_warehousekey = w.w_warehousekey");
    }
    // Statement 16: Displays warehouse inventory using a SQL view.
    private void showWarehouseInventory() throws SQLException {
        int warehouse = readInt("Warehouse ID (0 for all): ");

        executeQuery(
            "SELECT p_name, st_quantity, w_address " +
            "FROM warehouse_inventory " +
            "WHERE w_warehousekey = ? OR ? = 0",
            warehouse, warehouse);
    }

    // Statement 17: Displays products and their suppliers.
    private void showProductSuppliers() throws SQLException {
        executeQuery("SELECT p.p_name, s.s_name FROM productsupply ps JOIN product p ON ps.ps_prodkey = p.p_partkey JOIN supplier s ON ps.ps_suppkey = s.s_suppkey");
    }

    // Statement 18: Displays the total inventory of each product.
    private void showInventoryPerProduct() throws SQLException {
        executeQuery(
            "SELECT p.p_name, SUM(ps.st_quantity) AS total_stock " +
            "FROM product p " +
            "JOIN productstock ps ON p.p_partkey = ps.st_prodkey " +
            "GROUP BY p.p_partkey, p.p_name " +
            "HAVING SUM(ps.st_quantity) >= ?",
            readInt("Minimum total stock: "));
    }

    // Statement 19: Calculates the total recorded spending of each customer.
    private void showCustomerSpending() throws SQLException {
        executeQuery(
            "SELECT c.c_name, ROUND(SUM(s.s_totalprice), 2) AS amount_spent " +
            "FROM customer c " +
            "JOIN sales s ON c.c_custkey = s.s_custkey " +
            "GROUP BY c.c_custkey, c.c_name " +
            "HAVING SUM(s.s_totalprice) >= ? " +
            "ORDER BY amount_spent DESC",
            readDouble("Minimum amount spent: "));
    }

    // Statement 20: Calculates the total recorded sales at each warehouse.
    private void showWarehouseRevenue() throws SQLException {
        executeQuery(
            "SELECT w.w_address, ROUND(SUM(s.s_totalprice), 2) AS revenue " +
            "FROM warehouse w " +
            "JOIN sales s ON w.w_warehousekey = s.s_warehousekey " +
            "GROUP BY w.w_warehousekey, w.w_address " +
            "HAVING SUM(s.s_totalprice) >= ? " +
            "ORDER BY revenue DESC",
            readDouble("Minimum revenue: "));
    }

    // Statement 21: Displays products with a specified number of suppliers.
    private void showProductsWithMultipleSuppliers() throws SQLException {
        executeQuery(
            "SELECT p.p_name, COUNT(ps.ps_suppkey) AS supplier_count " +
            "FROM product p " +
            "JOIN productsupply ps ON p.p_partkey = ps.ps_prodkey " +
            "GROUP BY p.p_partkey, p.p_name " +
            "HAVING COUNT(ps.ps_suppkey) >= ? " +
            "ORDER BY supplier_count DESC, p.p_name",
            readInt("Minimum number of suppliers: "));
    }

    // Statement 22: Finds products that have not appeared in any sale.
    private void showProductsWithoutSales() throws SQLException {
         executeQuery(
        "SELECT p.p_name " +
        "FROM product p " +
        "LEFT JOIN saleitems si ON p.p_partkey = si.si_prodkey " +
        "WHERE si.si_prodkey IS NULL AND p.p_name LIKE ? " +
        "ORDER BY p.p_name",
        "%" + readText("Product name (leave blank for all): ") + "%");
    }

    // Statement 23: Summarizes the total inventory of each product.
    private void showProductInventorySummary() throws SQLException {
        executeQuery(
            "WITH inventory_summary AS ( " +
            "SELECT st_prodkey, SUM(st_quantity) AS total_stock " +
            "FROM productstock GROUP BY st_prodkey) " +
            "SELECT p.p_name, p.p_retailprice, " +
            "COALESCE(i.total_stock, 0) AS total_stock " +
            "FROM product p " +
            "LEFT JOIN inventory_summary i ON p.p_partkey = i.st_prodkey " +
            "WHERE COALESCE(i.total_stock, 0) >= ? " +
            "ORDER BY total_stock DESC, p.p_partkey",
            readInt("Minimum total stock: "));
    }

    // Statement 24: Finds customers who have not placed any orders.
    private void showCustomersWithoutOrders() throws SQLException {
        executeQuery(
            "SELECT c.c_name FROM customer c " +
            "WHERE NOT EXISTS ( " +
            "SELECT 1 FROM sales s " +
            "WHERE s.s_custkey = c.c_custkey) " +
            "AND c.c_name LIKE ?",
            "%" + readText("Customer name (leave blank for all): ") + "%");
    }

    // Statement 25: Finds products above a specified retail price.
    private void showExpensiveSuppliedProducts() throws SQLException {
        executeQuery(
            "SELECT p.p_name, p.p_retailprice FROM product p " +
            "WHERE p.p_retailprice > ? " +
            "AND EXISTS ( " +
            "SELECT 1 FROM productsupply ps " +
            "WHERE ps.ps_prodkey = p.p_partkey) " +
            "ORDER BY p.p_retailprice DESC, p.p_partkey",
            readDouble("Minimum product price: "));
    }

    // Statement 26: Ranks products from highest to lowest retail price.
    private void showProductsByPrice() throws SQLException {
        int limit = readInt("Number of products to display: ");
        
        // Rejects negative numbers
        if (limit <= 0) {
            System.out.println("Number must be positive.");
            return;
        }

        executeQuery(
            "SELECT p_name, p_retailprice, " +
            "ROW_NUMBER() OVER (ORDER BY p_retailprice DESC, p_partkey) AS price_rank " +
            "FROM product " +
            "ORDER BY price_rank LIMIT ?",
            limit);
    }

    // Statement 27: Compares product prices to the overall average price.
    private void compareProductPricesToAverage() throws SQLException {
        executeQuery(
            "WITH avg_price AS ( " +
            "SELECT AVG(p_retailprice) AS average_price FROM product) " +
            "SELECT p.p_name, p.p_retailprice, " +
            "ROUND(a.average_price, 2) AS average_price, " +
            "CASE " +
            "WHEN p.p_retailprice > a.average_price THEN 'Above average' " +
            "WHEN p.p_retailprice < a.average_price THEN 'Below average' " +
            "ELSE 'At average' END AS price_category " +
            "FROM product p CROSS JOIN avg_price a " +
            "WHERE p.p_name LIKE ? " +
            "ORDER BY p.p_retailprice DESC",
            "%" + readText("Product name (leave blank for all): ") + "%");
    }
    // Statement 28: Ranks product categories by highest price.
    private void rankProductCategories() throws SQLException {
        executeQuery(
            "WITH category_prices AS (" +
            "SELECT p_type, MAX(p_retailprice) AS highest_price " +
            "FROM product GROUP BY p_type) " +
            "SELECT p_type, highest_price, " +
            "DENSE_RANK() OVER (ORDER BY highest_price DESC) AS price_rank " +
            "FROM category_prices " +
            "ORDER BY price_rank");
    }
    // Statement 29: Finds products shared by two warehouses.
    private void showSharedWarehouseProducts() throws SQLException {
        int first = readInt("First warehouse ID: ");
        int second = readInt("Second warehouse ID: ");

        executeQuery(
            "WITH shared_products AS (" +
            "SELECT st_prodkey FROM productstock WHERE st_warehousekey = ? " +
            "INTERSECT " +
            "SELECT st_prodkey FROM productstock WHERE st_warehousekey = ?) " +
            "SELECT p.p_name " +
            "FROM shared_products sp " +
            "JOIN product p ON sp.st_prodkey = p.p_partkey " +
            "ORDER BY p.p_name",
            first, second);
    }
    // Statement 30: Combines customer and supplier names.
    private void showContactDirectory() throws SQLException {
        executeQuery(
            "SELECT c_name AS contact_name FROM customer " +
            "UNION " +
            "SELECT s_name FROM supplier " +
            "ORDER BY contact_name");
    }
    // Statement 31: Finds low stock products without sufficient backup stock.
    private void showLowStockProducts() throws SQLException {
        int warehouse = readInt("Warehouse ID: ");
        int backup = readInt("Backup warehouse ID: ");
        int minimum = readInt("Minimum stock threshold: ");

        executeQuery(
            "WITH low_stock_products AS (" +
            "SELECT st_prodkey FROM productstock " +
            "WHERE st_warehousekey = ? AND st_quantity < ? " +
            "EXCEPT " +
            "SELECT st_prodkey FROM productstock " +
            "WHERE st_warehousekey = ? AND st_quantity >= ?) " +
            "SELECT p.p_name, st.st_quantity " +
            "FROM low_stock_products l " +
            "JOIN product p ON l.st_prodkey = p.p_partkey " +
            "JOIN productstock st " +
            "ON st.st_prodkey = l.st_prodkey " +
            "AND st.st_warehousekey = ? " +
            "ORDER BY st.st_quantity", warehouse, minimum, backup, minimum, warehouse);
    }
    // Statement 32: Compares calculated and recorded sales totals.
    private void verifySalesTotals() throws SQLException {
        executeQuery(
            "WITH order_totals AS (" +
            "SELECT si_orderkey, " +
            "ROUND(SUM(si_quantity * si_unitprice), 2) AS calculated_total " +
            "FROM saleitems GROUP BY si_orderkey) " +
            "SELECT o.si_orderkey, o.calculated_total, s.s_totalprice, " +
            "CASE " +
            "WHEN ABS(o.calculated_total - s.s_totalprice) < 0.005 THEN 'Matches' " +
            "ELSE 'Mismatch' END AS total_check, " +
            "DENSE_RANK() OVER (" +
            "ORDER BY o.calculated_total DESC) AS order_rank " +
            "FROM order_totals o " +
            "JOIN sales s ON o.si_orderkey = s.s_orderkey " +
            "ORDER BY order_rank");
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
