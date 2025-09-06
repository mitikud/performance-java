CREATE TABLE IF NOT EXISTS orders (
                                      id SERIAL PRIMARY KEY,
                                      product VARCHAR(100),
    quantity INT,
    status VARCHAR(20)
    );
CREATE INDEX idx_orders_status ON orders(status);
