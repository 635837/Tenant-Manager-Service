package com.mars.tenantmanager.model;

import com.maximus.mars.crm.multitenant.model.Auditable;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Getter
@Setter
@Entity(name = "ROLE_PERMISSION_SECURITY")
@Generated
public class RolePermissionSecurityEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 1244460570957443166L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ROLE_PREMISSION_ID")
	private Long rolePermissionId;

	@Column(name = "ROLE_ID")
	private Long roleId;

	@Column(name = "PERM_NAME")
	private String permName;

	@Column(name = "SELECTED_OPS_MASK")
	private Long selectedOpsMask;

	@Column(name = "GENERIC_FIELD1_TXT")
	private String genericField1Text;

	@Column(name = "GENERIC_FIELD2_TXT")
	private String genericField2Text;

	@Column(name = "GENERIC_FIELD3_TXT")
	private String genericField3Text;

	@Column(name = "GENERIC_FIELD4_TXT")
	private String genericField4Text;

	@Column(name = "GENERIC_FIELD1_NUM")
	private Long genericField1Num;

	@Column(name = "GENERIC_FIELD2_NUM")
	private Long genericField2Num;

	@Column(name = "GENERIC_FIELD3_NUM")
	private Long genericField3Num;

	@Column(name = "GENERIC_FIELD4_NUM")
	private Long genericField4Num;

	@Column(name = "GENERIC_FIELD1_DATE")
	private ZonedDateTime genericFieldDate1;

	@Column(name = "GENERIC_FIELD2_DATE")
	private ZonedDateTime genericFieldDate2;

	@Column(name = "GENERIC_FIELD3_DATE")
	private ZonedDateTime genericFieldDate3;

	@Column(name = "GENERIC_FIELD4_DATE")
	private ZonedDateTime genericFieldDate4;

	@Override
	public String toString() {

		return "RolePermissionEntity [rolePermissionId=" + rolePermissionId + ", roleId=" + roleId + ", permName="
		        + permName + ", selectedOpsMask=" + selectedOpsMask + ", createdBy=" + getCreatedBy() + ", createdOn="
		        + getCreatedOn() + ", updatedBy=" + getUpdatedBy() + ", updatedOn=" + getUpdatedOn() + ", genericField1Text="
		        + genericField1Text + ", genericField2Text=" + genericField2Text + ", genericField3Text="
		        + genericField3Text + ", genericField4Text=" + genericField4Text + ", genericField1Num="
		        + genericField1Num + ", genericField2Num=" + genericField2Num + ", genericField3Num=" + genericField3Num
		        + ", genericField4Num=" + genericField4Num + ", genericFieldDate1=" + genericFieldDate1
		        + ", genericFieldDate2=" + genericFieldDate2 + ", genericFieldDate3=" + genericFieldDate3
		        + ", genericFieldDate4=" + genericFieldDate4 + "]";
	}

}
