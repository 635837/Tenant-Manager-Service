package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class UserProjectRoleInfo implements Serializable {

	@Serial
	private static final long serialVersionUID = -7766421088704841050L;

	Long userId;

	Long projectRoleId;

	Boolean isDefault;

	String roleName;

	public UserProjectRoleInfo(Long userId, Long projectRoleId, String roleName, Boolean isDefault) {
		super();
		this.userId = userId;
		this.projectRoleId = projectRoleId;
		this.roleName = roleName;
		this.isDefault = isDefault;
	}

}
