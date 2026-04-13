package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

@Data
public class User implements Serializable {

	@Serial
	private static final long serialVersionUID = 3286565438873135438L;

	private Long projectId;

	private Long userId;

	private String accountType;

	private String accountAuthorization;

	private LocalDate accountAuthorizationdate;

	private String overrideAuthorization;

	private String overrideAuthorizationReason;

	private String requirePHIAccess;

	private String reasonPHIAccess;

	private String requirePIIAccess;

	private String reasonPIIAccess;

	private Long staffId;

	private String inactivateReason;

	private String reactivateReason;

	private boolean inactivateImmediately;

	private LocalDate startDate;

	private LocalDate endDate;

	private String userStatus;

	private String ciscoAgentId;

	private List<UserProjectRoleVO> userProjectRole;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String applicationType;

}
