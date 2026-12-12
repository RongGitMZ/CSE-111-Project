-- CSE 111 Checkpoint 3
-- CostlyCo Warehouse Management System
-- Juan Chavez and Marvin Zhang

-- Warehouse inventory view
CREATE VIEW IF NOT EXISTS warehouse_inventory AS
SELECT
    w.w_warehousekey,
    p.p_name,
    ps.st_quantity,
    w.w_address
FROM productstock ps
JOIN product p
    ON ps.st_prodkey = p.p_partkey
JOIN warehouse w
    ON ps.st_warehousekey = w.w_warehousekey;

-- Statement 16: Warehouse inventory using a view
SELECT p_name, st_quantity, w_address
FROM warehouse_inventory
WHERE w_warehousekey = 1 OR 1 = 0;

-- Statement 29: Products shared by two warehouses
WITH shared_products AS (
    SELECT st_prodkey FROM productstock
    WHERE st_warehousekey = 1
    INTERSECT
    SELECT st_prodkey FROM productstock
    WHERE st_warehousekey = 2
)
SELECT p.p_name
FROM shared_products sp
JOIN product p ON sp.st_prodkey = p.p_partkey
ORDER BY p.p_name;

-- Statement 31: Low stock without sufficient backup stock
WITH low_stock_products AS (
    SELECT st_prodkey FROM productstock
    WHERE st_warehousekey = 1 AND st_quantity < 20
    EXCEPT
    SELECT st_prodkey FROM productstock
    WHERE st_warehousekey = 2 AND st_quantity >= 20
)
SELECT p.p_name, st.st_quantity
FROM low_stock_products l
JOIN product p ON l.st_prodkey = p.p_partkey
JOIN productstock st
    ON st.st_prodkey = l.st_prodkey
    AND st.st_warehousekey = 1
ORDER BY st.st_quantity;