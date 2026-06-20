CREATE DATABASE IF NOT EXISTS package_station DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE package_station;

DROP TABLE IF EXISTS operation_log;
DROP TABLE IF EXISTS package_image;
DROP TABLE IF EXISTS package_info;
DROP TABLE IF EXISTS courier_company;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) NOT NULL COMMENT '姓名',
    phone VARCHAR(20) COMMENT '手机号',
    role VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色 ADMIN/USER',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 1正常 0禁用',
    avatar VARCHAR(255) COMMENT '头像',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
) COMMENT '系统用户';

CREATE TABLE courier_company (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL COMMENT '快递公司名称',
    code VARCHAR(20) NOT NULL COMMENT '编码',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    sort_order INT DEFAULT 0,
    status TINYINT NOT NULL DEFAULT 1,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0
) COMMENT '快递公司';

CREATE TABLE package_info (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    tracking_no VARCHAR(50) NOT NULL COMMENT '运单号',
    recipient_phone VARCHAR(20) NOT NULL COMMENT '收件人手机号',
    recipient_name VARCHAR(50) COMMENT '收件人姓名',
    courier_company_id BIGINT NOT NULL COMMENT '快递公司ID',
    courier_company_name VARCHAR(50) NOT NULL COMMENT '快递公司名称',
    shelf_location VARCHAR(50) NOT NULL COMMENT '货架位置',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待取件 1已取件',
    inbound_time DATETIME NOT NULL COMMENT '入库时间',
    outbound_time DATETIME COMMENT '出库时间',
    operator_id BIGINT COMMENT '操作员ID',
    operator_name VARCHAR(50) COMMENT '操作员姓名',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    UNIQUE KEY uk_tracking_no (tracking_no),
    KEY idx_recipient_phone (recipient_phone),
    KEY idx_status (status),
    KEY idx_inbound_time (inbound_time)
) COMMENT '包裹信息';

CREATE TABLE package_image (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    package_id BIGINT NOT NULL COMMENT '包裹ID',
    image_url VARCHAR(255) NOT NULL COMMENT '图片路径',
    sort_order INT DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_package_id (package_id)
) COMMENT '包裹图片';

CREATE TABLE operation_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT COMMENT '操作人ID',
    user_name VARCHAR(50) COMMENT '操作人',
    module VARCHAR(50) COMMENT '模块',
    action VARCHAR(100) COMMENT '操作',
    content VARCHAR(500) COMMENT '内容',
    ip VARCHAR(50) COMMENT 'IP',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) COMMENT '操作日志';

-- 密码均为 123456 (BCrypt)
INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', '13800000001', 'ADMIN', 1),
('staff01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '驿站小哥张三', '13800000002', 'ADMIN', 1),
('user01', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李明', '13912345678', 'USER', 1),
('user02', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王芳', '13987654321', 'USER', 1),
('user03', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵强', '13611112222', 'USER', 1);

INSERT INTO courier_company (name, code, contact_phone, sort_order) VALUES
('顺丰速运', 'SF', '95338', 1),
('中通快递', 'ZTO', '95311', 2),
('圆通速递', 'YTO', '95554', 3),
('韵达快递', 'YD', '95546', 4),
('申通快递', 'STO', '95543', 5),
('京东物流', 'JD', '950616', 6),
('极兔速递', 'JT', '956025', 7),
('邮政EMS', 'EMS', '11183', 8);

-- 测试包裹：含待取件、已取件、逾期滞留
INSERT INTO package_info (tracking_no, recipient_phone, recipient_name, courier_company_id, courier_company_name, shelf_location, status, inbound_time, outbound_time, operator_id, operator_name, remark) VALUES
('SF10086001001', '13912345678', '李明', 1, '顺丰速运', 'A-01-03', 0, DATE_SUB(NOW(), INTERVAL 60 HOUR), NULL, 2, '驿站小哥张三', '易碎品请轻拿轻放'),
('ZTO20086002002', '13912345678', '李明', 2, '中通快递', 'A-02-01', 0, DATE_SUB(NOW(), INTERVAL 12 HOUR), NULL, 2, '驿站小哥张三', '标准包裹'),
('YTO30086003003', '13987654321', '王芳', 3, '圆通速递', 'B-01-02', 0, DATE_SUB(NOW(), INTERVAL 72 HOUR), NULL, 2, '驿站小哥张三', '逾期滞留测试'),
('YD40086004004', '13987654321', '王芳', 4, '韵达快递', 'B-02-05', 1, DATE_SUB(NOW(), INTERVAL 96 HOUR), DATE_SUB(NOW(), INTERVAL 24 HOUR), 2, '驿站小哥张三', '已取件'),
('STO50086005005', '13611112222', '赵强', 5, '申通快递', 'C-01-01', 0, DATE_SUB(NOW(), INTERVAL 6 HOUR), NULL, 2, '驿站小哥张三', '大件包裹'),
('JD60086006006', '13611112222', '赵强', 6, '京东物流', 'C-03-02', 0, DATE_SUB(NOW(), INTERVAL 50 HOUR), NULL, 2, '驿站小哥张三', '接近逾期'),
('JT70086007007', '13912345678', '李明', 7, '极兔速递', 'A-03-04', 1, DATE_SUB(NOW(), INTERVAL 120 HOUR), DATE_SUB(NOW(), INTERVAL 48 HOUR), 2, '驿站小哥张三', '历史已取'),
('EMS80086008008', '13900001111', '陈静', 8, '邮政EMS', 'D-01-01', 0, DATE_SUB(NOW(), INTERVAL 30 HOUR), NULL, 2, '驿站小哥张三', '文件类'),
('SF10086009009', '13900002222', '刘洋', 1, '顺丰速运', 'D-02-03', 0, DATE_SUB(NOW(), INTERVAL 100 HOUR), NULL, 2, '驿站小哥张三', '严重逾期'),
('ZTO20086010010', '13900003333', '周杰', 2, '中通快递', 'E-01-01', 0, NOW(), NULL, 2, '驿站小哥张三', '刚入库');

INSERT INTO operation_log (user_id, user_name, module, action, content, ip) VALUES
(2, '驿站小哥张三', '包裹管理', '包裹入库', '运单号 SF10086001001 入库成功，货架 A-01-03', '127.0.0.1'),
(2, '驿站小哥张三', '包裹管理', '包裹入库', '运单号 ZTO20086002002 入库成功，货架 A-02-01', '127.0.0.1'),
(1, '系统管理员', '系统管理', '用户登录', '管理员登录系统', '127.0.0.1');
