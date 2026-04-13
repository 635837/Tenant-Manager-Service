package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class ProjectRoleEndpointRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = 7129220492650980759L;

	private Long projectRoleId;

	private List<ProjectRoleEndpointVO> endpoints;

}
