package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class FilteredRoleVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -3178468867696881488L;

	private Long projectRoleId;

	private String roleName;

}
