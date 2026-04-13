package com.mars.tenantmanager.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

import com.maximus.mars.crm.multitenant.model.Auditable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "USER_HISTORY")
public class UserHistory extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = -3343407417717176812L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "USER_TRANSACTION_ID")
	private Long userTransactionId;

	@Column(name = "USER_ACCOUNT_TYPE")
	private String accountType;

	@Column(name = "STAFF_ID")
	private Long staffId;

	@Column(name = "FIRST_NAME")
	private String firstName;

	@Column(name = "LAST_NAME")
	private String lastName;

	@Column(name = "MIDDLE_NAME")
	private String middleName;

	@Column(name = "IS_MAXIMUS_INTERNAL_EMPLOYEE")
	private String isMaximusInternalEmployee;

	@Column(name = "EMAIL")
	private String email;

	@Column(name = "START_DATE")
	private LocalDate startDate;

	@Column(name = "END_DATE")
	private LocalDate endDate;

	@Column(name = "MAXIMUS_ID")
	private String maxId;

	@Column(name = "STAFF_ACCOUNT_TYPE")
	private String staffAccountType;

	@Column(name = "PROJECT_ID")
	private Long projectId;

	@Column(name = "USER_ACCOUNT_AUTHORIZATION")
	private String accountAuthorization;

	@Column(name = "ACCOUNT_AUTHORIZATION_DATE")
	private LocalDate accountAuthorizationdate;

	@Column(name = "IS_OVERRIDE_AUTHORIZATION")
	private String overrideAuthorization;

	@Column(name = "REASON_FOR_OVERRIDE_AUTHORIZATION")
	private String overrideAuthorizationReason;

	@Column(name = "REQUIRE_ACCESS_PHI")
	private String requirePHIAccess;

	@Column(name = "REASON_ACCESS_PHI")
	private String reasonPHIAccess;

	@Column(name = "REQUIRE_ACCESS_PII")
	private String requirePIIAccess;

	@Column(name = "REASON_ACCESS_PII")
	private String reasonPIIAccess;

	@Column(name = "CORRELATION_ID")
	private String correlationId;

	@Column(name = "UUID")
	private String uuid;

	@Column(name = "USER_INACTIVATE_REASON ")
	private String inactivateReason;

	@Column(name = "USER_REACTIVATE_REASON")
	private String reactivateReason;

	@Column(name = "INACTIVATE_IMMEDIATELY ")
	private Boolean inactivateImmediately;

	@Column(name = "USER_STATUS")
	private String userStatus;

	@Column(name = "APPLICATION_TYPE")
	private String applicationType;

}
