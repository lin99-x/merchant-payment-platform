-- ============================================================
-- Additional Tables for Demo
-- Products, Orders, OrderItems
-- ============================================================

-- Products table
CREATE TABLE IF NOT EXISTS products (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    merchant_id     UUID            NOT NULL REFERENCES merchants(id) ON DELETE CASCADE,
    name            VARCHAR(255)    NOT NULL,
    description     TEXT,
    price           BIGINT          NOT NULL CHECK (price > 0),
    currency        CHAR(3)         NOT NULL DEFAULT 'SEK',
    status          VARCHAR(50)     NOT NULL DEFAULT 'ACTIVE',
    image_url       TEXT,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_products_merchant ON products(merchant_id);
CREATE INDEX idx_products_status ON products(status);

-- Orders table
CREATE TYPE order_status AS ENUM ('PENDING', 'PAID', 'CANCELLED', 'CHECKOUT', 'REFUNDED');

CREATE TABLE IF NOT EXISTS orders (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    merchant_id     UUID            NOT NULL REFERENCES merchants(id) ON DELETE CASCADE,
    customer_id     UUID            REFERENCES customers(id) ON DELETE RESTRICT,
    payment_id      UUID            REFERENCES payments(id) ON DELETE SET NULL,
    status          order_status    NOT NULL DEFAULT 'PENDING',
    total           BIGINT          NOT NULL CHECK (total >= 0),
    currency        CHAR(3)         NOT NULL DEFAULT 'SEK',
    notes           TEXT,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_orders_merchant ON orders(merchant_id);
CREATE INDEX idx_orders_customer ON orders(customer_id);
CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_created_at ON orders(created_at DESC);

-- Order Items table
CREATE TABLE IF NOT EXISTS order_items (
    id              UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id        UUID            NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id      UUID            NOT NULL REFERENCES products(id) ON DELETE RESTRICT,
    quantity        INTEGER         NOT NULL CHECK (quantity > 0),
    unit_price      BIGINT          NOT NULL CHECK (unit_price > 0),
    subtotal        BIGINT          NOT NULL CHECK (subtotal > 0),
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_order_items_product ON order_items(product_id);

-- ============================================================
-- SEED DATA for Demo
-- ============================================================

-- Products for TechShop Sweden (merchant a0000000-0000-0000-0000-000000000001)
INSERT INTO products (id, merchant_id, name, description, price, currency, status, image_url) VALUES
    ('p0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'Mechanical Keyboard', 'Cherry MX Blue switches, RGB backlight', 59900, 'SEK', 'ACTIVE', 'https://placehold.co/400x300/2563eb/white?text=Keyboard'),
    ('p0000000-0000-0000-0000-000000000002', 'a0000000-0000-0000-0000-000000000001', 'Wireless Mouse', 'Logitech MX Master 3, ergonomic design', 29900, 'SEK', 'ACTIVE', 'https://placehold.co/400x300/16a34a/white?text=Mouse'),
    ('p0000000-0000-0000-0000-000000000003', 'a0000000-0000-0000-0000-000000000001', 'Gaming Headset', 'Sony WH-1000XM5, noise cancelling', 89900, 'SEK', 'ACTIVE', 'https://placehold.co/400x300/dc2626/white?text=Headset'),
    ('p0000000-0000-0000-0000-000000000004', 'a0000000-0000-0000-0000-000000000001', '27" Monitor', 'Dell UltraSharp 4K USB-C Hub', 199900, 'SEK', 'ACTIVE', 'https://placehold.co/400x300/9333ea/white?text=Monitor'),
    ('p0000000-0000-0000-0000-000000000005', 'a0000000-0000-0000-0000-000000000001', 'USB-C Hub', '7-in-1 adapter with HDMI and SD card', 14900, 'SEK', 'ACTIVE', 'https://placehold.co/400x300/ea580c/white?text=Hub'),
    ('p0000000-0000-0000-0000-000000000006', 'a0000000-0000-0000-0000-000000000001', 'Webcam 4K', 'Logitech Brio, auto focus', 44900, 'SEK', 'ACTIVE', 'https://placehold.co/400x300/0891b2/white?text=Webcam'),
    ('p0000000-0000-0000-0000-000000000007', 'a0000000-0000-0000-0000-000000000001', 'Desk Lamp', 'BenQ ScreenBar, auto dimming', 29900, 'SEK', 'ACTIVE', 'https://placehold.co/400x300/65a30d/white?text=Lamp'),
    ('p0000000-0000-0000-0000-000000000008', 'a0000000-0000-0000-0000-000000000001', 'Laptop Stand', 'Ergoemax adjustable aluminum stand', 19900, 'SEK', 'ACTIVE', 'https://placehold.co/400x300/475569/white?text=Stand');

-- Sample Orders for TechShop
INSERT INTO orders (id, merchant_id, customer_id, payment_id, status, total, currency, notes, created_at) VALUES
    ('o0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'c0000000-0000-0000-0000-000000000001', 'e0000000-0000-0000-0000-000000000001', 'PAID', 59900, 'SEK', 'Mechanical keyboard order', NOW() - INTERVAL '2 days'),
    ('o0000000-0000-0000-0000-000000000002', 'a0000000-0000-0000-0000-000000000001', 'c0000000-0000-0000-0000-000000000001', 'e0000000-0000-0000-0000-000000000002', 'PENDING', 29900, 'SEK', 'Wireless mouse order', NOW() - INTERVAL '1 day'),
    ('o0000000-0000-0000-0000-000000000003', 'a0000000-0000-0000-0000-000000000001', 'c0000000-0000-0000-0000-000000000002', NULL, 'CANCELLED', 89900, 'SEK', 'Gaming headset - cancelled', NOW() - INTERVAL '3 days');

-- Order Items
INSERT INTO order_items (id, order_id, product_id, quantity, unit_price, subtotal) VALUES
    ('oi000000-0000-0000-0000-000000000001', 'o0000000-0000-0000-0000-000000000001', 'p0000000-0000-0000-0000-000000000001', 1, 59900, 59900),
    ('oi000000-0000-0000-0000-000000000002', 'o0000000-0000-0000-0000-000000000002', 'p0000000-0000-0000-0000-000000000002', 1, 29900, 29900),
    ('oi000000-0000-0000-0000-000000000003', 'o0000000-0000-0000-0000-000000000003', 'p0000000-0000-0000-0000-000000000003', 1, 89900, 89900);

-- Additional customer for demo (Bob with account)
INSERT INTO customers (id, merchant_id, email, phone, name) VALUES
    ('c0000000-0000-0000-0000-000000000003', 'a0000000-0000-0000-0000-000000000001', 'demo@customer.com', '+46700000000', 'Demo Customer');

-- Payment method for demo customer
INSERT INTO payment_methods (id, customer_id, type, provider, token, last4, expiry_month, expiry_year, is_default) VALUES
    ('d0000000-0000-0000-0000-000000000003', 'c0000000-0000-0000-0000-000000000003', 'card', 'stripe', 'tok_demo_card', '4242', 12, 2028, TRUE);