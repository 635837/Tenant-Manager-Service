package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ClonePermissionsRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = -944197085660387037L;

	private String userId;

	private Long targetRoleId;

	private Long sourceRoleId;

	private String targetRoleName;

	private String sourceRoleName;

	private Long projectId;

}
