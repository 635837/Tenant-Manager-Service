package com.mars.tenantmanager.util;

public class TenantManagerConstants {

	private TenantManagerConstants() {
		// private constructor to hide the implicit public one.
	}

	public static final String CONFIG_DELETE_ERROR = "Following objects are not deleted ";

	public static final String APPLICATION_TYPE_TM = "Tenant Manager";

	public static final String APPLICATION_TYPE_CP = "ConnectionPoint";

	public static final String SUCCESS = "success";

	public static final String FAIL = "fail";

	public static final String HEADER_ONELOGIN_JWT = "onelogin-jwt";

	public static final String PROJECT_SAVE_EVENT = "PROJECT_SAVE_EVENT";

	public static final String PROJECT_ID = "projectId";

	public static final String PROJECT_UPDATE_EVENT = "PROJECT_UPDATE_EVENT";

	public static final String TEAM_RECORD_EXISTED = "Team Name must be unique. Please enter a different Name.";

	public static final String RECORD_EXISTED = "An existing Project record already has the same Project Name, State and Program Name. Please enter different values for at least one of these fields.";

	public static final String INVALID_PROJECT_NAME = "Invalid Project name. Only A-Za-z0-9-_ are allowed";

	public static final String PROJECT_NAME = "Project-Name";

	public static final String STAFF_SAVE_EVENT = "STAFF_SAVE_EVENT";

	public static final String STAFF_UPDATE_EVENT = "STAFF_UPDATE_EVENT";

	public static final String PROJECT_ROLE_SAVE_EVENT = "PROJECT_ROLE_SAVE_EVENT";

	public static final String PROJECT_ROLE_UPDATE_EVENT = "PROJECT_ROLE_UPDATE_EVENT";

	public static final String STAFF_ACTIVE_STATUS = "ACTIVE";

	public static final String STAFF_INACTIVE_STATUS = "INACTIVE";

	public static final String HOLIDAY_ERROR = " - holiday/s already exists";

	public static final String BUSINESS_DAY_UPDATE_EVENT = "BUSINESS_DAY_UPDATE_EVENT";

	public static final String BUSINESS_DAY_SAVE_EVENT = "BUSINESS_DAY_SAVE_EVENT";

	/* User save and Update event */
	public static final String USER_SAVE_EVENT = "USER_SAVE_EVENT";

	public static final String USER_UPDATE_EVENT = "USER_UPDATE_EVENT";

	/* Staff Validation Code */
	public static final String STAFF_VALIDATION_CODE_1 = "TM_V_001";

	public static final String STAFF_VALIDATION_CODE_2 = "TM_V_002";

	public static final String STAFF_VALIDATION_CODE_5 = "TM_V_005";

	public static final String ROLE_VALIDATION_CODE_1 = "TM_R_V_001";

	/* AD Attributes */
	public static final String FIRST_NAME = "givenName";

	public static final String LAST_NAME = "sn";

	public static final String EMAIL = "mail";

	public static final String ACCOUNT_EXPIRY = "accountExpires";

	public static final String USER_ID = "sAMAccountName";

	public static final String ACCOUNT_EXPIRED = "account has been expired";

	public static final String ACCOUNT_NOT_EXPIRED = "account is active";

	public static final String SEARCH_BASE = "DC=MAXCORP,DC=MAXIMUS";

	public static final String SEARCH_FILTER_EXPRESSION = "(&(objectClass=user)(sAMAccountName={0}))";

	public static final String SEARCH_FILTER_EXPRESSION_BY_EMAIL = "(&(objectClass=user)(mail={0}))";

	public static final String USER_ACCOUNT_TYPE_SYSTEM = "System";

	public static final String USER_ACCOUNT_TYPE_INDIVIDUAL_MAXIMUS = "Individual - maximus";

	/* Search Keys */
	public static final String USER_MAX_ID = "maxId";

	public static final String USER_FIRSTNAME = "firstName";

	public static final String USER_LASTNAME = "lastName";

	public static final String USER_EMAIL = "email";

	public static final String USER_ACCOUNT_TYPE = "accountType";

	public static final String APPLICATION_TYPE = "applicationType";

	public static final String USER_STATUS = "userStatus";

	public static final String USERS = "usersList";

	/* dates dropdown */
	public static final String ENUM_DATES_DROPDOWN_THIS_MONTH = "This month";

	public static final String ENUM_DATES_DROPDOWN_LAST_MONTH = "Last month";

	public static final String ENUM_DATES_DROPDOWN_LAST2MONTHS = "Last 2 months";

	public static final String ENUM_DATES_DROPDOWN_LAST3MONTHS = "Last 3 months";

	public static final String ENUM_DATES_DROPDOWN_LAST6MONTHS = "Last 6 months";

	public static final String ENUM_DATES_DROPDOWN_LAST12MONTHS = "Last 12 months";

	public static final String ROLE_STATUS_ALL = "All";

	public static final String ROLE_STATUS_ACTIVE = "Active";

	public static final String ROLE_STATUS_INACTIVE = "Inactive";

