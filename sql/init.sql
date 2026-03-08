-- ============================================
-- 毕业生闲置物品循环交易平台 - 数据库初始化脚本
-- ============================================

CREATE DATABASE IF NOT EXISTS graduate_secondhand
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE graduate_secondhand;

SET NAMES utf8mb4;
SET CHARACTER_SET_CLIENT = utf8mb4;
SET CHARACTER_SET_RESULTS = utf8mb4;
SET CHARACTER_SET_CONNECTION = utf8mb4;

-- 删除已有表（按依赖倒序）
DROP TABLE IF EXISTS trade_history;
DROP TABLE IF EXISTS review;
DROP TABLE IF EXISTS favorite;
DROP TABLE IF EXISTS `order`;
DROP TABLE IF EXISTS item_image;
DROP TABLE IF EXISTS item;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS announcement;
DROP TABLE IF EXISTS user;

-- ========== 用户表 ==========
CREATE TABLE user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
  password VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
  nickname VARCHAR(50) COMMENT '昵称',
  avatar VARCHAR(255) DEFAULT '/default-avatar.png' COMMENT '头像URL',
  phone VARCHAR(20) COMMENT '手机号',
  email VARCHAR(100) COMMENT '邮箱',
  student_id VARCHAR(30) COMMENT '学号',
  school VARCHAR(100) COMMENT '学校',
  role TINYINT NOT NULL DEFAULT 0 COMMENT '角色: 0=普通用户, 1=管理员',
  credit_score DECIMAL(3,1) NOT NULL DEFAULT 5.0 COMMENT '信用评分(1-5)',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0=禁用, 1=正常',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_username (username),
  INDEX idx_student_id (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ========== 分类表 ==========
CREATE TABLE category (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
  name VARCHAR(50) NOT NULL COMMENT '分类名称',
  icon VARCHAR(100) COMMENT '分类图标',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_sort (sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品分类表';

-- ========== 物品表 ==========
CREATE TABLE item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '物品ID',
  title VARCHAR(100) NOT NULL COMMENT '物品标题',
  description TEXT COMMENT '物品描述',
  price DECIMAL(10,2) NOT NULL COMMENT '价格',
  original_price DECIMAL(10,2) COMMENT '原价',
  category_id BIGINT NOT NULL COMMENT '分类ID',
  seller_id BIGINT NOT NULL COMMENT '卖家用户ID',
  quality TINYINT NOT NULL DEFAULT 8 COMMENT '成色(1-10)',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0=待审核, 1=在售, 2=已售出, 3=已下架, 4=审核不通过',
  reject_reason VARCHAR(255) COMMENT '审核不通过原因',
  view_count INT NOT NULL DEFAULT 0 COMMENT '浏览量',
  trade_count INT NOT NULL DEFAULT 0 COMMENT '转手次数(循环特色)',
  campus_area VARCHAR(100) COMMENT '校区/区域',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_category (category_id),
  INDEX idx_seller (seller_id),
  INDEX idx_status (status),
  INDEX idx_created (created_at DESC),
  FOREIGN KEY (category_id) REFERENCES category(id),
  FOREIGN KEY (seller_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品表';

-- ========== 物品图片表 ==========
CREATE TABLE item_image (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '图片ID',
  item_id BIGINT NOT NULL COMMENT '物品ID',
  image_url VARCHAR(255) NOT NULL COMMENT '图片URL',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
  FOREIGN KEY (item_id) REFERENCES item(id) ON DELETE CASCADE,
  INDEX idx_item (item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物品图片表';

-- ========== 订单表 ==========
CREATE TABLE `order` (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
  order_no VARCHAR(32) NOT NULL UNIQUE COMMENT '订单编号',
  item_id BIGINT NOT NULL COMMENT '物品ID',
  buyer_id BIGINT NOT NULL COMMENT '买家ID',
  seller_id BIGINT NOT NULL COMMENT '卖家ID',
  price DECIMAL(10,2) NOT NULL COMMENT '成交价格',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '状态: 0=待支付, 1=已支付/待发货, 2=已发货, 3=已完成, 4=已取消, 5=退款中, 6=已退款',
  pay_time DATETIME COMMENT '支付时间',
  ship_time DATETIME COMMENT '发货时间',
  finish_time DATETIME COMMENT '完成时间',
  cancel_time DATETIME COMMENT '取消时间',
  cancel_reason VARCHAR(255) COMMENT '取消原因',
  remark VARCHAR(255) COMMENT '订单备注',
  address VARCHAR(255) COMMENT '收货地址',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_buyer (buyer_id),
  INDEX idx_seller (seller_id),
  INDEX idx_item (item_id),
  INDEX idx_status (status),
  INDEX idx_order_no (order_no),
  FOREIGN KEY (item_id) REFERENCES item(id),
  FOREIGN KEY (buyer_id) REFERENCES user(id),
  FOREIGN KEY (seller_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- ========== 收藏表 ==========
CREATE TABLE favorite (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '收藏ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  item_id BIGINT NOT NULL COMMENT '物品ID',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY uk_user_item (user_id, item_id),
  FOREIGN KEY (user_id) REFERENCES user(id),
  FOREIGN KEY (item_id) REFERENCES item(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- ========== 评价表 ==========
CREATE TABLE review (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '评价ID',
  order_id BIGINT NOT NULL COMMENT '订单ID',
  reviewer_id BIGINT NOT NULL COMMENT '评价人ID',
  target_id BIGINT NOT NULL COMMENT '被评价人ID',
  rating TINYINT NOT NULL COMMENT '评分(1-5)',
  content VARCHAR(500) COMMENT '评价内容',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY uk_order_reviewer (order_id, reviewer_id),
  INDEX idx_target (target_id),
  FOREIGN KEY (order_id) REFERENCES `order`(id),
  FOREIGN KEY (reviewer_id) REFERENCES user(id),
  FOREIGN KEY (target_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='信用评价表';

-- ========== 交易历史表(循环特色) ==========
CREATE TABLE trade_history (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
  item_id BIGINT NOT NULL COMMENT '物品ID',
  order_id BIGINT COMMENT '关联订单ID',
  from_user_id BIGINT COMMENT '转出方(首次发布为NULL)',
  to_user_id BIGINT NOT NULL COMMENT '接收方',
  price DECIMAL(10,2) COMMENT '成交价格',
  trade_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '交易时间',
  trade_round INT NOT NULL DEFAULT 1 COMMENT '第几手交易',
  INDEX idx_item (item_id),
  FOREIGN KEY (item_id) REFERENCES item(id),
  FOREIGN KEY (order_id) REFERENCES `order`(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交易历史表(物品流转链)';

-- ========== 公告表 ==========
CREATE TABLE announcement (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '公告ID',
  title VARCHAR(100) NOT NULL COMMENT '公告标题',
  content TEXT NOT NULL COMMENT '公告内容',
  type TINYINT NOT NULL DEFAULT 0 COMMENT '类型: 0=系统公告, 1=活动通知, 2=规则说明',
  is_top TINYINT NOT NULL DEFAULT 0 COMMENT '是否置顶: 0=否, 1=是',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态: 0=下架, 1=发布',
  publisher_id BIGINT COMMENT '发布者ID',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  INDEX idx_status (status),
  INDEX idx_top_created (is_top DESC, created_at DESC),
  FOREIGN KEY (publisher_id) REFERENCES user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';
