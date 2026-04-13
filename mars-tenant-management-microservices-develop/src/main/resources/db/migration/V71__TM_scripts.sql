INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/applications/{applicationId}/consumers-eligibility', 'POST', 'mars-applicationdata', 'This service returns the details about consumer eligibility', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/applications/{applicationId}/consumers-eligibility' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'mars-applicationdata');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/applications/{applicationId}/recipients', 'POST', 'mars-applicationdata', 'This service returns the details about consumer recipients', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/applications/{applicationId}/recipients' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'mars-applicationdata');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/linkSearch/{id}', 'POST', 'mars-applicationdata', 'This service returns the details about applicationlink search', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/linkSearch/{id}' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'mars-applicationdata');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/bpm/{id}', 'GET', 'mars-applicationdata', 'This service returns the details about bpm instance', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/bpm/{id}' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-applicationdata');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/applications/{applicationId}/links', 'GET', 'mars-applicationdata', 'This service returns the details about links details', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/applications/{applicationId}/links' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-applicationdata');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/matching', 'POST', 'mars-applicationdata', 'This service returns the details about application matching', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/matching' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'mars-applicationdata');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/applications/{applicationId}/missing-information', 'POST', 'mars-applicationdata', 'This service returns the details about application missing informations', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/applications/{applicationId}/missing-information' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'mars-applicationdata');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/applications/missing-information/{applicationId}', 'GET', 'mars-applicationdata', 'This service returns the details about missing informations for the given application id', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/applications/missing-information/{applicationId}' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-applicationdata');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/applications/missing-information/{missingInformationId}', 'PUT', 'mars-applicationdata', 'This service returns the details about update missing infos', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/applications/missing-information/{missingInformationId}' AND ENDPOINT_TYPE = 'PUT' AND MICROSERVICE_NAME = 'mars-applicationdata');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/inbound', 'POST', 'mars-applicationdata', 'This service returns the details about inbound correspondence creation for application', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/inbound' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'mars-applicationdata');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/applications/summary', 'GET', 'mars-applicationdata', 'This service returns the details about application summary', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/applications/summary' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-applicationdata');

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
    '245689' CREATED_BY,
    NOW() CREATED_ON,
    '245689' UPDATED_BY,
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
                  );


INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/eb/otherEnrollmentSegments', 'GET', 'enrollment', 'This endpoint is used to get  other Enrollment records by consumer ID or enrollment ID or segmentTypeCd', '245689', now(), '245689', now()
    WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/eb/otherEnrollmentSegments' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'enrollment');
INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/eb/plan/plans/v1', 'POST', 'plan-management', 'This endpoint is used to get  plan details', '245689', now(), '245689', now()
    WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/eb/plan/plans/v1' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'plan-management');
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
    '245689' CREATED_BY,
    NOW() CREATED_ON,
    '245689' UPDATED_BY,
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
  AND ((ME.ENDPOINT = '/mars/eb/otherEnrollmentSegments' AND ENDPOINT_TYPE = 'GET') OR (ME.ENDPOINT = '/mars/eb/plan/plans/v1' AND ENDPOINT_TYPE = 'POST'));