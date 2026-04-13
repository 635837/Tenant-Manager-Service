package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class EndpointPermission implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	private Boolean accessAllowed;

	private String endpoint;

	private String endpointType;

	private String microserviceName;

	private Long roleId;

	private String userId;

}
