-- Users
CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    phone           VARCHAR(20) NOT NULL UNIQUE,
    nickname        VARCHAR(64),
    avatar_url      VARCHAR(512),
    wechat_union_id VARCHAR(128) UNIQUE,
    alipay_user_id  VARCHAR(128) UNIQUE,
    created_at      TIMESTAMPTZ DEFAULT NOW(),
    updated_at      TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_users_phone ON users(phone);
CREATE INDEX idx_users_wechat_union_id ON users(wechat_union_id);
CREATE INDEX idx_users_alipay_user_id ON users(alipay_user_id);

-- Refresh tokens
CREATE TABLE refresh_tokens (
    id          BIGSERIAL PRIMARY KEY,
    token       VARCHAR(512) NOT NULL UNIQUE,
    user_id     BIGINT NOT NULL REFERENCES users(id),
    expires_at  TIMESTAMPTZ NOT NULL,
    revoked     BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);

-- Folders
CREATE TABLE folders (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    owner_id    BIGINT NOT NULL REFERENCES users(id),
    parent_id   BIGINT REFERENCES folders(id),
    sort_order  INT DEFAULT 0,
    is_deleted  BOOLEAN NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMPTZ DEFAULT NOW(),
    updated_at  TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_folders_owner_id ON folders(owner_id);
CREATE INDEX idx_folders_parent_id ON folders(parent_id);

-- Documents
CREATE TABLE documents (
    id                BIGSERIAL PRIMARY KEY,
    title             VARCHAR(255) NOT NULL,
    original_filename VARCHAR(512) NOT NULL,
    file_path         VARCHAR(1024) NOT NULL,
    mime_type         VARCHAR(128) NOT NULL,
    file_size         BIGINT,
    file_extension    VARCHAR(16),
    thumbnail_path    VARCHAR(1024),
    owner_id          BIGINT NOT NULL REFERENCES users(id),
    folder_id         BIGINT REFERENCES folders(id),
    is_deleted        BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at        TIMESTAMPTZ,
    tags              VARCHAR(500),
    description       VARCHAR(2000),
    created_at        TIMESTAMPTZ DEFAULT NOW(),
    updated_at        TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_documents_owner_id ON documents(owner_id);
CREATE INDEX idx_documents_folder_id ON documents(folder_id);
CREATE INDEX idx_documents_is_deleted ON documents(is_deleted);
CREATE INDEX idx_documents_created_at ON documents(created_at);
CREATE INDEX idx_documents_tags ON documents USING GIN(to_tsvector('simple', COALESCE(tags, '')));

-- Conversions
CREATE TABLE conversions (
    id                BIGSERIAL PRIMARY KEY,
    document_id       BIGINT NOT NULL REFERENCES documents(id),
    user_id           BIGINT NOT NULL REFERENCES users(id),
    source_format     VARCHAR(32) NOT NULL,
    target_format     VARCHAR(32) NOT NULL,
    status            VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    result_file_path  VARCHAR(1024),
    error_message     VARCHAR(2000),
    retry_count       INT DEFAULT 0,
    progress_percent  INT DEFAULT 0,
    created_at        TIMESTAMPTZ DEFAULT NOW(),
    updated_at        TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_conversions_user_id ON conversions(user_id);
CREATE INDEX idx_conversions_status ON conversions(status);

-- Share links
CREATE TABLE share_links (
    id              BIGSERIAL PRIMARY KEY,
    token           VARCHAR(64) NOT NULL UNIQUE,
    document_id     BIGINT NOT NULL REFERENCES documents(id),
    created_by      BIGINT NOT NULL REFERENCES users(id),
    permission      VARCHAR(16) NOT NULL DEFAULT 'VIEW',
    password        VARCHAR(128),
    expires_at      TIMESTAMPTZ,
    max_views       INT,
    view_count      INT DEFAULT 0,
    revoked         BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX idx_share_links_token ON share_links(token);
CREATE INDEX idx_share_links_document_id ON share_links(document_id);
