INSERT INTO ENUM_MICROSERVICE (`VALUE`, `DESCRIPTION`, `REPORT_LABEL`, `EFFECTIVE_START_DATE`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT 'mars-community-outreach', 'mars-community-outreach Services API', 'mars-community-outreach Services API', now(), 'CP-38618', now(), 'CP-38618', now()
WHERE NOT EXISTS(SELECT * FROM ENUM_MICROSERVICE WHERE VALUE = 'mars-community-outreach');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookup', 'GET', 'mars-community-outreach', 'Get Enum Entries based on table name', 'CP-38618', now(), 'CP-38618', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookup' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-community-outreach');


INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/lookups', 'GET', 'mars-community-outreach', 'Get Enum Entries based on list of table name', 'CP-38618', now(), 'CP-38618', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/lookups' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-community-outreach');


INSERT INTO `mars-tenant-manager`.MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/communityoutreach/save', 'PUT', 'mars-community-outreach', 'Save Community outreach api', '142683', now(), '142683', now()
WHERE NOT EXISTS(SELECT * FROM `mars-tenant-manager`.MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/communityoutreach/save' AND ENDPOINT_TYPE = 'PUT' AND MICROSERVICE_NAME = 'mars-community-outreach');



INSERT INTO `mars-tenant-manager`.MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/app/crm/communityoutreach/search', 'POST', 'mars-community-outreach', 'Search Community outreach api', '142683', now(), '142683', now()
WHERE NOT EXISTS(SELECT * FROM `mars-tenant-manager`.MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/communityoutreach/search' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'mars-community-outreach');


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
