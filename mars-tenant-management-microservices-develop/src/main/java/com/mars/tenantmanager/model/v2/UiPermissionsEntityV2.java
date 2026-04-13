package com.mars.tenantmanager.model.v2;

import java.io.Serializable;
import java.time.ZonedDateTime;

import com.maximus.mars.crm.multitenant.model.Auditable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@SuppressWarnings("serial")
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "UI_PERMISSIONS")
public class UiPermissionsEntityV2 extends Auditable implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "UI_PERMISSION_ID")
	private Long uiPermissionId;

	@Column(name = "READ_ONLY")
	private Boolean read;

	@Column(name = "EDIT_ONLY")
	private Boolean write;

	@Column(name = "APPLY_MASK")
	private Boolean applyMask;

	@Column(name = "NO_PERMISSION")
	private Boolean noPermission;

	@Column(name = "EFFECTIVE_START_DATE")
	private ZonedDateTime effectiveStartDate;

	@Column(name = "EFFECTIVE_END_DATE")
	private ZonedDateTime effectiveEndDate;

	@Column(name = "OBJECT_ID")
	private Long objectId;

	@Column(name = "OBJECT_TYPE")
	private String objectType;

	@Column(name = "PERMISSION_GROUP_ID")
	private Long permissionGroupId;

}
