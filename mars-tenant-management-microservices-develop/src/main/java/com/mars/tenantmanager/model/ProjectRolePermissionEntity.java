package com.mars.tenantmanager.model;

import com.maximus.mars.crm.multitenant.model.Auditable;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.ZonedDateTime;

@SuppressWarnings("serial")
@Getter
@Setter
@Entity
@Generated
@Table(name = "PROJECT_ROLE_PERMISSION")
public class ProjectRolePermissionEntity extends Auditable implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PROJECT_ROLE_PERMISSION_ID")
	private Long projectRolePermissionId;

	@Column(name = "PROJECT_ROLE_ID")
	private Long projectRoleId;

	@Column(name = "PERMISSION_GROUP_ID")
	private Long permissionGroupId;

	@Column(name = "PERMISSION_TYPE")
	private String permissionType;

	@Column(name = "GENERIC_FIELD1_TXT")
	public String genericFieldText1;

	@Column(name = "GENERIC_FIELD2_TXT")
	public String genericFieldText2;

	@Column(name = "GENERIC_FIELD3_TXT")
	public String genericFieldText3;

	@Column(name = "GENERIC_FIELD4_TXT")
	public String genericFieldText4;

	@Column(name = "GENERIC_FIELD1_NUM")
	public Long genericFieldNumber1;

	@Column(name = "GENERIC_FIELD2_NUM")
	public Long genericFieldNumber2;

	@Column(name = "GENERIC_FIELD3_NUM")
	public Long genericFieldNumber3;

	@Column(name = "GENERIC_FIELD4_NUM")
	public Long genericFieldNumber4;

	@Column(name = "GENERIC_FIELD1_DATE")
	public ZonedDateTime genericFieldDate1;

	@Column(name = "GENERIC_FIELD2_DATE")
	public ZonedDateTime genericFieldDate2;

	@Column(name = "GENERIC_FIELD3_DATE")
	public ZonedDateTime genericFieldDate3;

	@Column(name = "GENERIC_FIELD4_DATE")
	public ZonedDateTime genericFieldDate4;

	@Column(name = "CORRELATION_ID")
	private String correlationId;

	@Column(name = "UIID")
	private String uiid;

	@Column(name = "START_DATE")
	private ZonedDateTime startDate;

	@Column(name = "END_DATE")
	private ZonedDateTime endDate;

	@Override
	public String toString() {

		return "ProjectRolePermissionEntity [projectRolePermissionId=" + projectRolePermissionId + ", projectRoleId="
		        + projectRoleId + ", permissionGroupId=" + permissionGroupId + "]";
	}

}
