-- 创建数据库
CREATE DATABASE emailai;

-- 连接到数据库
\c emailai;

-- 邮箱账号表（由 JPA 自动创建，这里仅作参考）
-- CREATE TABLE email_accounts (
--     id BIGSERIAL PRIMARY KEY,
--     email VARCHAR(255) NOT NULL UNIQUE,
--     auth_code VARCHAR(255) NOT NULL,
--     imap_host VARCHAR(255),
--     imap_port INTEGER,
--     smtp_host VARCHAR(255),
--     smtp_port INTEGER,
--     last_sync_time TIMESTAMP,
--     created_at TIMESTAMP NOT NULL,
--     updated_at TIMESTAMP NOT NULL
-- );

-- 邮件表（由 JPA 自动创建，这里仅作参考）
-- CREATE TABLE emails (
--     id BIGSERIAL PRIMARY KEY,
--     message_id VARCHAR(255) UNIQUE,
--     account_id BIGINT NOT NULL REFERENCES email_accounts(id) ON DELETE CASCADE,
--     subject VARCHAR(500) NOT NULL,
--     from_address VARCHAR(255),
--     to_address VARCHAR(255),
--     content TEXT,
--     received_date TIMESTAMP,
--     is_read BOOLEAN DEFAULT FALSE,
--     has_attachments BOOLEAN DEFAULT FALSE,
--     ai_summary TEXT,
--     ai_tasks TEXT,
--     ai_sentiment VARCHAR(50),
--     ai_suggested_reply TEXT,
--     ai_processed BOOLEAN DEFAULT FALSE,
--     created_at TIMESTAMP NOT NULL
-- );

-- 创建索引以提升查询性能
CREATE INDEX IF NOT EXISTS idx_emails_account_id ON emails(account_id);
CREATE INDEX IF NOT EXISTS idx_emails_received_date ON emails(received_date DESC);
CREATE INDEX IF NOT EXISTS idx_emails_is_read ON emails(is_read);
CREATE INDEX IF NOT EXISTS idx_emails_ai_processed ON emails(ai_processed);
CREATE INDEX IF NOT EXISTS idx_emails_message_id ON emails(message_id);
