INSERT INTO `mars-tenant-manager`.MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/alert', 'PUT', 'consumer', 'This endpoint is to upload the list of the alerts', '408255', now(), '408255', now()
WHERE NOT EXISTS(SELECT * FROM `mars-tenant-manager`.MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/alert' AND ENDPOINT_TYPE = 'PUT' AND MICROSERVICE_NAME = 'consumer');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/alerthistory', 'GET', 'consumer', 'This endpoint returns the list of the alert file transaction', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/alerthistory' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'consumer');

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