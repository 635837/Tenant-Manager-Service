ALTER TABLE `USER`
ADD CONSTRAINT `ck_app_name_and_project_id` CHECK (
    (`APPLICATION_TYPE` = 'Tenant Manager' AND `PROJECT_ID` IS NULL)
    OR (`APPLICATION_TYPE` = 'ConnectionPoint' AND `PROJECT_ID` IS NOT NULL)
);
