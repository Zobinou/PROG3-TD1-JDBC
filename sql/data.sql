
-- Insert Products
INSERT INTO product (id, name, price, creation_datetime) VALUES
(1, 'Laptop Dell XPS', 4500.00, '2025-01-05 09:30:00'),
(2, 'iPhone 13', 920.00, '2025-02-12 14:45:00'),
(3, 'Camera Sony NW300', 895.00, '2025-02-14 16:40:00'),
(4, 'Couver Logitech', 100.00, '2025-03-01 09:00:00'),
(5, 'Écran Samsung 27"', 120.00, '2025-03-10 08:00:00');

-- Insert Product categories
INSERT INTO product_category (id, name, product_id) VALUES
(1, 'Informatique', 1),
(2, 'Téléphonie', 2),
(3, 'Audio', 3),
(4, 'Accessoires', 4),
(5, 'Informatique', 5),
(6, 'Bureau', 5),
(7, 'Mobile', 2);
