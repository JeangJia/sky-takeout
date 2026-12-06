USE sky_take_out;

-- ============ 用户（微信用户）============
INSERT INTO user (id, openid, name, phone, sex, id_number, avatar, create_time) VALUES
(1, 'wx_openid_zhangsan_001', '张三', '13800000001', '1', '110101199001011111', 'https://example.com/avatar/zhangsan.png', NOW()),
(2, 'wx_openid_lisi_002', '李四', '13800000002', '2', '110101199202022222', 'https://example.com/avatar/lisi.png', NOW()),
(3, 'wx_openid_wangwu_003', '王五', '13800000003', '1', '110101199303033333', NULL, NOW()),
(4, 'wx_openid_zhaoliu_004', '赵六', '13800000004', '1', NULL, NULL, NOW());

-- ============ 地址簿 ============
INSERT INTO address_book (id, user_id, consignee, sex, phone, province_code, province_name, city_code, city_name, district_code, district_name, detail, label, is_default) VALUES
(1, 1, '张三', '1', '13800000001', '110000', '北京市', '110100', '北京市', '110105', '朝阳区', '望京街道xx小区1号楼101', '家', 1),
(2, 1, '张三', '1', '13800000001', '310000', '上海市', '310100', '上海市', '310115', '浦东新区', '张江高科xx大厦10层', '公司', 0),
(3, 2, '李四', '2', '13800000002', '440000', '广东省', '440100', '广州市', '440106', '天河区', '体育西路xx号', '家', 1),
(4, 3, '王五', '1', '13800000003', '440000', '广东省', '440300', '深圳市', '440305', '南山区', '科技园xx路', '公司', 0);

-- ============ 套餐 ============
INSERT INTO setmeal (id, category_id, name, price, status, description, image, create_time, update_time, create_user, update_user) VALUES
(1, 13, '人气烤鱼双人套餐', 99.00, 1, '招牌烤鱼+米饭+汤，适合两人用餐', 'https://example.com/setmeal/kaoyu.png', NOW(), NOW(), 1, 1),
(2, 13, '牛蛙畅享套餐', 128.00, 1, '金汤牛蛙+米饭+汤', 'https://example.com/setmeal/niuwa.png', NOW(), NOW(), 1, 1),
(3, 15, '商务午市套餐', 68.00, 1, '梅菜扣肉+米饭+时蔬', 'https://example.com/setmeal/wushi.png', NOW(), NOW(), 1, 1),
(4, 15, '商务晚市套餐', 88.00, 0, '酸菜鱼+主食，晚市专享', 'https://example.com/setmeal/wanshi.png', NOW(), NOW(), 1, 1);

-- ============ 套餐菜品关系 ============
INSERT INTO setmeal_dish (setmeal_id, dish_id, name, price, copies) VALUES
(1, 65, '草鱼2斤', 68.00, 1),
(1, 49, '米饭', 2.00, 2),
(1, 68, '鸡蛋汤', 4.00, 2),
(2, 62, '金汤酸菜牛蛙', 88.00, 1),
(2, 49, '米饭', 2.00, 2),
(2, 69, '平菇豆腐汤', 6.00, 1),
(3, 60, '梅菜扣肉', 58.00, 1),
(3, 49, '米饭', 2.00, 1),
(3, 54, '清炒小油菜', 18.00, 1),
(4, 51, '老坛酸菜鱼', 56.00, 1),
(4, 50, '馒头', 1.00, 2);

-- ============ 购物车 ============
INSERT INTO shopping_cart (name, image, user_id, dish_id, setmeal_id, dish_flavor, number, amount, create_time) VALUES
('米饭', 'https://sky-itcast.oss-cn-beijing.aliyuncs.com/76752350-2121-44d2-b477-10791c23a8ec.png', 1, 49, NULL, NULL, 2, 4.00, NOW()),
('草鱼2斤', 'https://sky-itcast.oss-cn-beijing.aliyuncs.com/b544d3ba-a1ae-4d20-a860-81cb5dec9e03.png', 1, 65, NULL, '微辣', 1, 68.00, NOW()),
('人气烤鱼双人套餐', 'https://example.com/setmeal/kaoyu.png', 1, NULL, 1, NULL, 1, 99.00, NOW()),
('雪花啤酒', 'https://sky-itcast.oss-cn-beijing.aliyuncs.com/bf8cbfc1-04d2-40e8-9826-061ee41ab87c.png', 2, 48, NULL, NULL, 1, 4.00, NOW());