	public static final String TRANSACTION_TYPE_SECTION = "section";

	public static final String TRANSACTION_TYPE_FIELD = "field";

	public static final String TRANSACTION_TYPE_FIELDV2 = "fieldv2";

	public static final String TRANSACTION_TYPE_GRID = "grid";

	public static final String TRANSACTION_TYPE_GRIDV2 = "gridv2";

	public static final String TRANSACTION_TYPE_PAGE = "page";

	public static final String TRANSACTION_TYPE_PAGEV2 = "pagev2";

	public static final String TRANSACTION_TYPE_TEMPLATE = "template";

	public static final String TRANSACTION_TYPE_COLUMN = "column";

	public static final String TRANSACTION_TYPE_GRID_COLUMN = "column";

	public static final String TRANSACTION_TYPE_GRID_COLUMNV2 = "columnv2";

	public static final String END_DATE = "endDate";

	public static final String BUSINESS_UNIT_STATUS_ACTIVE = "active";

	public static final String BUSINESS_UNIT_STATUS_FUTURE = "future";

	public static final String BUSINESS_UNIT_STATUS_INACTIVE = "inactive";

	public static final String BUSINESS_UNIT_SAVE_EVENT = "BUSINESS_UNIT_SAVE_EVENT";

	public static final String BUSINESS_UNIT_UPDATE_EVENT = "BUSINESS_UNIT_UPDATE_EVENT";

	public static final String TEAM_SAVE_EVENT = "TEAM_SAVE_EVENT";

	public static final String TEAM_UPDATE_EVENT = "TEAM_UPDATE_EVENT";

	public static final String TEAM_USER_SAVE_EVENT = "TEAM_USER_SAVE_EVENT";

	public static final String BUSINESS_RECORD_EXISTED = "Business Unit Name must be unique. Please enter a different Name";

	public static final String BUSINESS_UNIT_NOT_FOUND = "No business unit found";

	public static final String NOT_A_VALID_JSON = "Uploaded file is not a valid JSON";

	public static final String FILE_UPLOAD_SUCCESS = "Uploaded file successfully";

	public static final String FILE_PROJECT_ID_CHECK = "Project Id in uploaded file doesn't match with Project Id: ";

	public static final String FILE_EXTENSION_CHECK = "Uploaded file is not a Json file";

	public static final String FILE_EXTENSION_CSV_CHECK = "Uploaded file is not a csv file";

	public static final String TRANSACTION_ID_INVALID = "Unable to find transaction record for given transactionId";

	public static final String PROJECT_DOES_NOT_EXIST = "Project with given Project Id doesn't exist";

	public static final String DELETE_UI_CONFIGURATION_EVENT = "DELETE_UI_CONFIGURATION_EVENT";

	public static final String DEFAULT_PROJECT_NAME = "BLCRM";

	public static final String TEAM_USER_UPDATE_EVENT = "TEAM_USER_UPDATE_EVENT";

	public static final String X_B3_TRACEID = "x-b3-traceid";

	public static final String HEADER_AUTHORIZATION = "Authorization";

	public static final String AUDIT_ACTION_TYPE_CREATE = "CREATE";

	public static final String AUDIT_ACTION_TYPE_UPDATE = "UPDATE";

	public static final String AUDIT_EVENT_TYPE_USER_ROLE = "USER_ROLE";

	public static final String AUDIT_EVENT_USER_ROLE = "CP User Role Assignment";

	public static final String SECTION = "section";

	public static final String ERROR_CODE_DATABASE = "ERROR_CODE_DATABASE_EXCEPTION";

	public static final String PROJECT_ID_HEADER = "Project-Id";

	public static final String TIMEZONE = "Project-TimeZone";

	public static final String TRANSACTION_STATUS_FAILED = "Failed";

	public static final String TRANSACTION_STATUS_PARTIAL_SUCCESS = "Partial Success";

	public static final String TRANSACTION_STATUS_COMPLETED = "Completed";

	public static final String TRANSACTION_TYPE_UPLOAD = "UPLOAD";

	public static final String EXPORT_IMPORT_MODULE = "tenantmanager";

	public static final String EXPORT_IMPORT_PROJECT = "PROJECT";

	public static final String EXPORT_IMPORT_UI_CONFIG = "UICONFIG";

	public static final String EXPORT_IMPORT_ROLES = "roles";

	public static final String EXPORT_IMPORT_PERMISSIONS = "permissions";

	public static final String EXPORT_IMPORT_BU_DAYS = "businessDays";

	public static final String EXPORT_IMPORT_HOLIDAYS = "holidays";

	public static final String EXPORT_IMPORT_UI_CONFIG_TEMPLATES = "V2TEMPLATESUICONFIG";

	public static final String PROJECT = "project";

	public static final String EXPORT = "export";

	public static final String IMPORT = "import";

	public static final String TENANT_NOT_MATCHED = "Config not matched with your tenant";

	public static final String INTERNAL_REF_TYPE_BU = "BUSINESS_UNIT";

	public static final String EXTERNAL_REF_TYPE_TASK_TYPE = "TASK_TYPE";

}
