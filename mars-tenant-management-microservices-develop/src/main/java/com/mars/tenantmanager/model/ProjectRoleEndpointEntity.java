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

@SuppressWarnings("serial")
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "PROJECT_ROLE_ENDPOINT")
@Generated
public class ProjectRoleEndpointEntity extends Auditable implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PROJECT_ROLE_ENDPOINT_ID")
	private Long projectRoleEndpointId;

	@Column(name = "PROJECT_ROLE_ID")
	private Long projectRoleId;

	@Column(name = "ENDPOINT_ID")
	private Long endpointId;

	@Column(name = "ACCESS_IND")
	private Boolean accessAllowed;

	@Override
	public String toString() {

		return "ProjectRoleEndpointEntity [projectRoleEndpointId=" + projectRoleEndpointId + ", projectRoleId="
		        + projectRoleId + ", endpointId=" + endpointId + ", accessAllowed=" + accessAllowed + ", createdOn="
		        + getCreatedOn() + ", createdBy=" + getCreatedBy() + ", updatedOn=" + getUpdatedOn() + ", updatedBy="
				+ getUpdatedBy() + "]";
	}

}
