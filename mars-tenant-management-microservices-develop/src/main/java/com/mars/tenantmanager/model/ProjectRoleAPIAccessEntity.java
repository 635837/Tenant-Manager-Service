package com.mars.tenantmanager.model;

import java.io.Serializable;

import com.maximus.mars.crm.multitenant.model.Auditable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Generated;

@Data
@EqualsAndHashCode(callSuper = false)
@SuppressWarnings("serial")
@Entity
@Generated
@Table(name = "PROJECT_ROLE_API_ACCESS")
public class ProjectRoleAPIAccessEntity extends Auditable implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PROJECT_ROLE_API_ACCESS_ID")
	private Long projectRoleAPIAccessId;

	@Column(name = "PROJECT_ROLE_ID")
	private Long projectRoleId;

	@Column(name = "ENDPOINT_ID")
	private Long endpointId;

	@Column(name = "ENDPOINT")
	private String endpoint;

	@Column(name = "ENDPOINT_TYPE")
	private String endpointType;

	@Column(name = "MICROSERVICE_NAME")
	private String microserviceName;

	@Column(name = "HIT_COUNT")
	private Long hitCount;

	@Override
	public String toString() {

		return "ProjectRoleAPIAccessEntity [projectRoleAPIAccessId=" + projectRoleAPIAccessId + ", projectRoleId="
		        + projectRoleId + ", endpointId=" + endpointId + ", endpoint=" + endpoint + ", endpointType="
		        + endpointType + ", microserviceName=" + microserviceName + ", accessCounter=" + hitCount
		        + ", createdOn=" + getCreatedOn() + ", createdBy=" + getCreatedBy() + ", updatedOn=" + getUpdatedOn() + ", updatedBy="
		        + getUpdatedBy() + "]";
	}

}
