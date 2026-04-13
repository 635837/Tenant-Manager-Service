INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/application/{applicationId}/link/case', 'POST', 'mars-applicationdata', 'This service returns the details about link between Application and Case', '384049', now(), '384049', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/application/{applicationId}/link/case' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'mars-applicationdata');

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
                  AND PRE.ENDPOINT_ID = ME.ENDPOINT_ID
                  )
   AND (ME.ENDPOINT = '/mars/applicationdata/application/{applicationId}/link/case' AND ENDPOINT_TYPE = 'POST');