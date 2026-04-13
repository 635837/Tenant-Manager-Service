INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/databases', 'GET', 'mars-lookup', 'Get database list', 'CP-26843', now(), 'CP-26843', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/databases' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-lookup');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/common/lookup/tables?dataBase=value1&bservice=value2', 'GET', 'mars-lookup', 'Get tables', 'CP-26843', now(), 'CP-26843', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/common/lookup/tables?dataBase=value1&bservice=value2' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-lookup');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/common/lookup?tableName=value1&bservice=value2', 'GET', 'mars-lookup', 'Get enum list', 'CP-26843', now(), 'CP-26843', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/common/lookup?tableName=value1&bservice=value2' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-lookup');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/cache/evictAllTenantCaches', 'GET', 'mars-lookup', 'Evict enum caches', 'CP-26843', now(), 'CP-26843', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/cache/evictAllTenantCaches' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-lookup');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/common/lookup/enum?bservice=value', 'POST', 'mars-lookup', 'Save enum', 'CP-26843', now(), 'CP-26843', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/common/lookup/enum?bservice=value' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'mars-lookup');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/common/lookup/enum?bservice=value', 'POST', 'contacts', 'Get database list', 'CP-26843', now(), 'CP-26843', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/common/lookup/enum?bservice=value' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'contacts');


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
