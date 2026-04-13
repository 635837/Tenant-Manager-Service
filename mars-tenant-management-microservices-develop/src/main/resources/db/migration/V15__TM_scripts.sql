
  CREATE TABLE  ENUM_TIME_ZONE (
   VALUE  varchar(64) NOT NULL,
   DESCRIPTION  varchar(256) DEFAULT NULL,
   REPORT_LABEL  varchar(64) DEFAULT NULL,
   SCOPE  varchar(64) DEFAULT NULL,
   ORDER_BY_DEFAULT  decimal(10,0) DEFAULT NULL,
   EFFECTIVE_START_DATE  datetime DEFAULT NULL,
   EFFECTIVE_END_DATE  datetime DEFAULT NULL,
   CREATED_BY  varchar(80) DEFAULT NULL,
   CREATED_ON  datetime DEFAULT NULL,
   UPDATED_BY  varchar(80) DEFAULT NULL,
   UPDATED_ON  datetime DEFAULT NULL,
   PRIMARY KEY ( VALUE )
);


ALTER TABLE PROJECT ADD COLUMN TIME_ZONE varchar(64) ;

ALTER TABLE PROJECT
ADD CONSTRAINT FK_Timezome
FOREIGN KEY (TIME_ZONE) REFERENCES ENUM_TIME_ZONE(VALUE);

INSERT INTO ENUM_TIME_ZONE VALUES 
('Atlantic','Puerto Rico, U.S. Virgin Islands','UTC-04:00','AST',null,now(),null,'202235',now(),null,null),
('Eastern','CT, DE, DC, GA, ME, MA, NH, NJ, NY, NC, OH, PA, RI, SC, VT, VA, WV; Parts of: FL, IN, KY, MI, TN','UTC-05:00','EST',null,now(),null,'202235',now(),null,null),
('Central','AL, AR, IL, IA, LA, MN, MS, MO, OK, WI; Parts of: FL, IN, KS, KY, MI, NE, ND, SD, TN, TX','UTC-06:00','CST',null,now(),null,'202235',now(),null,null),
('Mountain','CO, MT, NM, UT, WY; Parts of: AZ, ID, KS, NE, ND, OR, SD, TX','UTC-07:00','MST',null,now(),null,'202235',now(),null,null),
('Arizona','Arizona excluding Navajo Nation','UTC-07:00','MST',null,now(),null,'202235',now(),null,null),
('Pacific','CA, NV, WA; Parts of: ID, OR','UTC-08:00','PST',null,now(),null,'202235',now(),null,null),
('Alaska','Part of: Alaska','UTC-09:00','AKST',null,now(),null,'202235',now(),null,null),
('Hawaii-Aleutian','Part of: Alaska','UTC-10:00','HAST',null,now(),null,'202235',now(),null,null),
('Hawaii','Hawaii','UTC-10:00','HST',null,now(),null,'202235',now(),null,null),
('Samoa','American Samoa','UTC-11:00','SST',null,now(),null,'202235',now(),null,null),
('Chamorro','Guam, Northern Mariana Islands','UTC+10:00','ChST',null,now(),null,'202235',now(),null,null);




