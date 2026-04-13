INSERT INTO MICROSERVICE_ENDPOINT (ENDPOINT, ENDPOINT_TYPE, MICROSERVICE_NAME, DESCRIPTION, CREATED_BY, CREATED_ON, UPDATED_BY, UPDATED_ON)
SELECT '/app/crm/uploadcampaignfile', 'POST', 'correspondence-order', 'endpoint to upload blast campaign excel file', 'CP-58102', now(), 'CP-58102', now()
    WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/app/crm/uploadcampaignfile' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'correspondence-order');

INSERT INTO MICROSERVICE_ENDPOINT (ENDPOINT, ENDPOINT_TYPE, MICROSERVICE_NAME, DESCRIPTION, CREATED_BY, CREATED_ON, UPDATED_BY, UPDATED_ON)
SELECT '/crm/filetransactions', 'POST', 'correspondence-order', 'Retrieve file transactions of the file', 'FHK-19146', now(), 'FHK-19146', now()
    WHERE NOT EXISTS(SELECT * FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT = '/crm/filetransactions' AND ENDPOINT_TYPE = 'POST' AND MICROSERVICE_NAME = 'correspondence-order');
