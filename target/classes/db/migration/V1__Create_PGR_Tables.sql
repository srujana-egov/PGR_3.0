-- Create PGR Service table
CREATE TABLE IF NOT EXISTS pgr_service (
    id VARCHAR(64) PRIMARY KEY,
    tenant_id VARCHAR(64) NOT NULL,
    service_code VARCHAR(64) NOT NULL,
    service_request_id VARCHAR(128),
    description VARCHAR(256),
    account_id VARCHAR(64),
    application_status VARCHAR(64),
    source VARCHAR(64),
    additional_detail JSONB,
    
    -- Citizen information
    citizen_id VARCHAR(64),
    citizen_name VARCHAR(256),
    citizen_mobile VARCHAR(20),
    citizen_email VARCHAR(256),
    
    -- Address information
    address_id VARCHAR(64),
    address_detail JSONB,
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    
    -- Audit fields
    created_by VARCHAR(64),
    last_modified_by VARCHAR(64),
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create PGR Workflow table
CREATE TABLE IF NOT EXISTS pgr_workflow (
    id VARCHAR(64) PRIMARY KEY,
    service_id VARCHAR(64) NOT NULL,
    action VARCHAR(64),
    assignes JSONB,
    comments VARCHAR(64),
    verification_documents JSONB,
    
    -- Audit fields
    created_by VARCHAR(64),
    last_modified_by VARCHAR(64),
    created_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_modified_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (service_id) REFERENCES pgr_service(id) ON DELETE CASCADE
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_pgr_service_tenant_id ON pgr_service(tenant_id);
CREATE INDEX IF NOT EXISTS idx_pgr_service_service_code ON pgr_service(service_code);
CREATE INDEX IF NOT EXISTS idx_pgr_service_service_request_id ON pgr_service(service_request_id);
CREATE INDEX IF NOT EXISTS idx_pgr_service_citizen_mobile ON pgr_service(citizen_mobile);
CREATE INDEX IF NOT EXISTS idx_pgr_service_application_status ON pgr_service(application_status);
CREATE INDEX IF NOT EXISTS idx_pgr_service_created_time ON pgr_service(created_time);

CREATE INDEX IF NOT EXISTS idx_pgr_workflow_service_id ON pgr_workflow(service_id);
CREATE INDEX IF NOT EXISTS idx_pgr_workflow_created_time ON pgr_workflow(created_time);

-- Create trigger to update last_modified_time
CREATE OR REPLACE FUNCTION update_last_modified_time()
RETURNS TRIGGER AS $$
BEGIN
    NEW.last_modified_time = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_pgr_service_last_modified_time
    BEFORE UPDATE ON pgr_service
    FOR EACH ROW
    EXECUTE FUNCTION update_last_modified_time();

CREATE TRIGGER update_pgr_workflow_last_modified_time
    BEFORE UPDATE ON pgr_workflow
    FOR EACH ROW
    EXECUTE FUNCTION update_last_modified_time();
