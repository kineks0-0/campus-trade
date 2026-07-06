CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  nickname VARCHAR(50) NOT NULL,
  role VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  CONSTRAINT uk_users_username UNIQUE (username)
);

CREATE TABLE IF NOT EXISTS product_categories (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  CONSTRAINT uk_product_categories_name UNIQUE (name)
);

CREATE INDEX IF NOT EXISTS idx_product_categories_enabled_sort
  ON product_categories (enabled, sort_order);

CREATE TABLE IF NOT EXISTS products (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  seller_id BIGINT NOT NULL,
  category_id BIGINT NOT NULL,
  title VARCHAR(80) NOT NULL,
  description TEXT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  status VARCHAR(32) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_products_seller_status
  ON products (seller_id, status);

CREATE INDEX IF NOT EXISTS idx_products_category_status
  ON products (category_id, status);

CREATE INDEX IF NOT EXISTS idx_products_status_created
  ON products (status, created_at);

CREATE TABLE IF NOT EXISTS product_images (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id BIGINT NOT NULL,
  image_url VARCHAR(500) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_product_images_product_sort
  ON product_images (product_id, sort_order);

CREATE TABLE IF NOT EXISTS favorites (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL,
  CONSTRAINT uk_favorites_user_product UNIQUE (user_id, product_id)
);

CREATE INDEX IF NOT EXISTS idx_favorites_product
  ON favorites (product_id);

CREATE TABLE IF NOT EXISTS product_messages (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  content VARCHAR(500) NOT NULL,
  created_at DATETIME NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_product_messages_product_created
  ON product_messages (product_id, created_at);

CREATE INDEX IF NOT EXISTS idx_product_messages_user_created
  ON product_messages (user_id, created_at);

CREATE TABLE IF NOT EXISTS trade_appointments (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id BIGINT NOT NULL,
  buyer_id BIGINT NOT NULL,
  seller_id BIGINT NOT NULL,
  status VARCHAR(40) NOT NULL,
  appointment_time DATETIME NOT NULL,
  appointment_place VARCHAR(100) NOT NULL,
  remark VARCHAR(255),
  confirmed_at DATETIME,
  cancelled_at DATETIME,
  completed_at DATETIME,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_trade_appointments_product_status
  ON trade_appointments (product_id, status);

CREATE INDEX IF NOT EXISTS idx_trade_appointments_buyer_status
  ON trade_appointments (buyer_id, status);

CREATE INDEX IF NOT EXISTS idx_trade_appointments_seller_status
  ON trade_appointments (seller_id, status);

CREATE TABLE IF NOT EXISTS product_audit_records (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  product_id BIGINT NOT NULL,
  auditor_id BIGINT NOT NULL,
  action_type VARCHAR(20) NOT NULL,
  from_status VARCHAR(32) NOT NULL,
  to_status VARCHAR(32) NOT NULL,
  reason VARCHAR(255),
  created_at DATETIME NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_product_audit_records_product_created
  ON product_audit_records (product_id, created_at);

CREATE INDEX IF NOT EXISTS idx_product_audit_records_auditor_created
  ON product_audit_records (auditor_id, created_at);

CREATE TABLE IF NOT EXISTS platform_settings (
  id BIGINT PRIMARY KEY,
  auto_approve_product_review TINYINT(1) NOT NULL DEFAULT 0,
  product_review_updated_by BIGINT,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);
