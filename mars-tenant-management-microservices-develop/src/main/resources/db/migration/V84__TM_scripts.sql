INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/tm/project/role/delete', 'POST', 'tenant-manager', 'This endpoint is used to delete roles ', '414578', now(), '414578', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/tm/project/role/delete' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'tenant-manager');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/eb/plan/planCode/{planCode}', 'GET', 'plan-management', 'This endpoint is used to Get  plan codes', '249604', now(), '249604', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/eb/plan/planCode/{planCode}' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'plan-management');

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
    '414578' CREATED_BY,
    NOW() CREATED_ON,
    '414578' UPDATED_BY,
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