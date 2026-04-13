package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class EndpointPermissionVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -4368022606274183596L;

	private Boolean accessAllowed;

	private Long projectRoleId;

}
