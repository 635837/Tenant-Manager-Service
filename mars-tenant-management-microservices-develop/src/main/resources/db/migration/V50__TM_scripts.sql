CREATE TABLE APIGEE_ERROR_LOG (
                                    APIGEE_ERROR_LOG_ID BIGINT(20) NOT NULL AUTO_INCREMENT,
                                    USER_NAME VARCHAR(100) DEFAULT NULL,
                                    SERVICE_NAME VARCHAR(100) DEFAULT NULL,
                                    API_ENDPOINT VARCHAR(150) DEFAULT NULL,
                                    CACHE_FOUND TINYINT(1) DEFAULT FALSE,
                                    CREATED_BY VARCHAR(80) DEFAULT NULL,
                                    CREATED_ON DATETIME DEFAULT NULL,
                                    PRIMARY KEY (APIGEE_ERROR_LOG_ID)
);