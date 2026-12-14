-- PostgreSQL schema snapshot for the claims-management application.
-- This is a reference script, not a migration. It does not alter or delete
-- existing tables or data.

CREATE TABLE IF NOT EXISTS public.claims (
    id UUID NOT NULL,
    version BIGINT NOT NULL,
    customer_name VARCHAR(120) NOT NULL,
    customer_email VARCHAR(254) NOT NULL,
    customer_phone VARCHAR(40),
    policy_number VARCHAR(80) NOT NULL,
    incident_date DATE NOT NULL,
    incident_description VARCHAR(2000) NOT NULL,
    incident_location VARCHAR(200) NOT NULL,
    estimated_loss NUMERIC(14, 2) NOT NULL,
    approved_amount NUMERIC(14, 2),
    status VARCHAR(32) NOT NULL,
    assigned_to VARCHAR(120),
    additional_information VARCHAR(4000),
    assessment_notes VARCHAR(2000),
    submitted_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT claims_pkey PRIMARY KEY (id)
);

-- Check saved claims; replace the email with the customer email to search.
SELECT id, customer_name, customer_email, policy_number,
       incident_date, estimated_loss, status, submitted_at
FROM public.claims
ORDER BY submitted_at DESC;
