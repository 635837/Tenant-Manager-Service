package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

@Data
public class ProjectRoleVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -8091939356221397833L;

	private Long projectRoleId;

	private Long projectId;

	private String roleName;

	private Long activeInd;

	private String roleDesc;

	private String roleStatus;

	private LocalDate startDate;

	private LocalDate endDate;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String genericFieldText1;

	private String genericFieldText2;

	private String genericFieldText3;

	private String genericFieldText4;

	private Long genericFieldNumber1;

	private Long genericFieldNumber2;

	private Long genericFieldNumber3;

	private Long genericFieldNumber4;

	private ZonedDateTime genericFieldDate1;

	private ZonedDateTime genericFieldDate2;

	private ZonedDateTime genericFieldDate3;

	private ZonedDateTime genericFieldDate4;

	private String correlationId;

	private String uiid;

	private List<UserProjectRoleVO> userProjectRoles;

	private PermissionGroupVO permissionNewVO;

	private List<ProjectRolePermissionVO> projectRolePermission;

}
