-- 交易记录表
-- 删除表（如果存在）
DROP TABLE IF EXISTS transaction;
-- 创建 transaction 表
CREATE TABLE transaction (
             id BIGINT AUTO_INCREMENT PRIMARY KEY, -- 主键，自增

             transaction_id VARCHAR(100) NOT NULL UNIQUE, -- 交易ID，唯一索引

             card_id VARCHAR(50) NOT NULL, -- 账户卡ID，普通索引

             amount DECIMAL(19,2) NOT NULL, -- 账户金额，不可为空

             operation_amount DECIMAL(19,2) NOT NULL, -- 本次操作金额，不可为空

             transaction_type VARCHAR(100) NOT NULL, -- 交易类型

             description VARCHAR(255), -- 描述，最大500字符

             target_account_type VARCHAR(100), -- 目标账户类型（银行卡/微信/支付宝）

             target_account_card_id VARCHAR(50) NOT NULL, -- 目标账户卡号

             target_account_name VARCHAR(100) NOT NULL, -- 目标账户人名称

             target_account_address VARCHAR(500), -- 目标账户开户行地址

             create_time TIMESTAMP NOT NULL, -- 创建时间

             update_time TIMESTAMP NOT NULL, -- 修改时间

             delete_flag TINYINT NOT NULL DEFAULT 0 -- 软删除标记：0=未删除，1=已删除
);
-- 创建索引：card_id 上的普通索引
CREATE INDEX index_cardId ON transaction(card_id);
-- 可选：为 transaction_id 创建显式唯一索引（虽然 UNIQUE 约束已自动创建）
CREATE UNIQUE INDEX uk_transaction_id ON transaction(transaction_id);

-- 交易类型表
-- 如果表已存在则删除（用于重新运行）
DROP TABLE IF EXISTS transaction_type_config;
-- 创建交易类型配置表
CREATE TABLE transaction_type_config (
             id BIGINT AUTO_INCREMENT PRIMARY KEY,   -- 主键，自增
             type_code VARCHAR(50) NOT NULL,         -- 交易类型编码，如 DEPOSIT
             direction VARCHAR(10) NOT NULL,         -- 资金方向：CREDIT（加钱/入账）或 DEBIT（减钱/出账）
             description VARCHAR(100),               -- 交易类型描述
             create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP -- 创建时间
);
-- 可选：为 type_code 创建显式唯一索引（虽然 UNIQUE 约束已自动创建）
CREATE UNIQUE INDEX uk_type_code ON transaction_type_config(type_code);
-- 插入交易类型数据
INSERT INTO transaction_type_config (type_code, direction, description) VALUES
            ('DEPOSIT', 'CREDIT', '现金存款'),
            ('WITHDRAWAL', 'DEBIT', '现金取款'),
            ('TRANSFER_IN', 'CREDIT', '转入汇款'),
            ('TRANSFER_OUT', 'DEBIT', '转出汇款'),
            ('SALARY', 'CREDIT', '工资收入'),
            ('PURCHASE', 'DEBIT', '消费支付'),
            ('FEE', 'DEBIT', '手续费扣除'),
            ('REFUND', 'CREDIT', '退款'),
            ('INTEREST', 'CREDIT', '利息收入');
