package com.mars.tenantmanager.contract;

import com.mars.tenantmanager.model.PageEntity;
import lombok.Data;
import lombok.Generated;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
@Generated
public class PermissionVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 7341951988691537919L;

	private boolean applymask;

	private String component;

	private String correlationId;

	private String createdBy;

	private ZonedDateTime createdOn;

	private ZonedDateTime effectiveEndDate;

	private ZonedDateTime effectiveStartDate;

	private boolean noPermission;

	private String permissionDescription;

	private Long permissionId;

	private String permissionName;

	private String roleName;

	private long projectRoleId;

	private boolean read;

	private boolean write;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String uiObjectType;

	private String uuid;

	private PageEntity page;

}
