INSERT INTO ENUM_MICROSERVICE (VALUE,DESCRIPTION,REPORT_LABEL, EFFECTIVE_START_DATE,CREATED_BY,CREATED_ON,UPDATED_BY,UPDATED_ON)
SELECT 'alert', 'Alert API', 'Alert API',NOW(), 'CP-32485',NOW(), 'CP-32485',NOW()
WHERE NOT EXISTS(SELECT * FROM ENUM_MICROSERVICE WHERE VALUE = 'alert');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/fileupload', 'PUT', 'alert', 'This endpoint is to upload the alert records in an excel file', 'CP-32485', now(), 'CP-32485', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/fileupload' AND ENDPOINT_TYPE = 'PUT' AND MICROSERVICE_NAME = 'alert');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/filetransaction', 'POST', 'alert', 'This endpoint is to retrieve the alert file transactions', 'CP-32485', now(), 'CP-32485', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/filetransaction' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'alert');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/filedownload', 'POST', 'alert', 'This endpoint is to retrieve the alert records for file download', 'CP-32485', now(), 'CP-32485', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/filedownload' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'alert');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/records', 'POST', 'alert', 'This endpoint is to retrieve alert records', 'CP-32485', now(), 'CP-32485', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/records' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'alert');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/alerts', 'POST', 'alert', 'This endpoint is to manually update an alert record', 'CP-32485', now(), 'CP-32485', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/alerts' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'alert');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/alerts', 'PUT', 'alert', 'This endpoint is to manually add an alert record', 'CP-32485', now(), 'CP-32485', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/alerts' AND ENDPOINT_TYPE = 'PUT' AND MICROSERVICE_NAME = 'alert');

INSERT INTO PROJECT_ROLE_ENDPOINT (ENDPOINT_ID,
                                                           PROJECT_ROLE_ID,
                                                           ACCESS_IND,
                                                           CREATED_BY,
                                                           CREATED_ON,
                                                           UPDATED_BY,
                                                           UPDATED_ON)
SELECT
    ME.ENDPOINT_ID,
    PR.PROJECT_ROLE_ID,
    1 ACCESS_IND,
    '252088' CREATED_BY,
    NOW() CREATED_ON,
    '252088' UPDATED_BY,
    NOW() UPDATED_ON
FROM
    PROJECT_ROLE PR,
    MICROSERVICE_ENDPOINT ME
WHERE
    NOT EXISTS( SELECT
                    1
                FROM
                    PROJECT_ROLE_ENDPOINT PRE
                WHERE
                        PRE.PROJECT_ROLE_ID = PR.PROJECT_ROLE_ID
                  AND PRE.ENDPOINT_ID = ME.ENDPOINT_ID);