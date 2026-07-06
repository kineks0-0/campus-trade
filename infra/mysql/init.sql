CREATE TABLE IF NOT EXISTS users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  nickname VARCHAR(50) NOT NULL,
  role VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_users_username UNIQUE (username)
);

CREATE TABLE IF NOT EXISTS product_categories (
  id BIGINT NOT NULL AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_product_categories_name UNIQUE (name),
  INDEX idx_product_categories_enabled_sort (enabled, sort_order)
);

CREATE TABLE IF NOT EXISTS products (
  id BIGINT NOT NULL AUTO_INCREMENT,
  seller_id BIGINT NOT NULL,
  category_id BIGINT NOT NULL,
  title VARCHAR(80) NOT NULL,
  description TEXT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  status VARCHAR(32) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  PRIMARY KEY (id),
  INDEX idx_products_seller_status (seller_id, status),
  INDEX idx_products_category_status (category_id, status),
  INDEX idx_products_status_created (status, created_at)
);

CREATE TABLE IF NOT EXISTS product_images (
  id BIGINT NOT NULL AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  image_url VARCHAR(500) NOT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL,
  PRIMARY KEY (id),
  INDEX idx_product_images_product_sort (product_id, sort_order)
);

CREATE TABLE IF NOT EXISTS favorites (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_favorites_user_product UNIQUE (user_id, product_id),
  INDEX idx_favorites_product (product_id)
);

CREATE TABLE IF NOT EXISTS product_messages (
  id BIGINT NOT NULL AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  content VARCHAR(500) NOT NULL,
  created_at DATETIME NOT NULL,
  PRIMARY KEY (id),
  INDEX idx_product_messages_product_created (product_id, created_at),
  INDEX idx_product_messages_user_created (user_id, created_at)
);

CREATE TABLE IF NOT EXISTS trade_appointments (
  id BIGINT NOT NULL AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  buyer_id BIGINT NOT NULL,
  seller_id BIGINT NOT NULL,
  status VARCHAR(40) NOT NULL,
  appointment_time DATETIME NOT NULL,
  appointment_place VARCHAR(100) NOT NULL,
  remark VARCHAR(255) NULL,
  confirmed_at DATETIME NULL,
  cancelled_at DATETIME NULL,
  completed_at DATETIME NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  PRIMARY KEY (id),
  INDEX idx_trade_appointments_product_status (product_id, status),
  INDEX idx_trade_appointments_buyer_status (buyer_id, status),
  INDEX idx_trade_appointments_seller_status (seller_id, status)
);

CREATE TABLE IF NOT EXISTS product_audit_records (
  id BIGINT NOT NULL AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  auditor_id BIGINT NOT NULL,
  action_type VARCHAR(20) NOT NULL,
  from_status VARCHAR(32) NOT NULL,
  to_status VARCHAR(32) NOT NULL,
  reason VARCHAR(255) NULL,
  created_at DATETIME NOT NULL,
  PRIMARY KEY (id),
  INDEX idx_product_audit_records_product_created (product_id, created_at),
  INDEX idx_product_audit_records_auditor_created (auditor_id, created_at)
);

CREATE TABLE IF NOT EXISTS platform_settings (
  id BIGINT NOT NULL,
  auto_approve_product_review TINYINT(1) NOT NULL DEFAULT 0,
  product_review_updated_by BIGINT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  PRIMARY KEY (id)
);
