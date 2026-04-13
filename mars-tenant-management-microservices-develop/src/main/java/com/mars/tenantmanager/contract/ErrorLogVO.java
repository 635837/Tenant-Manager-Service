package com.mars.tenantmanager.contract;

import lombok.Data;

import java.time.ZonedDateTime;

@Data
public class ErrorLogVO {

	private String userName;

	private Boolean isCacheFound;

	private String serviceName;

	private String endPoint;

	private ZonedDateTime createdOn;

	private String createdBy;

}
