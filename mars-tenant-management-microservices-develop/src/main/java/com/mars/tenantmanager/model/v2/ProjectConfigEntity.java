package com.mars.tenantmanager.model.v2;

import java.io.Serial;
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

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "PROJECT_CONFIGURATIONS")
public class ProjectConfigEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = -7123016181979933780L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PROJECT_CONFIGURATION_ID")
	private Long projectConfigurationId;

	@Column(name = "PROJECT_ID")
	private Long projectId;

	@Column(name = "ROLE_ID")
	private Long roleId;

	@Column(name = "DESCRIPTION")
	private String description;

	@Column(name = "CONFIGURATION")
	private String configuration;

}
