package com.mars.tenantmanager.contract;

import lombok.Data;
import lombok.Generated;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
@Generated
public class UiPermissionsVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -6167994578677962644L;

	private Long uiPermissionId;

	private Boolean read;

	private Boolean write;

	private Boolean applyMask;

	private Boolean applyToAllRoles;

	private Boolean noPermission;

	private ZonedDateTime effectiveStartDate;

	private ZonedDateTime effectiveEndDate;

	private Long objectId;

	private String objectType;

	private Long permissionGroupId;

	private String permissionGroupName;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

}
