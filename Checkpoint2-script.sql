
-- ============================================================
-- CSE 111 - Checkpoint 2
-- Warehouse Management System
-- Team Members: Juan Chavez, Marvin Zhang
-- ============================================================
-- SCHEMA MODIFICATIONS SINCE CHECKPOINT 1

-- 1. Renamed the wlocation table to warehouse and updated
--    its attributes to better match the E/R diagram.

-- 2. Fixed the warehouse foreign key references in the
--    productstock and sales tables to match the renamed
--    warehouse table and its primary key.
-- ============================================================
-- MEMBER CONTRIBUTIONS
-- Member 1: Juan Chavez
-- Member 2: Marvin Zhang
-- ============================================================

-- SECTION 1: SIMPLE STATEMENTS
-- Statement 01: Member 1: 0%, Member 2: 100%
-- Statement 02: Member 1: 0%, Member 2: 100%
-- Statement 03: Member 1: 0%, Member 2: 100%
-- Statement 04: Member 1: 0%, Member 2: 100%
-- Statement 05: Member 1: 0%, Member 2: 100%
-- Statement 06: Member 1: 0%, Member 2: 100%
-- Statement 07: Member 1: 25%, Member 2: 75%
-- Statement 08: Member 1: 25%, Member 2: 75%
-- Statement 09: Member 1: 25%, Member 2: 75%
-- Statement 10: Member 1: 25%, Member 2: 75%
-- Statement 11: Member 1: 25%, Member 2: 75%
-- Statement 12: Member 1: 25%, Member 2: 75%

-- SECTION 2: INTERMEDIATE STATEMENTS
-- Statement 13: Member 1: 0%, Member 2: 100%
-- Statement 14: Member 1: 0%, Member 2: 100%
-- Statement 15: Member 1: 0%, Member 2: 100%
-- Statement 16: Member 1: 0%, Member 2: 100%
-- Statement 17: Member 1: 0%, Member 2: 100%
-- Statement 18: Member 1: 0%, Member 2: 100%
-- Statement 19: Member 1: 0%, Member 2: 100%
-- Statement 20: Member 1: 0%, Member 2: 100%
-- Statement 21: Member 1: 0%, Member 2: 100%
-- Statement 22: Member 1: 0%, Member 2: 100%

-- SECTION 3: COMPLEX STATEMENTS
-- Statement 23: Member 1: 100%, Member 2: 0%
-- Statement 24: Member 1: 100%, Member 2: 0%
-- Statement 25: Member 1: 100%, Member 2: 0%
-- Statement 26: Member 1: 100%, Member 2: 0%
-- Statement 27: Member 1: 100%, Member 2: 0%
-- Statement 28: Member 1: 100%, Member 2: 0%
-- Statement 29: Member 1: 100%, Member 2: 0%
-- Statement 30: Member 1: 100%, Member 2: 0%
-- Statement 31: Member 1: 100%, Member 2: 0%
-- Statement 32: Member 1: 100%, Member 2: 0%
-- ============================================================

-- SECTION 1: SIMPLE STATEMENTS (1-12)
-- 1: Add Student Membership
-- Inserts a new student membership plan with a $25 annual fee.
INSERT INTO membership
VALUES (4, 'student', 25.00, 'student membership');

-- 2: Add Warehouse
-- Inserts a new warehouse location into the database.
INSERT INTO warehouse
VALUES (5, '300 Warehouse Road', 'New warehouse');

-- 3: Add Product
-- Inserts a bottled water product with its price and description.
INSERT INTO product
VALUES (
    901,
    'Bottled Water',
    'Kirkland',
    'Kirkland',
    'Beverage',
    4.99,
    '40-pack'
);

-- 4: Add Supplier
-- Inserts a new supplier responsible for providing bottled water.
INSERT INTO supplier
VALUES (
    51,
    'Water Supply Co',
    '500 Supplier St',
    '2095559000',
    0.00,
    'Water supplier'
);

-- 5: Connect Product and Supplier
-- Creates a product-supplier relationship and records available
-- quantity and restocking cost.
INSERT INTO productsupply
VALUES (901, 51, 500, 3.00, 'Primary supplier');

-- 6: Add Warehouse Inventory
-- Adds bottled water inventory to the newly created warehouse.
INSERT INTO productstock
VALUES (901, 5, 200);

-- 7: Update Product Price
-- Changes the retail price of the bottled water product.
UPDATE product
SET p_retailprice = 5.49
WHERE p_partkey = 901;

-- 8: Restock Inventory
-- Increases the bottled water inventory quantity by 100 units.
UPDATE productstock
SET st_quantity = st_quantity + 100
WHERE st_prodkey = 901
  AND st_warehousekey = 5;

