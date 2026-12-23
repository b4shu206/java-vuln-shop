INSERT INTO users (username, password, full_name, email, role) VALUES
('admin', 'Adm1n@VNPT2026', 'Quản trị viên', 'admin@vnptshop.local', 'ADMIN'),
('alice', 'alice123',       'Trần Thị Alice', 'alice@vnptshop.local', 'CUSTOMER'),
('bob',   'bob@456',        'Lê Văn Bob',     'bob@vnptshop.local',   'CUSTOMER');

INSERT INTO products (name, category, price, stock, description) VALUES
('Sim 4G VinaPhone D60G',        'SIM',      120000, 500, 'Gói 60GB/tháng'),
('Gói cước Data 30GB',           'DATA',      70000, 999, 'Dùng 30 ngày'),
('Router WiFi 6 iGate AX3000',   'THIETBI', 1450000,  40, 'Băng tần kép, 4 anten'),
('Camera VNPT HomeCam 2K',       'THIETBI',  690000,  75, 'Lưu trữ cloud 7 ngày'),
('Internet cáp quang Home 1',    'INTERNET', 220000, 999, 'Tốc độ 300Mbps'),
('Combo MyTV + Internet Home 2', 'INTERNET', 299000, 999, 'Truyền hình 150 kênh');

INSERT INTO orders (code, username, total, status) VALUES
('DH2026-0001', 'alice', 1570000, 'PAID'),
('DH2026-0002', 'alice', 220000,  'PENDING'),
('DH2026-0003', 'bob',   690000,  'PENDING');
