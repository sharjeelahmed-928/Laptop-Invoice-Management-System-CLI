-- Run this file once in Supabase Dashboard -> SQL Editor.

CREATE TABLE IF NOT EXISTS app_users (
    user_id SERIAL PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    user_password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN','DISTRIBUTOR','SHOPKEEPER')),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS distributors (
    distributor_id SERIAL PRIMARY KEY,
    user_id INT UNIQUE REFERENCES app_users(user_id),
    business_name VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS shopkeepers (
    shopkeeper_id SERIAL PRIMARY KEY,
    user_id INT UNIQUE REFERENCES app_users(user_id),
    shop_name VARCHAR(120) NOT NULL
);

CREATE TABLE IF NOT EXISTS laptops (
    laptop_id SERIAL PRIMARY KEY,
    model_name VARCHAR(120) NOT NULL,
    brand VARCHAR(60) NOT NULL,
    unit_price NUMERIC(12,2) NOT NULL CHECK (unit_price >= 0),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS distributor_inventory (
    inventory_id SERIAL PRIMARY KEY,
    distributor_id INT NOT NULL REFERENCES distributors(distributor_id),
    laptop_id INT NOT NULL REFERENCES laptops(laptop_id),
    quantity INT NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    UNIQUE(distributor_id, laptop_id)
);

CREATE TABLE IF NOT EXISTS shopkeeper_inventory (
    shop_inventory_id SERIAL PRIMARY KEY,
    shopkeeper_id INT NOT NULL REFERENCES shopkeepers(shopkeeper_id),
    distributor_id INT NOT NULL REFERENCES distributors(distributor_id),
    laptop_id INT NOT NULL REFERENCES laptops(laptop_id),
    quantity INT NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    UNIQUE(shopkeeper_id, distributor_id, laptop_id)
);

CREATE TABLE IF NOT EXISTS customer_orders (
    order_id SERIAL PRIMARY KEY,
    shopkeeper_id INT NOT NULL REFERENCES shopkeepers(shopkeeper_id),
    distributor_id INT NOT NULL REFERENCES distributors(distributor_id),
    order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(40) NOT NULL DEFAULT 'PENDING',
    total_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    priority VARCHAR(10) NOT NULL DEFAULT 'NORMAL' CHECK (priority IN ('NORMAL','URGENT'))
);

CREATE TABLE IF NOT EXISTS order_items (
    order_item_id SERIAL PRIMARY KEY,
    order_id INT NOT NULL REFERENCES customer_orders(order_id) ON DELETE CASCADE,
    laptop_id INT NOT NULL REFERENCES laptops(laptop_id),
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price NUMERIC(12,2) NOT NULL CHECK (unit_price >= 0)
);

CREATE TABLE IF NOT EXISTS deliveries (
    delivery_id SERIAL PRIMARY KEY,
    order_id INT UNIQUE NOT NULL REFERENCES customer_orders(order_id),
    delivery_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    delivery_date TIMESTAMP
);

CREATE TABLE IF NOT EXISTS invoices (
    invoice_id SERIAL PRIMARY KEY,
    order_id INT UNIQUE NOT NULL REFERENCES customer_orders(order_id),
    invoice_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount NUMERIC(12,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS invoice_items (
    invoice_item_id SERIAL PRIMARY KEY,
    invoice_id INT NOT NULL REFERENCES invoices(invoice_id) ON DELETE CASCADE,
    laptop_id INT NOT NULL REFERENCES laptops(laptop_id),
    quantity INT NOT NULL,
    unit_price NUMERIC(12,2) NOT NULL,
    line_total NUMERIC(12,2) NOT NULL
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id SERIAL PRIMARY KEY,
    invoice_id INT NOT NULL REFERENCES invoices(invoice_id),
    payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    amount NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    method VARCHAR(30) NOT NULL CHECK (method IN ('CASH','BANK TRANSFER','JAZZCASH','EASYPAISA')),
    note VARCHAR(200)
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id SERIAL PRIMARY KEY,
    order_id INT REFERENCES customer_orders(order_id),
    payment_id INT REFERENCES payments(payment_id),
    description VARCHAR(200) NOT NULL,
    transaction_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO app_users(full_name, username, user_password, role)
VALUES ('System Admin','admin','admin123','ADMIN')
ON CONFLICT (username) DO NOTHING;

INSERT INTO app_users(full_name, username, user_password, role)
VALUES ('Demo Distributor','distributor','dist123','DISTRIBUTOR')
ON CONFLICT (username) DO NOTHING;

INSERT INTO app_users(full_name, username, user_password, role)
VALUES ('Demo Shopkeeper','shopkeeper','shop123','SHOPKEEPER')
ON CONFLICT (username) DO NOTHING;

INSERT INTO distributors(user_id, business_name)
SELECT user_id, 'Demo Laptop Distributor' FROM app_users WHERE username='distributor'
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO shopkeepers(user_id, shop_name)
SELECT user_id, 'Demo Laptop Shop' FROM app_users WHERE username='shopkeeper'
ON CONFLICT (user_id) DO NOTHING;

INSERT INTO laptops(model_name, brand, unit_price)
SELECT 'ThinkPad E14','Lenovo',150000
WHERE NOT EXISTS (SELECT 1 FROM laptops WHERE model_name='ThinkPad E14');

INSERT INTO laptops(model_name, brand, unit_price)
SELECT 'Pavilion 15','HP',135000
WHERE NOT EXISTS (SELECT 1 FROM laptops WHERE model_name='Pavilion 15');

INSERT INTO distributor_inventory(distributor_id, laptop_id, quantity)
SELECT d.distributor_id, l.laptop_id, 20
FROM distributors d CROSS JOIN laptops l
ON CONFLICT (distributor_id, laptop_id) DO NOTHING;

-- REST API setup for the beginner Java client.
-- This is a classroom/demo policy: anon can access the demo tables.
-- Do not use this policy or the sample plaintext passwords for real customer data.

ALTER TABLE app_users ENABLE ROW LEVEL SECURITY;
ALTER TABLE distributors ENABLE ROW LEVEL SECURITY;
ALTER TABLE shopkeepers ENABLE ROW LEVEL SECURITY;
ALTER TABLE laptops ENABLE ROW LEVEL SECURITY;
ALTER TABLE distributor_inventory ENABLE ROW LEVEL SECURITY;
ALTER TABLE shopkeeper_inventory ENABLE ROW LEVEL SECURITY;
ALTER TABLE customer_orders ENABLE ROW LEVEL SECURITY;
ALTER TABLE order_items ENABLE ROW LEVEL SECURITY;
ALTER TABLE deliveries ENABLE ROW LEVEL SECURITY;
ALTER TABLE invoices ENABLE ROW LEVEL SECURITY;
ALTER TABLE invoice_items ENABLE ROW LEVEL SECURITY;
ALTER TABLE payments ENABLE ROW LEVEL SECURITY;
ALTER TABLE transactions ENABLE ROW LEVEL SECURITY;

GRANT USAGE ON SCHEMA public TO anon;
GRANT SELECT, INSERT, UPDATE ON ALL TABLES IN SCHEMA public TO anon;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO anon;

DO $$
DECLARE t TEXT;
BEGIN
    FOREACH t IN ARRAY ARRAY['app_users','distributors','shopkeepers','laptops',
        'distributor_inventory','shopkeeper_inventory','customer_orders','order_items',
        'deliveries','invoices','invoice_items','payments','transactions']
    LOOP
        EXECUTE format('DROP POLICY IF EXISTS demo_access ON public.%I', t);
        EXECUTE format('CREATE POLICY demo_access ON public.%I FOR ALL TO anon USING (true) WITH CHECK (true)', t);
    END LOOP;
END $$;


-- Public self-registration is limited to SHOPKEEPER and DISTRIBUTOR accounts.
-- Admin accounts must be created by an administrator using a trusted process.
CREATE OR REPLACE FUNCTION register_business_account(
    full_name_input VARCHAR,
    username_input VARCHAR,
    password_input VARCHAR,
    role_input VARCHAR,
    business_name_input VARCHAR
)
RETURNS TEXT
LANGUAGE plpgsql
AS $$
DECLARE
    new_user_id INT;
    clean_username VARCHAR(50);
    clean_role VARCHAR(20);
BEGIN
    clean_username := trim(username_input);
    clean_role := upper(trim(role_input));

    IF trim(coalesce(full_name_input, '')) = ''
       OR trim(coalesce(business_name_input, '')) = ''
       OR clean_username = ''
       OR coalesce(password_input, '') = '' THEN
        RAISE EXCEPTION 'All registration fields are required.';
    END IF;

    IF clean_role NOT IN ('SHOPKEEPER', 'DISTRIBUTOR') THEN
        RAISE EXCEPTION 'Only Shopkeeper and Distributor registration is allowed.';
    END IF;

    IF length(clean_username) > 50 OR length(trim(full_name_input)) > 100
       OR length(trim(business_name_input)) > 120 OR length(password_input) > 100 THEN
        RAISE EXCEPTION 'One or more registration fields are too long.';
    END IF;

    IF position(' ' in clean_username) > 0 THEN
        RAISE EXCEPTION 'Username cannot contain spaces.';
    END IF;

    IF length(password_input) < 6 THEN
        RAISE EXCEPTION 'Password must contain at least 6 characters.';
    END IF;

    IF EXISTS (SELECT 1 FROM app_users WHERE username = clean_username) THEN
        RAISE EXCEPTION 'Username already exists. Please choose another.';
    END IF;

    INSERT INTO app_users(full_name, username, user_password, role, active)
    VALUES (trim(full_name_input), clean_username, password_input, clean_role, TRUE)
    RETURNING user_id INTO new_user_id;

    IF clean_role = 'SHOPKEEPER' THEN
        INSERT INTO shopkeepers(user_id, shop_name)
        VALUES (new_user_id, trim(business_name_input));
    ELSE
        INSERT INTO distributors(user_id, business_name)
        VALUES (new_user_id, trim(business_name_input));
    END IF;

    RETURN 'Account created successfully for ' || clean_role || '. Your account is ready to use.';
END;
$$;

-- The following functions keep multi-table actions atomic, like the old JDBC transactions.
CREATE OR REPLACE FUNCTION place_order(
    shopkeeper_id_input INT,
    distributor_id_input INT,
    laptop_id_input INT,
    quantity_input INT,
    priority_input VARCHAR
) RETURNS INT
LANGUAGE plpgsql
AS $$
DECLARE price_value NUMERIC(12,2);
DECLARE order_number INT;
BEGIN
    IF quantity_input <= 0 THEN RAISE EXCEPTION 'Quantity must be greater than zero.'; END IF;
    IF priority_input NOT IN ('NORMAL','URGENT') THEN RAISE EXCEPTION 'Invalid priority.'; END IF;

    SELECT l.unit_price INTO price_value
    FROM laptops l
    JOIN distributor_inventory di ON di.laptop_id = l.laptop_id
    WHERE l.laptop_id = laptop_id_input
      AND l.active = TRUE
      AND di.distributor_id = distributor_id_input
      AND di.quantity >= quantity_input
    FOR UPDATE OF di;

    IF price_value IS NULL THEN RAISE EXCEPTION 'Laptop not found or stock is insufficient.'; END IF;

    -- Reserve stock immediately so two pending orders cannot promise the same units.
    UPDATE distributor_inventory
    SET quantity = quantity - quantity_input
    WHERE distributor_id = distributor_id_input AND laptop_id = laptop_id_input;

    INSERT INTO customer_orders(shopkeeper_id, distributor_id, status, total_amount, priority)
    VALUES (shopkeeper_id_input, distributor_id_input, 'PENDING', price_value * quantity_input, priority_input)
    RETURNING order_id INTO order_number;

    INSERT INTO order_items(order_id, laptop_id, quantity, unit_price)
    VALUES (order_number, laptop_id_input, quantity_input, price_value);

    INSERT INTO transactions(order_id, description)
    VALUES (order_number, 'Order placed; stock reserved');

    RETURN order_number;
END;
$$;

CREATE OR REPLACE FUNCTION process_order(
    order_id_input INT,
    distributor_id_input INT,
    approve_input BOOLEAN
) RETURNS TEXT
LANGUAGE plpgsql
AS $$
DECLARE order_shopkeeper INT;
DECLARE order_status VARCHAR(40);
DECLARE item RECORD;
DECLARE available_qty INT;
DECLARE invoice_number INT;
DECLARE invoice_total NUMERIC(12,2) := 0;
BEGIN
    SELECT shopkeeper_id, status INTO order_shopkeeper, order_status
    FROM customer_orders
    WHERE order_id = order_id_input AND distributor_id = distributor_id_input
    FOR UPDATE;

    IF NOT FOUND THEN RAISE EXCEPTION 'Order not found.'; END IF;
    IF order_status <> 'PENDING' THEN RAISE EXCEPTION 'Order is not pending.'; END IF;

    IF NOT approve_input THEN
        UPDATE distributor_inventory di
        SET quantity = di.quantity + oi.quantity
        FROM order_items oi
        WHERE oi.order_id = order_id_input
          AND di.distributor_id = distributor_id_input
          AND di.laptop_id = oi.laptop_id;
        UPDATE customer_orders SET status = 'REJECTED' WHERE order_id = order_id_input;
        INSERT INTO transactions(order_id, description)
        VALUES (order_id_input, 'Order rejected; reserved stock released');
        RETURN 'Order rejected. Reserved stock returned.';
    END IF;

    FOR item IN SELECT laptop_id, quantity, unit_price
                FROM order_items WHERE order_id = order_id_input
    LOOP
        invoice_total := invoice_total + (item.unit_price * item.quantity);
    END LOOP;

    FOR item IN SELECT laptop_id, quantity, unit_price
                FROM order_items WHERE order_id = order_id_input
    LOOP
        -- Quantity was already reserved in place_order; transfer it to shopkeeper stock.
        INSERT INTO shopkeeper_inventory(shopkeeper_id, distributor_id, laptop_id, quantity)
        VALUES (order_shopkeeper, distributor_id_input, item.laptop_id, item.quantity)
        ON CONFLICT (shopkeeper_id, distributor_id, laptop_id)
        DO UPDATE SET quantity = shopkeeper_inventory.quantity + EXCLUDED.quantity;
    END LOOP;

    UPDATE customer_orders SET status = 'APPROVED', total_amount = invoice_total
    WHERE order_id = order_id_input;

    INSERT INTO deliveries(order_id, delivery_status, delivery_date)
    VALUES (order_id_input, 'PENDING', NULL);

    INSERT INTO invoices(order_id, total_amount)
    VALUES (order_id_input, invoice_total)
    RETURNING invoice_id INTO invoice_number;

    INSERT INTO invoice_items(invoice_id, laptop_id, quantity, unit_price, line_total)
    SELECT invoice_number, laptop_id, quantity, unit_price, unit_price * quantity
    FROM order_items WHERE order_id = order_id_input;

    INSERT INTO transactions(order_id, description)
    VALUES (order_id_input, 'Invoice generated');

    RETURN 'Order approved. Stock updated and invoice generated.';
END;
$$;

CREATE OR REPLACE FUNCTION make_payment(
    invoice_id_input INT,
    shopkeeper_id_input INT,
    amount_input NUMERIC(12,2),
    method_input VARCHAR
) RETURNS INT
LANGUAGE plpgsql
AS $$
DECLARE invoice_total NUMERIC(12,2);
DECLARE already_paid NUMERIC(12,2);
DECLARE payment_number INT;
BEGIN
    SELECT i.total_amount INTO invoice_total
    FROM invoices i
    JOIN customer_orders o ON o.order_id = i.order_id
    WHERE i.invoice_id = invoice_id_input AND o.shopkeeper_id = shopkeeper_id_input
    FOR UPDATE OF i;
    IF NOT FOUND THEN RAISE EXCEPTION 'Invoice not found.'; END IF;

    SELECT COALESCE(SUM(amount), 0) INTO already_paid
    FROM payments WHERE invoice_id = invoice_id_input;

    IF amount_input <= 0 OR amount_input > (invoice_total - already_paid) THEN
        RAISE EXCEPTION 'Invalid payment amount.';
    END IF;
    IF method_input NOT IN ('CASH','BANK TRANSFER','JAZZCASH','EASYPAISA') THEN
        RAISE EXCEPTION 'Invalid payment method.';
    END IF;

    INSERT INTO payments(invoice_id, amount, method)
    VALUES (invoice_id_input, amount_input, method_input)
    RETURNING payment_id INTO payment_number;

    INSERT INTO transactions(payment_id, description)
    VALUES (payment_number, 'Invoice payment received');

    RETURN payment_number;
END;
$$;


CREATE OR REPLACE FUNCTION update_delivery_status(
    order_id_input INT,
    distributor_id_input INT,
    status_input VARCHAR
) RETURNS TEXT
LANGUAGE plpgsql
AS $$
DECLARE current_status VARCHAR(30);
BEGIN
    IF status_input NOT IN ('SHIPPED', 'DELIVERED') THEN
        RAISE EXCEPTION 'Invalid delivery status.';
    END IF;

    SELECT d.delivery_status INTO current_status
    FROM deliveries d
    JOIN customer_orders o ON o.order_id = d.order_id
    WHERE d.order_id = order_id_input
      AND o.distributor_id = distributor_id_input
      AND o.status = 'APPROVED'
    FOR UPDATE OF d;

    IF NOT FOUND THEN RAISE EXCEPTION 'Approved order delivery not found.'; END IF;
    IF current_status = 'DELIVERED' THEN RAISE EXCEPTION 'Delivery is already completed.'; END IF;
    IF status_input = 'SHIPPED' AND current_status <> 'PENDING' THEN
        RAISE EXCEPTION 'Only pending deliveries can be marked shipped.';
    END IF;

    UPDATE deliveries
    SET delivery_status = status_input,
        delivery_date = CASE WHEN status_input = 'DELIVERED' THEN CURRENT_TIMESTAMP ELSE delivery_date END
    WHERE order_id = order_id_input;

    INSERT INTO transactions(order_id, description)
    VALUES (order_id_input, 'Delivery status changed to ' || status_input);
    RETURN 'Delivery status updated to ' || status_input || '.';
END;
$$;

GRANT EXECUTE ON FUNCTION register_business_account(VARCHAR,VARCHAR,VARCHAR,VARCHAR,VARCHAR) TO anon;
GRANT EXECUTE ON FUNCTION place_order(INT,INT,INT,INT,VARCHAR) TO anon;
GRANT EXECUTE ON FUNCTION process_order(INT,INT,BOOLEAN) TO anon;
GRANT EXECUTE ON FUNCTION make_payment(INT,INT,NUMERIC,VARCHAR) TO anon;
GRANT EXECUTE ON FUNCTION update_delivery_status(INT,INT,VARCHAR) TO anon;
