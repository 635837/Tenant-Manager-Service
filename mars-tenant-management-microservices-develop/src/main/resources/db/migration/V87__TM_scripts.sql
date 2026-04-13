INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/tm/export/usertemplate', 'GET', 'tenant-manager', 'User import using template', '139376', now(), '139376', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/tm/export/usertemplate' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'tenant-manager');


INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/tm/transactions', 'POST', 'tenant-manager', 'Transaction list', '139376', now(), '139376', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/tm/transactions' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'tenant-manager');


INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/tm/transactionId', 'POST', 'tenant-manager', 'Generate trasnaction id', '139376', now(), '139376', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/tm/transactionId' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'tenant-manager');


INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/tm/import/userlist', 'POST', 'tenant-manager', 'Generate trasnaction id', '139376', now(), '139376', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/tm/import/userlist' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'tenant-manager');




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
    '139376' CREATED_BY,
    NOW() CREATED_ON,
    '139376' UPDATED_BY,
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