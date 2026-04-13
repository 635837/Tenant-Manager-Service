INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT 'app/crm/ivr/authconsumerdata/{contactRecordId}', 'GET', 'mars-contact-record', 'IVR Contact Record Service', 'CP-42937', now(), 'CP-42937', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = 'app/crm/ivr/authconsumerdata/{contactRecordId}' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-contact-record');

