-- V5: Agregar tabla de metadatos de archivos
-- Fecha: 2026-02-16
-- Descripción: Tabla para almacenar información sobre archivos subidos (avatares, documentos, exports, etc.)

CREATE TABLE file_metadata (
    id UUID PRIMARY KEY,
    original_filename VARCHAR(500) NOT NULL,
    stored_filename VARCHAR(500) NOT NULL,
    content_type VARCHAR(100),
    file_size BIGINT,
    storage_location VARCHAR(20) NOT NULL CHECK (storage_location IN ('LOCAL', 'S3')),
    storage_path VARCHAR(1000) NOT NULL,
    s3_bucket VARCHAR(255),
    s3_region VARCHAR(50),
    uploaded_by UUID NOT NULL REFERENCES users(id),
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    public_access BOOLEAN NOT NULL DEFAULT FALSE,
    category VARCHAR(100),
    additional_metadata TEXT,
    md5_hash VARCHAR(32),
    expires_at TIMESTAMP,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP
);

-- Índices para mejorar performance
CREATE INDEX idx_file_metadata_uploaded_by ON file_metadata(uploaded_by) WHERE deleted = FALSE;
CREATE INDEX idx_file_metadata_category ON file_metadata(category) WHERE deleted = FALSE;
CREATE INDEX idx_file_metadata_storage_location ON file_metadata(storage_location) WHERE deleted = FALSE;
CREATE INDEX idx_file_metadata_expires_at ON file_metadata(expires_at) WHERE deleted = FALSE AND expires_at IS NOT NULL;
CREATE INDEX idx_file_metadata_deleted ON file_metadata(deleted);

COMMENT ON TABLE file_metadata IS 'Metadatos de archivos almacenados en el sistema (local o S3)';
COMMENT ON COLUMN file_metadata.original_filename IS 'Nombre original del archivo al momento de la carga';
COMMENT ON COLUMN file_metadata.stored_filename IS 'Nombre con el que se almacenó el archivo (UUID + extensión)';
COMMENT ON COLUMN file_metadata.storage_location IS 'Ubicación de almacenamiento: LOCAL (filesystem) o S3 (Amazon)';
COMMENT ON COLUMN file_metadata.storage_path IS 'Ruta del archivo en el storage (relativa para LOCAL, key para S3)';
COMMENT ON COLUMN file_metadata.category IS 'Categoría del archivo: avatar, document, export, attachment, etc.';
COMMENT ON COLUMN file_metadata.public_access IS 'Si TRUE, el archivo es accesible sin autenticación';
COMMENT ON COLUMN file_metadata.md5_hash IS 'Hash MD5 del archivo para validación de integridad';
COMMENT ON COLUMN file_metadata.expires_at IS 'Fecha de expiración para archivos temporales (NULL = permanente)';
COMMENT ON COLUMN file_metadata.deleted IS 'Soft delete: si TRUE, el archivo está marcado como eliminado';
