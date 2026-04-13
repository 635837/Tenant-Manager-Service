  -- Table structure for table `ENUM_MS`

  CREATE TABLE `ENUM_MICROSERVICE` (
  `VALUE` varchar(64) NOT NULL,
  `DESCRIPTION` varchar(256) DEFAULT NULL,
  `REPORT_LABEL` varchar(64) DEFAULT NULL,
  `SCOPE` varchar(128) DEFAULT NULL,
  `ORDER_BY_DEFAULT` decimal(10,0) DEFAULT NULL,
  `EFFECTIVE_START_DATE` DATE DEFAULT NULL,
  `EFFECTIVE_END_DATE` DATE DEFAULT NULL,
  `CREATED_BY` varchar(80) DEFAULT NULL,
  `CREATED_ON` datetime DEFAULT NULL,
  `UPDATED_BY` varchar(80) DEFAULT NULL,
  `UPDATED_ON` datetime DEFAULT NULL,
  PRIMARY KEY (`VALUE`)
);
  
INSERT INTO `ENUM_MICROSERVICE` VALUES ('application-data-services', 'Application Data Services API', 'Application Data Services API',NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('audit',                     'Audit API',                     'Audit API',                    NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('bpm',                       'BPM API',                       'BPM API',                      NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('case-loader',               'Case Loader API',               'Case Loader API',              NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('consumer',                  'Consumer API',                  'Consumer API',                 NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('contact-record',            'Contact Record API',            'Contact Record API',           NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('contacts',                  'Contacts API',                  'Contacts API',                 NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('correspondence-definition', 'Correspondence Definition API', 'Correspondence Definition API',NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('correspondence-order',      'Correspondence Order API',      'Correspondence Order API',     NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('cti',                       'CTI API',                       'CTI API',                      NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('ecms-bff-service',          'ECMS BFF Service API',          'ECMS BFF Service API',         NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('enrollment',                'Enrollment API',                'Enrollment API',               NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('event',                     'Event API',                     'Event API',                    NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('info-service',              'Info Service API',              'Info Service API',             NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('lookup',                    'Lookup API',                    'Lookup API',                   NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('plan-management',           'Plan Management API',           'Plan Management API',          NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('search',                    'Search API',                    'Search API',                   NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('secrets-manager',           'Secrets Manager API',           'Secrets Manager API',          NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('task-management',           'Task Management API',           'Task Management API',          NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('task-template',             'Task Template API',             'Task Template API',            NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('tenant-manager',            'Tenant Manager API',            'Tenant Manager API',           NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('tm-config',                 'TM Config API',                 'TM Config API',                NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_MICROSERVICE` VALUES ('message-browser',           'Message Browser API',           'Message Browser API',          NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());

  -- Table structure for table `ENUM_MS`

  CREATE TABLE `ENUM_ENDPOINT_TYPE` (
  `VALUE` varchar(64) NOT NULL,
  `DESCRIPTION` varchar(256) DEFAULT NULL,
  `REPORT_LABEL` varchar(64) DEFAULT NULL,
  `SCOPE` varchar(128) DEFAULT NULL,
  `ORDER_BY_DEFAULT` decimal(10,0) DEFAULT NULL,
  `EFFECTIVE_START_DATE` DATE DEFAULT NULL,
  `EFFECTIVE_END_DATE` DATE DEFAULT NULL,
  `CREATED_BY` varchar(80) DEFAULT NULL,
  `CREATED_ON` datetime DEFAULT NULL,
  `UPDATED_BY` varchar(80) DEFAULT NULL,
  `UPDATED_ON` datetime DEFAULT NULL,
  PRIMARY KEY (`VALUE`)
);

INSERT INTO `ENUM_ENDPOINT_TYPE` VALUES ('POST',   'POST - Create resource',        'POST - Create resource',       NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_ENDPOINT_TYPE` VALUES ('GET',    'GET - Retrieve resource',       'GET - Retrieve resource',      NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_ENDPOINT_TYPE` VALUES ('PUT',    'PUT - Update/Replace resource', 'PUT - Update/Replace resource',NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_ENDPOINT_TYPE` VALUES ('PATCH',  'PATCH - partial update',        'PATCH - partial update',       NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());
INSERT INTO `ENUM_ENDPOINT_TYPE` VALUES ('DELETE', 'DELETE - Delete resource',      'DELETE - Delete resource',     NULL,NULL,CURDATE(),NULL,'320016',CURDATE(),'320016',CURDATE());

CREATE TABLE `MICROSERVICE_ENDPOINT` (
  `ENDPOINT_ID` bigint(20) NOT NULL AUTO_INCREMENT,
  `ENDPOINT` varchar(255) NOT NULL,
  `ENDPOINT_TYPE` varchar(20) NOT NULL,
  `MICROSERVICE_NAME` varchar(64) NOT NULL,
  `DESCRIPTION` varchar(256) DEFAULT NULL,
  `CREATED_BY` varchar(80) DEFAULT NULL,
  `CREATED_ON` datetime DEFAULT NULL,
  `UPDATED_BY` varchar(80) DEFAULT NULL,
  `UPDATED_ON` datetime DEFAULT NULL,
  PRIMARY KEY (`ENDPOINT_ID`),
  CONSTRAINT `MICROSERVICE_NAME_FK_1`  FOREIGN KEY (`MICROSERVICE_NAME`) REFERENCES `ENUM_MICROSERVICE` (`VALUE`),
  CONSTRAINT `ENDPOINT_TYPE_FK_1` FOREIGN KEY (`ENDPOINT_TYPE`)     REFERENCES `ENUM_ENDPOINT_TYPE` (`VALUE`)
);

CREATE TABLE `PROJECT_ROLE_ENDPOINT` (
  `PROJECT_ROLE_ENDPOINT_ID` bigint(20) NOT NULL AUTO_INCREMENT,
  `ENDPOINT_ID` bigint(20) NOT NULL,
  `PROJECT_ROLE_ID` bigint(20) NOT NULL,
  `ACCESS_IND` tinyint(4) DEFAULT NULL,
  `CREATED_BY` varchar(80) DEFAULT NULL,
  `CREATED_ON` datetime DEFAULT NULL,
  `UPDATED_BY` varchar(80) DEFAULT NULL,
  `UPDATED_ON` datetime DEFAULT NULL,
  PRIMARY KEY (`PROJECT_ROLE_ENDPOINT_ID`),
  CONSTRAINT `ENDPOINT_FK_1`  FOREIGN KEY (`ENDPOINT_ID`) REFERENCES `MICROSERVICE_ENDPOINT` (`ENDPOINT_ID`),
  CONSTRAINT `PROJECT_ROLE_FK_1` FOREIGN KEY (`PROJECT_ROLE_ID`)     REFERENCES `PROJECT_ROLE` (`PROJECT_ROLE_ID`)
);