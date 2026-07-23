# --- !Ups

ALTER TABLE orders ADD COLUMN IF NOT EXISTS cart_session_id VARCHAR(128) NOT NULL DEFAULT '';

CREATE INDEX IF NOT EXISTS idx_orders_cart_session ON orders(cart_session_id);

# --- !Downs

DROP INDEX IF EXISTS idx_orders_cart_session;
ALTER TABLE orders DROP COLUMN IF EXISTS cart_session_id;
