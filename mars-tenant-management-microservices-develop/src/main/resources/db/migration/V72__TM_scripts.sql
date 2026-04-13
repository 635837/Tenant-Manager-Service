DELETE FROM PROJECT_ROLE_ENDPOINT WHERE (`ENDPOINT_ID` = '200');
DELETE FROM PROJECT_ROLE_ENDPOINT WHERE (`ENDPOINT_ID` = '201');
DELETE FROM PROJECT_ROLE_ENDPOINT WHERE (`ENDPOINT_ID` = '202');
DELETE FROM PROJECT_ROLE_ENDPOINT WHERE (`ENDPOINT_ID` = '203');
DELETE FROM PROJECT_ROLE_ENDPOINT WHERE (`ENDPOINT_ID` = '204');

DELETE FROM MICROSERVICE_ENDPOINT WHERE (`MICROSERVICE_NAME` = 'tm-config');

DELETE FROM ENUM_MICROSERVICE WHERE (`VALUE` = 'tm-config');

DELETE FROM PROJECT_ROLE_ENDPOINT WHERE (`ENDPOINT_ID` = '225');
DELETE FROM MICROSERVICE_ENDPOINT WHERE (`ENDPOINT_ID`= '225' and `ENDPOINT`='/mars/tm/businessdays/project/{projectId}');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/alerts/update', 'POST', 'consumer', 'Update Alert Record', '142683', now(), '142683', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/alerts/update' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'consumer');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/eb/eligibilities/{id}/segments/v2', 'GET', 'enrollment', 'This endpoint is used to Get  other eligbility records by consumerIds', '245689', now(), '245689', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/eb/eligibilities/{id}/segments/v2' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'enrollment');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/config/project/{projectId}/{roleId}', 'GET', 'tenant-manager', 'get Config', '414578', now(), '414578', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/config/project/{projectId}/{roleId}' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'tenant-manager');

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
                  AND PRE.ENDPOINT_ID = ME.ENDPOINT_ID
        )
  AND ((ME.ENDPOINT = '/app/crm/alerts/update' AND ENDPOINT_TYPE = 'POST') OR (ME.ENDPOINT = '/mars/eb/eligibilities/{id}/segments/v2' AND ENDPOINT_TYPE = 'GET') OR (ME.ENDPOINT = '/mars/config/project/{projectId}/{roleId}' AND ENDPOINT_TYPE = 'GET'));


