package com.mars.tenantmanager.model.v2;

import lombok.Data;

import jakarta.persistence.*;
import java.time.ZonedDateTime;

@Data
@Entity
@Table(name = "APIGEE_ERROR_LOG")
public class ApigeeErrorLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "APIGEE_ERROR_LOG_ID")
	private Long apigeeErrorLogId;

	@Column(name = "USER_NAME")
	private String userName;

	@Column(name = "CACHE_FOUND")
	private Boolean isCacheFound;

	@Column(name = "SERVICE_NAME")
	private String serviceName;

	@Column(name = "API_ENDPOINT")
	private String endPoint;

	@Column(name = "CREATED_ON")
	private ZonedDateTime createdOn;

	@Column(name = "CREATED_BY")
	private String createdBy;

}
