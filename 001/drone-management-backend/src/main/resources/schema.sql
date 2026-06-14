-- 无人机信息表（纯SQLite语法）
CREATE TABLE IF NOT EXISTS drone (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    model TEXT,
    type TEXT,
    max_altitude REAL,
    max_speed REAL,
    flight_time INTEGER,
    payload_capacity REAL,
    control_range REAL,
    battery_capacity INTEGER,
    weight REAL,
    ai_description TEXT,
    status INTEGER DEFAULT 1,
    create_time TEXT DEFAULT (datetime('now', 'localtime')),
    update_time TEXT DEFAULT (datetime('now', 'localtime'))
);

-- 索引
CREATE INDEX IF NOT EXISTS idx_drone_name ON drone(name);
CREATE INDEX IF NOT EXISTS idx_drone_type ON drone(type);
CREATE INDEX IF NOT EXISTS idx_drone_status ON drone(status);