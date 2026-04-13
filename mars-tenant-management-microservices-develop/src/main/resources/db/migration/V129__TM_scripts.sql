INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/application/{applicationId}/consumers-health-coverage', 'POST', 'mars-applicationdata', 'This service saves application consumers health coverage', '316678', now(), '316678', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/application/{applicationId}/consumers-health-coverage' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'mars-applicationdata');

INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/applicationdata/application/{applicationId}/consumers-health-coverage', 'GET', 'mars-applicationdata', 'This service returns the details of consumers health coverage', '316678', now(), '316678', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/applicationdata/application/{applicationId}/consumers-health-coverage' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'mars-applicationdata');
