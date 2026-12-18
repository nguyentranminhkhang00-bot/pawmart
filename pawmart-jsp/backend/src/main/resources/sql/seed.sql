INSERT INTO categories (id, name, pet_type, icon, sort_order) VALUES
(1, 'Hạt cho mèo', 'CAT', '🌾', 1),
(2, 'Pate & thức ăn ướt cho mèo', 'CAT', '🥫', 2),
(3, 'Hạt cho chó', 'DOG', '🦴', 3),
(4, 'Pate cho chó', 'DOG', '🍖', 4),
(5, 'Đồ chơi & phụ kiện', 'ALL', '🎾', 5),
(6, 'Chăm sóc & vệ sinh', 'ALL', '🧴', 6);

INSERT INTO products (name, description, price, sale_price, stock, image, brand, pet_type, category_id, featured, active, sold_count) VALUES
('Hạt Whiskas Adult cho mèo 1.1kg', 'Thức ăn hạt cho mèo trưởng thành từ 1 tuổi, vị cá biển, bổ sung vitamin và khoáng chất giúp mèo khoẻ mạnh, lông mượt.', 165000, 145000, 120, '/images/products/p1.svg', 'Whiskas', 'CAT', 1, TRUE, TRUE, 2100),
('Hạt Royal Canin Kitten 2kg', 'Hạt cho mèo con 4-12 tháng tuổi, hạt nhỏ dễ nhai, giàu đạm và DHA giúp phát triển não bộ.', 420000, NULL, 45, '/images/products/p2.svg', 'Royal Canin', 'CAT', 1, TRUE, TRUE, 860),
('Hạt Me-O cho mèo trưởng thành 1.3kg', 'Hạt mèo vị cá ngừ, bổ sung taurine tốt cho mắt và tim, phù hợp mèo trên 1 tuổi.', 135000, 119000, 200, '/images/products/p3.svg', 'Me-O', 'CAT', 1, FALSE, TRUE, 1500),
('Pate Whiskas vị cá ngừ 80g', 'Pate mèo vị cá ngừ thơm ngon, độ ẩm cao giúp mèo dễ tiêu hoá và bổ sung nước mỗi ngày.', 18000, NULL, 500, '/images/products/p4.svg', 'Whiskas', 'CAT', 2, FALSE, TRUE, 3200),
('Pate Nekko sốt gravy 70g', 'Pate mèo dạng sốt gravy vị cá hồi, thơm ngon, hấp dẫn cả mèo kén ăn.', 12000, 10500, 420, '/images/products/p5.svg', 'Nekko', 'CAT', 2, TRUE, TRUE, 2311),
('Pate Ciao Churu vị gà 4 thanh', 'Snack kem mèo dạng tuýp, tiện lợi để huấn luyện hoặc bổ sung dinh dưỡng.', 45000, NULL, 150, '/images/products/p6.svg', 'Ciao', 'CAT', 2, FALSE, TRUE, 980),
('Hạt Pedigree cho chó trưởng thành 1.5kg', 'Hạt chó vị bò và rau củ, cân bằng dưỡng chất cho chó trưởng thành trên 1 tuổi.', 175000, 155000, 90, '/images/products/p7.svg', 'Pedigree', 'DOG', 3, TRUE, TRUE, 1200),
('Hạt Royal Canin Mini Adult 1kg', 'Hạt dành cho chó giống nhỏ, hạt nhỏ vừa miệng, hỗ trợ tiêu hoá và lông óng mượt.', 320000, NULL, 35, '/images/products/p8.svg', 'Royal Canin', 'DOG', 3, FALSE, TRUE, 640),
('Pate Pedigree vị bò 130g', 'Pate cho chó vị bò mềm mịn, thơm ngon, dùng kèm hạt hoặc ăn riêng.', 22000, NULL, 300, '/images/products/p9.svg', 'Pedigree', 'DOG', 4, FALSE, TRUE, 1700),
('Xương gặm cho chó vị sữa', 'Xương gặm dai giúp chó giải toả năng lượng, sạch răng miệng, an toàn cho hệ tiêu hoá.', 35000, 29000, 180, '/images/products/p10.svg', 'PawMart', 'DOG', 4, FALSE, TRUE, 540),
('Cần câu đồ chơi cho mèo', 'Cần câu lông vũ giúp mèo vận động, giảm stress và tăng gắn kết với chủ.', 45000, NULL, 220, '/images/products/p11.svg', 'PawMart', 'ALL', 5, TRUE, TRUE, 320),
('Bóng nhựa đồ chơi cho chó', 'Bóng nhựa đàn hồi, an toàn, phù hợp chó nhỏ và vừa chơi trong nhà.', 25000, NULL, 260, '/images/products/p12.svg', 'PawMart', 'ALL', 5, FALSE, TRUE, 410),
('Cát vệ sinh mèo đậu nành 6L', 'Cát đậu nành thân thiện môi trường, khử mùi tốt, vón nhanh, có thể xả bồn cầu.', 95000, 85000, 80, '/images/products/p13.svg', 'PawMart', 'ALL', 6, TRUE, TRUE, 760),
('Sữa tắm cho chó mèo 500ml', 'Sữa tắm chiết xuất thảo mộc, dịu nhẹ, làm sạch và khử mùi cho chó mèo.', 120000, NULL, 110, '/images/products/p14.svg', 'Anivet', 'ALL', 6, FALSE, TRUE, 230),
('Bát ăn inox chống trượt', 'Bát inox 2 lớp chống trượt, dễ vệ sinh, dung tích 400ml.', 65000, NULL, 140, '/images/products/p15.svg', 'PawMart', 'ALL', 5, FALSE, TRUE, 150),
('Dây dắt chó đi dạo', 'Dây dắt chắc chắn, khoá kim loại, dài 1.5m, phù hợp chó nhỏ và trung bình.', 89000, 79000, 95, '/images/products/p16.svg', 'PawMart', 'DOG', 5, FALSE, TRUE, 180);
