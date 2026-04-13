package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

@Data
public class EndpointPermissionsVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	private Long endpointId;

	private String endpoint;

	private String endpointType;

	private String microserviceName;

	private String description;

	private List<EndpointPermissionVO> projectRolePermissions;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

}
