ALTER TABLE invoices ADD COLUMN external_source VARCHAR(40);
ALTER TABLE invoices ADD COLUMN external_document_id VARCHAR(80);
CREATE UNIQUE INDEX ux_invoices_external_document
    ON invoices (company_id, external_source, external_document_id)
    WHERE external_source IS NOT NULL AND external_document_id IS NOT NULL;
