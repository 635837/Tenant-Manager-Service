package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Data
public class ProjectRoles implements Serializable {

	@Serial
	private static final long serialVersionUID = -8345950728646649170L;

	private Long projectRoleId;
	private String roleName;
	private String roleDesc;
	private LocalDate startDate;
	private LocalDate endDate;

}
