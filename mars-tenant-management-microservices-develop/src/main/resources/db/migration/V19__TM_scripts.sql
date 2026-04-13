UPDATE PROJECT SET TIME_ZONE = null where  TIME_ZONE='Alaska';
UPDATE PROJECT SET TIME_ZONE = null where  TIME_ZONE='Arizona';
UPDATE PROJECT SET TIME_ZONE = null where  TIME_ZONE='Atlantic';
UPDATE PROJECT SET TIME_ZONE = null where  TIME_ZONE='Central';
UPDATE PROJECT SET TIME_ZONE = null where  TIME_ZONE='Chamorro';
UPDATE PROJECT SET TIME_ZONE = null where  TIME_ZONE='Eastern';
UPDATE PROJECT SET TIME_ZONE = null where  TIME_ZONE='Hawaii';
UPDATE PROJECT SET TIME_ZONE = null where  TIME_ZONE='Hawaii-Aleutian';
UPDATE PROJECT SET TIME_ZONE = null where  TIME_ZONE='Mountain';
UPDATE PROJECT SET TIME_ZONE = null where  TIME_ZONE='Pacific';
UPDATE PROJECT SET TIME_ZONE = null where  TIME_ZONE='Samoa';


UPDATE ENUM_TIME_ZONE SET 
    VALUE = 'America/Anchorage',
    REPORT_LABEL = 'Alaska'
WHERE VALUE = 'Alaska';
    
UPDATE ENUM_TIME_ZONE SET 
    VALUE = 'America/Phoenix',
    REPORT_LABEL = 'Arizona'
WHERE VALUE = 'Arizona';

UPDATE ENUM_TIME_ZONE SET 
    VALUE = 'America/Puerto_Rico',
    REPORT_LABEL = 'Atlantic'
WHERE VALUE = 'Atlantic';

UPDATE ENUM_TIME_ZONE SET 
    VALUE = 'America/Chicago',
    REPORT_LABEL = 'Central'
WHERE VALUE = 'Central';

UPDATE ENUM_TIME_ZONE SET 
    VALUE = 'Pacific/Guam',
    REPORT_LABEL = 'Chamorro'
WHERE VALUE = 'Chamorro';

UPDATE ENUM_TIME_ZONE SET 
    VALUE = 'America/New_York',
    REPORT_LABEL = 'Eastern'
WHERE VALUE = 'Eastern';

UPDATE ENUM_TIME_ZONE SET 
    VALUE = 'Pacific/Honolulu',
    REPORT_LABEL = 'Hawaii'
WHERE VALUE = 'Hawaii';

UPDATE ENUM_TIME_ZONE SET 
    VALUE = 'America/Adak',
    REPORT_LABEL = 'Hawaii-Aleutian'
WHERE VALUE = 'Hawaii-Aleutian';

UPDATE ENUM_TIME_ZONE SET 
    VALUE = 'America/Denver',
    REPORT_LABEL = 'Mountain'
WHERE VALUE = 'Mountain';

UPDATE ENUM_TIME_ZONE SET 
    VALUE = 'America/Los_Angeles',
    REPORT_LABEL = 'Pacific'
WHERE VALUE = 'Pacific';

UPDATE ENUM_TIME_ZONE SET 
    VALUE = 'Pacific/Pago_Pago',
    REPORT_LABEL = 'Samoa'
WHERE VALUE = 'Samoa';
