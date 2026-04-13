package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;

@Data
public class ProjectRolesVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -4978659036058469670L;

	private Long projectRoleId;

	private Long projectId;

	private String roleName;

	private Boolean activeInd;

	private String roleDesc;

	private String roleStatus;

	private LocalDate startDate;

	private LocalDate endDate;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String correlationId;

	private String uiid;

}
