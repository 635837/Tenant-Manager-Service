package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class UserPermissionGroupRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = -8398615090106757901L;

	private Long projectId;

	private List<Long> permissionGroupId;

}