-- 9: Update Customer Membership
-- Changes customer 1001 to membership type 3.
UPDATE customer
SET c_membershipkey = 3
WHERE c_custkey = 1001;

-- 10: Update Order Status
-- Changes sales order 5005 to completed status.
UPDATE sales
SET s_orderstatus = 'C'
WHERE s_orderkey = 5005;

-- 11: Delete Inventory Record
-- Deletes the bottled water inventory record from warehouse 5.
DELETE FROM productstock
WHERE st_prodkey = 901
  AND st_warehousekey = 5;

-- 12: Delete Product-Supplier Relationship
-- Removes the association between bottled water and its supplier.
DELETE FROM productsupply
WHERE ps_prodkey = 901
  AND ps_suppkey = 51;

-- SECTION 2: INTERMEDIATE STATEMENTS (13-22)
-- 13: Customer Membership Information
-- Joins customers and memberships to show each customer's
-- membership type.
SELECT c.c_name, m.m_name
FROM customer c
JOIN membership m
    ON c.c_membershipkey = m.m_membershipkey;

-- 14: Customer Sales Information
-- Joins sales and customers to display order numbers,
-- customer names, and order totals.
SELECT s.s_orderkey, c.c_name, s.s_totalprice
FROM sales s
JOIN customer c
    ON s.s_custkey = c.c_custkey;

-- 15: Warehouse Sales Information
-- Joins sales and warehouses to show which warehouse
-- is associated with each sales order.
SELECT s.s_orderkey, w.w_address
FROM sales s
JOIN warehouse w
    ON s.s_warehousekey = w.w_warehousekey;

-- 16: Warehouse Product Inventory
-- Joins products, inventory, and warehouses to display
-- product names, quantities, and warehouse addresses.
SELECT p.p_name, ps.st_quantity, w.w_address
FROM productstock ps
JOIN product p
    ON ps.st_prodkey = p.p_partkey
JOIN warehouse w
    ON ps.st_warehousekey = w.w_warehousekey;

-- 17: Product Supplier Information
-- Joins products with their suppliers to identify
-- which supplier provides each product.
SELECT p.p_name, s.s_name
FROM productsupply ps
JOIN product p
    ON ps.ps_prodkey = p.p_partkey
JOIN supplier s
    ON ps.ps_suppkey = s.s_suppkey;

-- 18: Total Inventory Per Product
-- Uses SUM and GROUP BY to calculate the total
-- stock quantity of each product across warehouses.
SELECT p.p_name, SUM(ps.st_quantity) AS total_stock
FROM product p
JOIN productstock ps
    ON p.p_partkey = ps.st_prodkey
GROUP BY p.p_partkey, p.p_name;

-- 19: Customer Spending
-- Uses SUM and GROUP BY to calculate the total
-- amount spent by each customer.
SELECT c.c_name, SUM(s.s_totalprice) AS amount_spent
FROM customer c
JOIN sales s
    ON c.c_custkey = s.s_custkey
GROUP BY c.c_custkey, c.c_name;

-- 20: Warehouse Revenue
-- Calculates the total recorded sales value
-- associated with each warehouse.
SELECT w.w_address, SUM(s.s_totalprice) AS revenue
FROM warehouse w
JOIN sales s
    ON w.w_warehousekey = s.s_warehousekey
GROUP BY w.w_warehousekey, w.w_address;

-- 21: Products With Multiple Suppliers
-- Uses GROUP BY and HAVING to find products
-- that are supplied by more than one supplier.
SELECT p.p_name, COUNT(ps.ps_suppkey) AS supplier_count
FROM product p
JOIN productsupply ps
    ON p.p_partkey = ps.ps_prodkey
GROUP BY p.p_partkey, p.p_name
HAVING COUNT(ps.ps_suppkey) > 1;

-- 22: Products Without Sales
-- Uses LEFT JOIN to identify products that
-- have never appeared in a sales order.
SELECT p.p_name
FROM product p
LEFT JOIN saleitems si
    ON p.p_partkey = si.si_prodkey
WHERE si.si_prodkey IS NULL;

-- SECTION 3: COMPLEX STATEMENTS (23-32)
-- 23. Product Inventory Summary
-- Uses a CTE to calculate total warehouse stock for each
-- product and displays the results alongside product details.
WITH inventory_summary AS (
    SELECT st_prodkey,
           SUM(st_quantity) AS total_stock
    FROM productstock
    GROUP BY st_prodkey
)
SELECT p.p_name,
       p.p_retailprice,
       COALESCE(i.total_stock, 0) AS total_stock
FROM product p
LEFT JOIN inventory_summary i
    ON p.p_partkey = i.st_prodkey;

