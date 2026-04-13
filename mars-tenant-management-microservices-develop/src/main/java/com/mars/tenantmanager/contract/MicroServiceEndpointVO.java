package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
public class MicroServiceEndpointVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 160491630589704860L;

	private Long endpointId;

	private String endpoint;

	private String endpointType;

	private String microserviceName;

	private String description;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

}
