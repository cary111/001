-- 插入测试数据（AUTOINCREMENT 表会自动分配 id）
INSERT OR IGNORE INTO drone (name, model, type, max_altitude, max_speed, flight_time, payload_capacity, control_range, battery_capacity, weight, ai_description, status)
VALUES
('大疆Mavic 3', 'M3-001', '消费级', 6000, 21, 46, 0.9, 15, 5000, 895, '专业航拍无人机，搭载哈苏相机，支持4K/60fps视频拍摄', 1),
('大疆Air 2S', 'A2S-002', '消费级', 5000, 19, 31, 0.5, 12, 3500, 595, '便携航拍无人机，1英寸传感器，画质出色', 1),
('大疆Mini 3 Pro', 'M3P-003', '迷你级', 4000, 16, 34, 0.25, 10, 2453, 249, '249g轻量化设计，4K HDR视频，三向避障', 1);