-- 24. Customers Without Orders
-- Uses a correlated NOT EXISTS subquery to find customers
-- who have not placed any sales orders.
SELECT c.c_name
FROM customer c
WHERE NOT EXISTS (
    SELECT 1
    FROM sales s
    WHERE s.s_custkey = c.c_custkey
);

-- 25. Products With Suppliers
-- Finds products costing more than $20 that have
-- at least one supplier associated with them.
SELECT p.p_name, p.p_retailprice
FROM product p
WHERE p.p_retailprice > 20
AND EXISTS (
    SELECT 1
    FROM productsupply ps
    WHERE ps.ps_prodkey = p.p_partkey
);

-- 26. Rank Products by Price
-- Uses ROW_NUMBER to assign a ranking to each product,
-- starting with the most expensive product.
SELECT p_name,
       p_retailprice,
       ROW_NUMBER() OVER (
           ORDER BY p_retailprice DESC
       ) AS price_rank
FROM product
ORDER BY p_retailprice DESC;

-- 27. Compare Product Prices to the Average
-- Uses a CTE to calculate the average product price.
-- CASE identifies whether each product is above or below the average.
WITH avg_price AS (
    SELECT AVG(p_retailprice) AS average_price
    FROM product
)
SELECT p.p_name,
       p.p_retailprice,
       ROUND(a.average_price, 2) AS average_price,
       CASE
           WHEN p.p_retailprice > a.average_price THEN 'Above average'
           WHEN p.p_retailprice < a.average_price THEN 'Below average'
           ELSE 'At average'
       END AS price_category
FROM product p
CROSS JOIN avg_price a
ORDER BY p.p_retailprice DESC;

-- 28. Rank Product Categories by Maximum Price
-- Finds the most expensive product price in each category.
-- DENSE_RANK ranks categories without skipping numbers for ties.
WITH category_prices AS (
    SELECT p_type,
           MAX(p_retailprice) AS highest_price
    FROM product
    GROUP BY p_type
)
SELECT p_type,
       highest_price,
       DENSE_RANK() OVER (
           ORDER BY highest_price DESC
       ) AS price_rank
FROM category_prices
ORDER BY price_rank;

-- 29. Products Available at Two Warehouses
-- Uses INTERSECT to identify products stored
-- at both warehouse 1 and warehouse 2.
WITH shared_products AS (
    SELECT st_prodkey
    FROM productstock
    WHERE st_warehousekey = 1

    INTERSECT

    SELECT st_prodkey
    FROM productstock
    WHERE st_warehousekey = 2
)
SELECT p.p_name
FROM shared_products sp
JOIN product p
    ON sp.st_prodkey = p.p_partkey
ORDER BY p.p_name;

-- 30. Customer and Supplier Directory
-- Uses UNION to combine customer and supplier names
-- into a single contact directory without duplicates.
SELECT c_name AS contact_name
FROM customer

UNION

SELECT s_name
FROM supplier

ORDER BY contact_name;

-- 31. Low-Stock Products Without Backup Inventory
-- Uses EXCEPT to find products with fewer than 20 units
-- in warehouse 1 that lack at least 20 units in warehouse 2.
WITH low_stock_products AS (
    SELECT st_prodkey
    FROM productstock
    WHERE st_warehousekey = 1
      AND st_quantity < 20

    EXCEPT

    SELECT st_prodkey
    FROM productstock
    WHERE st_warehousekey = 2
      AND st_quantity >= 20
)
SELECT p.p_name, st.st_quantity
FROM low_stock_products l
JOIN product p
    ON l.st_prodkey = p.p_partkey
JOIN productstock st
    ON st.st_prodkey = l.st_prodkey
   AND st.st_warehousekey = 1
ORDER BY st.st_quantity;

-- 32. Sales Order Total Verification and Ranking
-- Uses a CTE to calculate each order total from its items.
-- DENSE_RANK ranks orders by value and CASE checks stored totals.
WITH order_totals AS (
    SELECT si_orderkey,
           ROUND(SUM(si_quantity * si_unitprice), 2)
           AS calculated_total
    FROM saleitems
    GROUP BY si_orderkey
)
SELECT o.si_orderkey,
       o.calculated_total,
       s.s_totalprice,
       CASE
           WHEN ABS(o.calculated_total - s.s_totalprice) < 0.005
               THEN 'Matches'
           ELSE 'Mismatch'
       END AS total_check,
       DENSE_RANK() OVER (
           ORDER BY o.calculated_total DESC
       ) AS order_rank
FROM order_totals o
JOIN sales s
    ON o.si_orderkey = s.s_orderkey
ORDER BY order_rank;