-- ============ 订单（覆盖各种状态）============
INSERT INTO orders (id, number, status, user_id, address_book_id, order_time, checkout_time, pay_method, pay_status, amount, remark, phone, address, user_name, consignee, cancel_reason, rejection_reason, cancel_time, estimated_delivery_time, delivery_status, delivery_time, pack_amount, tableware_number, tableware_status) VALUES
(1, '202612050001', 5, 1, 1, '2026-12-05 11:00:00', '2026-12-05 11:05:00', 1, 1, 82.00, '不要辣', '13800000001', '北京市朝阳区望京街道xx小区1号楼101', '张三', '张三', NULL, NULL, NULL, '2026-12-05 12:00:00', 1, '2026-12-05 11:45:00', 2, 2, 1),
(2, '202612060002', 1, 2, 3, '2026-12-06 09:00:00', NULL, 2, 0, 128.00, NULL, '13800000002', '广州市天河区体育西路xx号', '李四', '李四', NULL, NULL, NULL, NULL, 1, NULL, 1, 1, 1),
(3, '202612060003', 2, 3, 4, '2026-12-06 10:00:00', '2026-12-06 10:01:00', 1, 1, 68.00, '少盐', '13800000003', '深圳市南山区科技园xx路', '王五', '王五', NULL, NULL, NULL, '2026-12-06 11:30:00', 1, NULL, 1, 1, 1),
(4, '202612060004', 3, 1, 2, '2026-12-06 10:30:00', '2026-12-06 10:31:00', 1, 1, 88.00, NULL, '13800000001', '上海市浦东新区张江高科xx大厦10层', '张三', '张三', NULL, NULL, NULL, '2026-12-06 12:00:00', 1, NULL, 2, 1, 0),
(5, '202612060005', 4, 2, 3, '2026-12-06 11:00:00', '2026-12-06 11:02:00', 2, 1, 136.00, '尽快送达', '13800000002', '广州市天河区体育西路xx号', '李四', '李四', NULL, NULL, NULL, '2026-12-06 12:30:00', 1, NULL, 1, 2, 1),
(6, '202612060006', 6, 3, 4, '2026-12-06 11:30:00', NULL, 1, 0, 56.00, NULL, '13800000003', '深圳市南山区科技园xx路', '王五', '王五', '下单后不想要了', NULL, '2026-12-06 11:35:00', NULL, 1, NULL, 1, 1, 1),
(7, '202612060007', 7, 1, 1, '2026-12-06 12:00:00', '2026-12-06 12:01:00', 1, 2, 99.00, NULL, '13800000001', '北京市朝阳区望京街道xx小区1号楼101', '张三', '张三', NULL, '菜品质量问题', NULL, NULL, 1, NULL, 2, 2, 1);

-- ============ 订单明细 ============
INSERT INTO order_detail (name, image, order_id, dish_id, setmeal_id, dish_flavor, number, amount) VALUES
('草鱼2斤', 'https://sky-itcast.oss-cn-beijing.aliyuncs.com/b544d3ba-a1ae-4d20-a860-81cb5dec9e03.png', 1, 65, NULL, '微辣', 1, 68.00),
('米饭', 'https://sky-itcast.oss-cn-beijing.aliyuncs.com/76752350-2121-44d2-b477-10791c23a8ec.png', 1, 49, NULL, NULL, 2, 4.00),
('鸡蛋汤', 'https://sky-itcast.oss-cn-beijing.aliyuncs.com/c09a0ee8-9d19-428d-81b9-746221824113.png', 1, 68, NULL, NULL, 2, 8.00),
('商务午市套餐', 'https://example.com/setmeal/wushi.png', 3, NULL, 3, NULL, 1, 68.00),
('米饭', 'https://sky-itcast.oss-cn-beijing.aliyuncs.com/76752350-2121-44d2-b477-10791c23a8ec.png', 3, 49, NULL, NULL, 1, 2.00),
('金汤酸菜牛蛙', 'https://sky-itcast.oss-cn-beijing.aliyuncs.com/7694a5d8-7938-4e9d-8b9e-2075983a2e38.png', 5, 62, NULL, '中辣', 1, 88.00),
('米饭', 'https://sky-itcast.oss-cn-beijing.aliyuncs.com/76752350-2121-44d2-b477-10791c23a8ec.png', 5, 49, NULL, NULL, 2, 4.00);
