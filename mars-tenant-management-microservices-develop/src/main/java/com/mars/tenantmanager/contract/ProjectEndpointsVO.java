package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class ProjectEndpointsVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -9154823788436009042L;

	private Long projectRoleId;

	private Long projectId;

	private String projectName;

	private Map<String, List<EndpointPermission>> endpointsMap;

}
