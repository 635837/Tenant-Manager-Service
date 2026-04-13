package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

@Data
public class PermissionGroupVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 4341918675523825247L;

	private Long permissionGroupId;

	private Long uiObjectId;

	private String uiObjectType;

	private String permissionGroupName;

	private String permissionGroupDescription;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String component;

	private String correlationId;

	private ZonedDateTime effectiveStartDate;

	private ZonedDateTime effectiveEndDate;

	private String uiid;

	private long projectRoleId;

	private String roleName;

	private Long projectId;

	private List<ProjectRolePermissionVO> projectRolePermissions;

	private List<UiPermissionsVO> permissions;

}
