package com.mars.tenantmanager.contract;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

@Data
public class ProjectRoleRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = -4539849159824970886L;

	private Long projectRoleId;

	@NotNull(message = "Project ID is required")
	private Long projectId;

	@NotBlank(message = "Role name is required")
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

	private String creation_date;

	private String modified_date;

	private String start_date;

	private String end_date;

	private String permissionName;

	private String permissionDescription;

	private ZonedDateTime permissionStartDate;

	private ZonedDateTime permissionEndDate;

	List<UserProjectRole> userProjectRoles;

	List<ProjectRolePermissionVO> projectRolePermission;

}
