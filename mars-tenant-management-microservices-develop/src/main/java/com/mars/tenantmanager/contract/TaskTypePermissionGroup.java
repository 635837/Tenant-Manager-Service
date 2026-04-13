package com.mars.tenantmanager.contract;

import lombok.Data;

@Data
public class TaskTypePermissionGroup {

	private Long permissionGroupId;
	private String roleName;

	public TaskTypePermissionGroup(Long pGroupId, String rName) {
		this.permissionGroupId = pGroupId;
		this.roleName = rName;
	}

}
