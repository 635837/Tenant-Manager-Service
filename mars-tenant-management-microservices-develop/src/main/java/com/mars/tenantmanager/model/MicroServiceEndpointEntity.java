package com.mars.tenantmanager.model;

import com.maximus.mars.crm.multitenant.model.Auditable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "MICROSERVICE_ENDPOINT")
public class MicroServiceEndpointEntity extends Auditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ENDPOINT_ID")
	private Long endpointId;

	@Column(name = "ENDPOINT")
	private String endpoint;

	@Column(name = "ENDPOINT_TYPE")
	private String endpointType;

	@Column(name = "MICROSERVICE_NAME")
	private String microserviceName;

	@Column(name = "DESCRIPTION")
	private String description;

}
