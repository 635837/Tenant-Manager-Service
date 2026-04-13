INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/definitions/channels/{mmsCode}', 'GET', 'correspondence-definition', 'get channels for mms code', '316678', now(), '316678', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/definitions/channels/{mmsCode}' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'correspondence-definition');
