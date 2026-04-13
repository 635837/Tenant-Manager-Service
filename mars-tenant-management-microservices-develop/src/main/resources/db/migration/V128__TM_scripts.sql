ALTER TABLE STAFF ADD CONSTRAINT first_name_unique_if_email_null_constraint UNIQUE(`FIRST_NAME`, (IFNULL(`EMAIL`, -1)));
