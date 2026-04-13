CREATE TABLE `PROJECT_CONFIGURATIONS` (
                                          `PROJECT_CONFIGURATION_ID` bigint(20) NOT NULL AUTO_INCREMENT,
                                          `PROJECT_ID` bigint(20) NOT NULL,
                                          `ROLE_ID` bigint(20) NOT NULL,
                                          `DESCRIPTION` varchar(256) DEFAULT NULL,
                                          `CONFIGURATION` json NOT NULL,
                                          `CREATED_BY` varchar(80) DEFAULT NULL,
                                          `CREATED_ON` datetime DEFAULT NULL,
                                          `UPDATED_BY` varchar(80) DEFAULT NULL,
                                          `UPDATED_ON` datetime DEFAULT NULL,
                                          PRIMARY KEY (`PROJECT_CONFIGURATION_ID`)
);


ALTER TABLE FIELDS ADD COLUMN REQUIRED_IF_VALUE_ENTERED tinyint(20) DEFAULT NULL;
ALTER TABLE FIELDS ADD COLUMN DEPENDENT_FIELDS json DEFAULT NULL;
