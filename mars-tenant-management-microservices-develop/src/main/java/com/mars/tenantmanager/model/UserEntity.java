package com.mars.tenantmanager.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

import com.maximus.mars.crm.multitenant.model.Auditable;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "USER")
public class UserEntity extends Auditable implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "USER_ID")
	private Long userId;

	@Column(name = "PROJECT_ID")
	private Long projectId;

	@Column(name = "USER_ACCOUNT_TYPE")
	private String accountType;

	@Column(name = "STAFF_ID")
	private Long staffId;

	@Column(name = "USER_ACCOUNT_AUTHORIZATION")
	private String accountAuthorization;

	@Column(name = "ACCOUNT_AUTHORIZATION_DATE")
	private LocalDate accountAuthorizationDate;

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

	@Column(name = "UIID")
	private String uuid;

	@Column(name = "USER_INACTIVATE_REASON ")
	private String inactivateReason;

	@Column(name = "USER_REACTIVATE_REASON")
	private String reactivateReason;

	@Column(name = "INACTIVATE_IMMEDIATELY ")
	private Boolean inactivateImmediately;

	@Column(name = "START_DATE")
	private LocalDate startDate;

	@Column(name = "END_DATE")
	private LocalDate endDate;

	@Column(name = "USER_STATUS")
	private String userStatus;

	@Column(name = "cisco_agent_id")
	private String ciscoAgentId;

	@Column(name = "APPLICATION_TYPE")
	private String applicationType;

	@Column(name = "LOGIN_EXPIRY_DATE")
	private LocalDate loginExpiryDate;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "USER_ID", insertable = false, nullable = false)
	private List<UserProjectRoleEntity> userProjectRoles;

}
