-- ============ TABEL ============
CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  phone VARCHAR(20),
  role ENUM('customer','admin') NOT NULL DEFAULT 'customer',
  photo VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE categories (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(50) NOT NULL
);

CREATE TABLE menus (
  id INT AUTO_INCREMENT PRIMARY KEY,
  category_id INT NOT NULL,
  name VARCHAR(100) NOT NULL,
  description TEXT,
  price INT NOT NULL,
  image VARCHAR(255),
  is_available TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (category_id) REFERENCES categories(id)
);

CREATE TABLE toppings (
  id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  price INT NOT NULL,
  is_available TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE orders (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_code VARCHAR(20) NOT NULL UNIQUE,
  user_id INT NOT NULL,
  order_type ENUM('dine_in','take_away') NOT NULL,
  status ENUM('menunggu','diproses','siap','selesai','dibatalkan') NOT NULL DEFAULT 'menunggu',
  total INT NOT NULL,
  note VARCHAR(255),
  payment_proof VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE order_items (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_id INT NOT NULL,
  menu_id INT NOT NULL,
  menu_name VARCHAR(100) NOT NULL,
  qty INT NOT NULL,
  unit_price INT NOT NULL,
  subtotal INT NOT NULL,
  FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  FOREIGN KEY (menu_id) REFERENCES menus(id)
);

CREATE TABLE order_item_toppings (
  id INT AUTO_INCREMENT PRIMARY KEY,
  order_item_id INT NOT NULL,
  topping_id INT NOT NULL,
  topping_name VARCHAR(100) NOT NULL,
  price INT NOT NULL,
  FOREIGN KEY (order_item_id) REFERENCES order_items(id) ON DELETE CASCADE,
  FOREIGN KEY (topping_id) REFERENCES toppings(id)
);

-- ============ DATA AWAL ============
INSERT INTO categories (name) VALUES ('Es Teler'), ('Jus');

INSERT INTO menus (category_id, name, description, price, image) VALUES
(1, 'Es Teler Kuah Original', 'Es teler segar dengan alpukat, nangka, kelapa muda, dan kuah santan original.', 10000, 'uploads/menu-es-teler-original.jpg'),
(1, 'Es Teler Kuah Stroberi', 'Es teler dengan kuah stroberi manis yang segar dan wangi.', 10000, 'uploads/menu-es-teler-stroberi.jpg'),
(2, 'Jus Alpukat', 'Jus alpukat kental dan creamy.', 10000, 'uploads/menu-jus-alpukat.jpg'),
(2, 'Jus Naga', 'Jus buah naga merah segar.', 10000, 'uploads/menu-jus-naga.jpg'),
(2, 'Jus Mangga', 'Jus mangga manis dan segar.', 10000, 'uploads/menu-jus-mangga.jpg');

INSERT INTO toppings (name, price) VALUES
('Es Krim Vanila', 3000), ('Es Krim Coklat', 3000), ('Es Krim Stroberi', 3000),
('Keju', 3000), ('Oreo', 3000);