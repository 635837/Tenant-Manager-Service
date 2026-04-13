package com.mars.tenantmanager.model.v2;

import java.time.ZonedDateTime;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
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
@Table(name = "PERMISSION_GROUP")
@JsonIdentityInfo(generator = ObjectIdGenerators.IntSequenceGenerator.class, scope = PermissionGroupEntityV2.class)
public class PermissionGroupEntityV2 extends Auditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PERMISSION_GROUP_ID")
	private Long permissionGroupId;

	@Column(name = "UI_OBJECT_TYPE")
	private String uiObjectType;

	@Column(name = "UI_OBJECT_ID")
	private Long uiObjectId;

	@Column(name = "PERM_GROUP_NAME")
	private String permissionGroupName;

	@Column(name = "PERM_GROUP_DESC")
	private String permissionGroupDescription;

	@Column(name = "COMPONENT")
	private String component;

	@Column(name = "CORRELATION_ID")
	private String correlationId;

	@Column(name = "EFFECTIVE_START_DATE")
	private ZonedDateTime effectiveStartDate;

	@Column(name = "EFFECTIVE_END_DATE")
	private ZonedDateTime effectiveEndDate;

	@Column(name = "UUID")
	private String uuid;

}
