INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/ivr/calldata/{id}', 'GET', 'mars-contact-record', 'ivr call data', 'CP-39972', now(), 'CP-39972', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/ivr/calldata/{id}' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-contact-record');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'alert', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'alert');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'assessment', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'assessment');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'audit', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'audit');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'bpm', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'bpm');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'case-loader', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'case-loader');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'consumer', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'consumer');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'consumer-v2', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'consumer-v2');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'contacts', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'contacts');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'correspondence-definition', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'correspondence-definition');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'correspondence-order', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'correspondence-order');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'ecms-bff-service', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'ecms-bff-service');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'enrollment', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'enrollment');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'info-service', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'info-service');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'mars-applicationdata', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-applicationdata');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'mars-community-outreach', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-community-outreach');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'mars-contact-record', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-contact-record');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'mars-cti', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-cti');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'mars-event', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-event');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'mars-link-management', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-link-management');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'mars-lookup', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-lookup');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'mars-search', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-search');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'message-browser', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'message-browser');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'missing-info', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'missing-info');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'plan-management', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'plan-management');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'secrets-manager', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'secrets-manager');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'task-management', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'task-management');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup?tableName=value', 'GET', 'task-template', 'API to get enum values using lookup library', '384053', now(), '384053', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup?tableName=value' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'task-template');
