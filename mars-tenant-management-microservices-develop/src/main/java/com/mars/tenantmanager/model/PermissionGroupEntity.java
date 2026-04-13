package com.mars.tenantmanager.model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import com.maximus.mars.crm.multitenant.model.Auditable;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "PERMISSION_GROUP")
@Generated
@JsonIdentityInfo(generator = ObjectIdGenerators.IntSequenceGenerator.class, scope = PermissionGroupEntity.class)
public class PermissionGroupEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = -4704672596245978838L;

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

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "PERMISSION_GROUP_ID", insertable = false)
	@JsonIgnore
	private List<ProjectRolePermissionEntity> projectRolePermissions;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "PERMISSION_GROUP_ID", insertable = false)
	@JsonIgnore
	private List<UiPermissionsEntity> permissions;

	@Override
	public String toString() {

		return "PermissionGroupEntity [permissionGroupId=" + permissionGroupId + ", uiObjectType=" + uiObjectType
		        + ", permissionGroupName=" + permissionGroupName + ", permissionGroupDescription="
		        + permissionGroupDescription + ", createdOn=" + getCreatedOn() + ", createdBy=" + getCreatedBy() + ", updatedOn="
		        + getUpdatedOn() + ", updatedBy=" + getUpdatedBy() + ", component=" + component + ", correlationId="
		        + correlationId + ", effectiveStartDate=" + effectiveStartDate + ", effectiveEndDate="
		        + effectiveEndDate + ", uuid=" + uuid + ", projectRolePermissions=" + projectRolePermissions
		        + ", permissions=" + permissions + "]";
	}

}
