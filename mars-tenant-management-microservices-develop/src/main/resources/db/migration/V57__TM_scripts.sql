INSERT INTO MICROSERVICE_ENDPOINT (`ENDPOINT`, `ENDPOINT_TYPE`, `MICROSERVICE_NAME`, `DESCRIPTION`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT '/mars/taskmanagement/tasks/{taskId}/edithistory', 'GET', 'task-management', 'Returns specific task edit history', '320016', now(), '320016', now()
WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/mars/taskmanagement/tasks/{taskId}/edithistory' AND ENDPOINT_TYPE = 'GET' AND MICROSERVICE_NAME = 'task-management');

