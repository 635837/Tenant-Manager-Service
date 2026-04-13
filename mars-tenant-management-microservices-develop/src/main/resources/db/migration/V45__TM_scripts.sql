DELETE FROM PROJECT_ROLE_ENDPOINT WHERE ENDPOINT_ID < 9999999999;
DELETE FROM MICROSERVICE_ENDPOINT WHERE ENDPOINT_ID < 9999999999;
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('1', '/mars/applicationdata/applications', 'POST', 'mars-applicationdata', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('2', '/mars/applicationdata/applications/{id}', 'GET', 'mars-applicationdata', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('3', '/mars/applicationdata/applications/{id}/consumers/{id}', 'DELETE', 'mars-applicationdata', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('4', '/mars/applicationdata/applications/externallinks/{id}', 'GET', 'mars-applicationdata', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('5', '/mars/applicationdata/applications/search', 'POST', 'mars-applicationdata', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('6', '/mars/applicationdata/applications/status', 'POST', 'mars-applicationdata', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('7', '/mars/applicationdata/matching', 'POST', 'mars-applicationdata', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('8', '/app/crm/caseloader', 'PUT', 'case-loader', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('9', '/app/crm/cases/external', 'PUT', 'case-loader', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('10', '/app/crm/case/{id}', 'GET', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('11', '/app/crm/case/authentication', 'POST', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('12', '/app/crm/case/consumers', 'POST', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('13', '/app/crm/casecorrespondence', 'POST', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('14', '/app/crm/caseloader/consumers', 'POST', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('15', '/app/crm/casemember', 'PUT', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('16', '/app/crm/casemember/{id}', 'GET', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('17', '/app/crm/cases', 'POST', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('18', '/app/crm/cases/%{id}/contacts/primary', 'GET', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('19', '/app/crm/cases/%{id}/members/active', 'GET', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('20', '/app/crm/cases/{id}/contacts', 'GET', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('21', '/app/crm/cases/{id}/contacts/primary', 'GET', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('22', '/app/crm/cases/{id}/familymembers', 'GET', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('23', '/app/crm/cases/{id}/members/active', 'GET', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('24', '/app/crm/cases/contacts/primary', 'PUT', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('25', '/app/crm/casesave', 'PUT', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('26', '/app/crm/consumer', 'PUT', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('27', '/app/crm/consumers/{id}', 'GET', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('28', '/app/crm/consumerstatus/{id}', 'GET', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('29', '/app/crm/correlation/consumer/{id}', 'GET', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('30', '/app/crm/integrations/external', 'POST', 'consumer', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('31', '/app/crm/contactrecord', 'PUT', 'mars-contact-record', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('32', '/app/crm/contactrecord/{id}', 'GET', 'mars-contact-record', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('33', '/app/crm/contactrecord/authentication', 'PUT', 'mars-contact-record', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('34', '/app/crm/contactrecord/comment', 'POST', 'mars-contact-record', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('35', '/app/crm/contactrecord/comments/{id}', 'GET', 'mars-contact-record', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('36', '/app/crm/contactrecord/contactreason', 'POST', 'mars-contact-record', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('37', '/app/crm/contactrecord/customers', 'POST', 'mars-contact-record', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('38', '/app/crm/contactrecordedithistory/{id}', 'GET', 'mars-contact-record', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('39', '/app/crm/correlation/contactrecord/{id}', 'GET', 'mars-contact-record', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('40', '/app/crm/external/contactrecord', 'PUT', 'mars-contact-record', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('41', '/mars/crm/link', 'PUT', 'mars-contact-record', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('42', '/mars/linkmanagement/links/{id}', 'GET', 'mars-contact-record', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('43', '/mars/crm/consumer/active/phones', 'POST', 'contacts', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('44', '/mars/crm/contact', 'PUT', 'contacts', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('45', '/mars/crm/contacts', 'PUT', 'contacts', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('46', '/mars/crm/contacts/consumer%{id}profile/{id}', 'GET', 'contacts', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('47', '/mars/crm/contacts/consumer/{id}', 'GET', 'contacts', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('48', '/mars/crm/contactsbyref', 'POST', 'contacts', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('49', '/statuses?module=OutboundCorrespondence', 'GET', 'correspondence-definition', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('50', '/statusreasons?module=OutboundCorrespondence', 'GET', 'correspondence-definition', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('51', '/channels/{id}', 'GET', 'correspondence-definition', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('52', '/correspondencesettings/{id}', 'GET', 'correspondence-definition', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('53', '/activecorrespondences/{id}', 'GET', 'correspondence-definition', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('54', '/activecorrespondences/{id}?allActive=false', 'GET', 'correspondence-definition', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('55', '/inboundCorrespondenceDefinition/correspondenceType/{id}', 'GET', 'correspondence-definition', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('56', '/inboundcorrespondencesettings/{id}', 'GET', 'correspondence-definition', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('57', '/activechannels/{id}', 'GET', 'correspondence-definition', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('58', '/correspondences', 'POST', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('59', '/correspondences/{id}', 'GET', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('60', '/correspondences/{id}/notes', 'GET', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('61', '/correspondences/{id}/notifications', 'POST', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('62', '/correspondences/{id}/statuses', 'POST', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('63', '/correspondences/note', 'POST', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('64', '/correspondences/ouboundcorrespondence', 'POST', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('65', '/notifications/{id}/letterdata', 'GET', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('66', '/notifications/{id}/letterdata', 'PATCH', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('67', '/app/crm/consumerStatus/{id}', 'GET', 'consumer','Get consumer status', '139376',now(),'139376',now());
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('68', '/mars/taskmanagement/assignedto/{id}/inprogress', 'GET', 'task-management','get in progress', '139376',now(),'139376',now());
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('69', '/mars/taskmanagement/notes/{id}', 'GET', 'task-management','Get task notes', '139376',now(),'139376',now());
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('70', '/notifications/{id}/statuses', 'POST', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('71', '/notifications/{id}/statuses', 'GET', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('72', '/searchcorrespondence', 'GET', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('73', '/unprocessednotifications?channel=Email', 'GET', 'correspondence-order', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('74', '/call/pop', 'POST', 'mars-cti', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('75', '/mars/cti/call/pop', 'POST', 'mars-cti', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('76', '/ecms/connectionpoint/sendevent', 'POST', 'ecms-bff-service', 'Operation to process events from Onbase', '252088', '2021-02-07 22:33:20', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('77', '/ecms/correspondence/inbound/document', 'PUT', 'ecms-bff-service', 'Operation to save InboundCorrespondence', '252088', '2021-02-07 22:33:20', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('78', '/ecms/correspondence/inbound/document', 'POST', 'ecms-bff-service', 'Operation to update InboundCorrespondence.', '252088', '2021-02-07 22:33:20', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('79', '/ecms/correspondence/inbound/document/{id}', 'GET', 'ecms-bff-service', 'Operation to retrieve InboundCorrespondence by document ID', '252088', '2021-02-07 22:33:20', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('80', '/ecms/correspondence/inbound/securedocument/path/{id}/{id}', 'GET', 'ecms-bff-service', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('81', '/ecms/correspondence/outbound/notification', 'PUT', 'ecms-bff-service', 'Operation to save outbound notification with its notification Id', '252088', '2021-02-07 22:33:20', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('82', '/ecms/correspondence/outbound/template', 'PUT', 'ecms-bff-service', 'Operation to save outbound correspondence template. It accepts a template as a file', '252088', '2021-02-07 22:33:20', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('83', '/ecms/document/contents/{id}', 'GET', 'ecms-bff-service', 'Operation to retrieve document contents by ID ', '252088', '2021-02-07 22:33:20', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('84', '/ecms/document/contents/notification/{id}', 'GET', 'ecms-bff-service', 'Operation to retrieve document contents by Notification ID ', '252088', '2021-02-07 22:33:20', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('85', '/ecms/document/search/correspondence', 'POST', 'ecms-bff-service', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('86', '/ecms/xxx/document/contents/{id}', 'GET', 'ecms-bff-service', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('87', '/mars/eb/eligibilities', 'POST', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('88', '/mars/eb/eligibilities/{id}', 'GET', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('89', '/mars/eb/eligibilities/{id}/segments', 'GET', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('90', '/mars/eb/eligibleplans', 'GET', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('91', '/mars/eb/eligibleplans/enroll', 'GET', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('92', '/mars/eb/enrollment', 'POST', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('93', '/mars/eb/enrollment/new', 'POST', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('94', '/mars/eb/enrollment/pendingoutofstateaddress', 'POST', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('95', '/mars/eb/enrollment/start', 'POST', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('96', '/mars/eb/enrollments', 'PUT', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('97', '/mars/eb/enrollments', 'POST', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('98', '/mars/eb/enrollments/{id}', 'GET', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('99', '/mars/eb/enrollments/{id}/benefitstatues', 'GET', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('100', '/mars/eb/enrollments/enrollmentcasemembers', 'POST', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('101', '/mars/eb/enrollments/status/disenroll_requested', 'GET', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('102', '/mars/eb/enrollments/status/selection_made', 'GET', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('103', '/mars/eb/enrollments/transfer', 'POST', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('104', '/mars/crm/link', 'PUT', 'mars-link-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('105', '/mars/crm/link', 'POST', 'mars-link-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('106', '/mars/crm/links/consumer%{id}ccase/{id}', 'GET', 'mars-link-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('107', '/mars/crm/links/inbound_correspondence/{id}', 'GET', 'mars-link-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('108', '/mars/crm/links/outbound_correspondence/{id}', 'GET', 'mars-link-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('109', '/mars/eb/plan/plan/{id}', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('110', '/mars/eb/plan/planfile', 'POST', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('111', '/mars/eb/plan/plannames', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('112', '/mars/eb/plan/plans', 'POST', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('113', '/mars/eb/plan/planupdate', 'POST', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('114', '/mars/eb/plan/statewide', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('115', '/mars/eb/provider', 'POST', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('116', '/mars/eb/provider/languages', 'POST', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('117', '/mars/eb/provider/plannames', 'POST', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('118', '/mars/eb/provider/providers', 'POST', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('119', '/mars/eb/provider/providertypes', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('120', '/mars/eb/provider/speciality', 'POST', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('121', '/mars/eb/region/cities/{id}', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('122', '/mars/eb/region/cities/zipcodes', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('123', '/mars/eb/region/counties', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('124', '/mars/eb/region/counties/{id}', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('125', '/mars/eb/region/geographicalinfo/{id}', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('126', '/mars/eb/region/programtype', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('127', '/mars/eb/region/programtype/{id}', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('128', '/mars/eb/region/regionfile', 'POST', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('129', '/mars/eb/region/servicedeliveryareas', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('130', '/mars/eb/region/serviceregioninfo/{id}', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('131', '/mars/eb/region/serviceregions', 'POST', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('132', '/mars/eb/region/states', 'POST', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('133', '/mars/eb/region/subprogramtype', 'POST', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('134', '/mars/eb/region/zipcodes', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('135', '/mars/eb/region/zipcodes/cities/acworth', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('136', '/mars/eb/region/zipcodes/cities/adrian', 'GET', 'plan-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('137', '/app/crm/search/caserecords', 'POST', 'mars-search', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('138', '/app/crm/search/contactrecords', 'POST', 'mars-search', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('139', '/app/crm/search/taskrecords', 'POST', 'mars-search', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('140', '/mars/crm/link', 'PUT', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('141', '/mars/servicerequest/bpm/{id}', 'GET', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('142', '/mars/servicerequest/external/save', 'PUT', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('143', '/mars/servicerequest/save', 'PUT', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('144', '/mars/taskmanagement/duedate', 'POST', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('145', '/mars/taskmanagement/externaltask', 'PUT', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('146', '/mars/taskmanagement/incomplete', 'PUT', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('147', '/mars/taskmanagement/inquiries/{id}/web', 'GET', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('148', '/mars/taskmanagement/inquiry', 'PUT', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('149', '/mars/taskmanagement/task', 'PUT', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('150', '/mars/taskmanagement/task/save', 'PUT', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('151', '/mars/taskmanagement/taskqueuefilter', 'PUT', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('152', '/mars/taskmanagement/taskqueuefilter/{id}', 'GET', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('153', '/mars/taskmanagement/taskqueuefilters', 'GET', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('154', '/mars/taskmanagement/tasks', 'POST', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('155', '/mars/taskmanagement/tasks/{id}', 'GET', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('156', '/mars/taskmanagement/tasks/undefined', 'GET', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('157', '/mars/taskmanagement/tasksearch', 'POST', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('158', '/mars/taskmanagement/tasksearch/user/{id}', 'GET', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('159', '/mars/taskmanagement/workqueue/tasks', 'POST', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('160', '/mars/tm/tasktype/project/{id}', 'GET', 'task-management', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('161', '/mars/cp/projects/{email}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('162', '/mars/cp/userrole/{email}/{projectId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('163', '/mars/cp/project/info/{projectId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('164', '/mars/cp/project/refresh/{projectId}/{roleId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('165', '/mars/tm/project/teamuserautocomplete', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('166', '/mars/tm/project/user/{staffId}/{projectId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('167', '/mars/tm/project/users', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('168', '/mars/tm/project/user/{userId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('169', '/mars/tm/project/tmuser', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('170', '/mars/tm/project/users/autocomplete', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('171', '/mars/tm/project/users/permissiongroup', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('172', '/mars/tm/project/teams/activeteams', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('173', '/mars/tm/project/users/userdetails/{projectId}', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('174', '/mars/tm/project/userinfo', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('175', '/mars/tm/project/activeusers', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('176', '/mars/tm/project/tenantmanager/user/{maxId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('177', '/mars/tm/project/holiday/holidaylist/{projectId}/{holidayYear}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('178', '/mars/tm/project/holiday/holidaylist/getpreviouscalendar/{projectId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('179', '/mars/tm/project/permission/{projectId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('180', '/mars/tm/project/viewPermission/{permissionGroupId}', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('181', '/mars/tm/project/permissiongroup/{projectId}', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('182', '/mars/tm/project/getPermissionDescription/{projectId}', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('183', '/mars/tm/common/activedirectory/{maxId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('184', '/mars/tm/businessunit/{projectId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('185', '/mars/tm/team/businessunits/{projectId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('186', '/mars/tm/teams/{projectId}/{businessUnitId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('187', '/mars/tm/business/activebusinessnames', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('188', '/mars/tm/business/activebusinessunitsandteams', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('189', '/mars/tm/teams/user/{userId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('190', '/mars/tm/businessdays/project/{projectId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('191', '/mars/tm/tasktemplateproject/{projectId}', 'GET', 'task-template', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('192', '/mars/tm/tasktemplate', 'GET', 'task-template', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('193', '/mars/tm/tasktemplate/fields', 'GET', 'task-template', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('194', '/mars/tm/tasktemplate/{taskTemplateId}', 'GET', 'task-template', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('195', '/mars/tm/tasktype/bytaskname', 'POST', 'task-template', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('196', '/mars/tm/tasktype/permissiongroup/{rolePermissionId}', 'GET', 'task-template', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('197', '/mars/tm/tasktype/link/refId/{externalRefId}/refType/{externalRefType}', 'GET', 'task-template', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('198', '/mars/tm/tasktype/{tasktypeId}', 'GET', 'task-template', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('199', '/mars/tm/tasktype/tasktemplate/{tasktypeId}', 'GET', 'task-template', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('200', '/mars/config/project/{projectId}/{roleId}', 'GET', 'tm-config', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('201', '/mars/config/project/refresh/{projectId}', 'GET', 'tm-config', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('202', '/mars/config/project/refresh/{projectId}/{roleId}', 'GET', 'tm-config', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('203', '/mars/config/project/delete/{projectId}', 'DELETE', 'tm-config', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('204', '/mars/config', 'POST', 'tm-config', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('205', '/mars/tm/project/user/details/{projectId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('206', '/mars/applicationdata/applications/{id}/consumers', 'POST', 'mars-applicationdata', 'Inital dump of all APIs', '252088', '2021-02-07 22:33:20', '252088', '2021-02-07 22:33:20');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('207', '/mars/eb/eligibilities', 'PUT', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-08 09:49:57', '252088', '2021-02-08 09:49:57');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('208', '/mars/eb/eligibilities/segments', 'POST', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-08 09:49:57', '252088', '2021-02-08 09:49:57');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('209', '/mars/eb/eligibilities/segments', 'PUT', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-08 09:49:57', '252088', '2021-02-08 09:49:57');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('210', '/mars/eb/eligibilities/costshare/{caseid}', 'GET', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-08 09:49:57', '252088', '2021-02-08 09:49:57');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('211', '/mars/eb/enrollment/addressevent', 'POST', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-08 09:49:57', '252088', '2021-02-08 09:49:57');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('212', '/mars/eb/enrollments/status/{status}', 'GET', 'enrollment', 'Inital dump of all APIs', '252088', '2021-02-08 09:49:57', '252088', '2021-02-08 09:49:57');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('213', '/ecms/document', 'PUT', 'ecms-bff-service', 'ecms-bff-service create document', '2068', '2021-02-10 20:03:49', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('214', '/ecms/documents', 'PUT', 'ecms-bff-service', 'ecms-bff-service create multiple documents', '2068', '2021-02-10 20:03:49', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('215', '/ecms/correspondence/inbound/unlink', 'POST', 'ecms-bff-service', 'Operation for partial update of a resource by deleting( unlinking) associated case and consumer', '2068', '2021-02-10 20:03:49', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('217', '/ecms/correspondence/inbound/secureDocument/path/{userId}/{id}', 'GET', 'ecms-bff-service', 'Operation to retrieve InboundCorrespondence secure document path by ID', '2068', '2021-02-10 20:03:49', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('218', '/ecms/document/{id}', 'GET', 'ecms-bff-service', 'Operation to retrieve document by ID ', '2068', '2021-02-10 20:03:49', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('219', '/ecms/onbase/barcode/{id}', 'GET', 'ecms-bff-service', 'Operation to read the 20 digit Barcode and give  Case and Consmumer Information', '2068', '2021-02-10 20:03:49', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('220', '/ecms/document/encoded', 'PUT', 'ecms-bff-service', 'Operation to process events from Onbase', '2068', '2021-02-10 20:03:49', '2068', '2021-02-10 20:03:49');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('221', '/mars/common/lookup?tableName=value', 'GET', 'mars-lookup', 'lookup APP', '2068', '2021-02-12 20:33:09', '2068', '2021-02-12 20:33:09');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('222', '/mars/tm/project/useractivity', 'POST', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-12 21:28:06', '252088', '2021-02-12 21:28:06');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('224', '/mars/tm/tasktype/project/{projectId}', 'GET', 'task-template', 'Inital dump of all APIs', '252088', '2021-02-12 21:36:18', '252088', '2021-02-12 21:36:18');
INSERT INTO MICROSERVICE_ENDPOINT VALUES ('225', '/mars/tm/businessdays/project/{projectId}', 'GET', 'tenant-manager', 'Inital dump of all APIs', '252088', '2021-02-12 21:41:25', '252088', '2021-02-12 21:41:25');

INSERT INTO ENUM_MICROSERVICE (`VALUE`, `DESCRIPTION`, `REPORT_LABEL`, `EFFECTIVE_START_DATE`, `CREATED_BY`, `CREATED_ON`, `UPDATED_BY`, `UPDATED_ON`)
SELECT 'mars-applicationdata', 'Application Data Services API', 'Application Data Services API', '2021-02-07', '320016', now(), '320016', now()
WHERE NOT EXISTS(SELECT * FROM ENUM_MICROSERVICE WHERE VALUE = 'mars-applicationdata');

UPDATE MICROSERVICE_ENDPOINT SET `MICROSERVICE_NAME` = 'mars-applicationdata' WHERE (`MICROSERVICE_NAME` = 'application-data-services');

DELETE FROM ENUM_MICROSERVICE WHERE (`VALUE` = 'application-data-services');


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
                  AND PRE.ENDPOINT_ID = ME.ENDPOINT_ID);

