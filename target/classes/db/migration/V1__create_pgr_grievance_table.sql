CREATE TABLE IF NOT EXISTS pgr_grievance (
    id UUID PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL,
    service_code VARCHAR(64) NOT NULL,
    service_request_id VARCHAR(128),
    description TEXT,
    account_id VARCHAR(64),
    application_status VARCHAR(32),
    source VARCHAR(64),
    additional_detail JSONB,
    created_date TIMESTAMP DEFAULT NOW(),
    last_modified_date TIMESTAMP DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS pgr_workflow (
    id UUID PRIMARY KEY,
    grievance_id UUID NOT NULL REFERENCES pgr_grievance(id) ON DELETE CASCADE,
    action VARCHAR(64) NOT NULL,
    assignes JSONB,               -- list of user ids
    comments TEXT,
    verification_documents JSONB, -- list of document objects
    created_date TIMESTAMP DEFAULT NOW(),
    last_modified_date TIMESTAMP DEFAULT NOW()
);
