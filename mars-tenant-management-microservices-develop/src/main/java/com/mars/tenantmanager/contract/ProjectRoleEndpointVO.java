package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
public class ProjectRoleEndpointVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -5795759623752246847L;

	private Long projectRoleEndpointId;

	private Long endpointId;

	private Boolean accessAllowed;

	private String endpoint;

	private String endpointType;

	private String microserviceName;

	private String description;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

}
