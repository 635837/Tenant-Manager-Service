package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = false)
public class PermissionRoleResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 2713883807104926710L;

	private String permissionGroupName;

	private String permissionGroupDescription;

	private ZonedDateTime createdOn;

	private ZonedDateTime updatedOn;

	private String roleName;

	private Long permissionGroupId;

	private List<PermissionGroupVO> permissionGroupList;

}
