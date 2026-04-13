package com.mars.tenantmanager.model;

import java.io.Serializable;
import java.time.LocalDate;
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
@Table(name = "USER_PROJECT_ROLE")
public class UserProjectRoleEntity extends Auditable implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "USER_PROJECT_ROLE_ID")
	private Long userProjectRoleId;

	@Column(name = "USER_ID")
	private Long userId;

	@Column(name = "PROJECT_ROLE_ID")
	private Long projectRoleId;

	@Column(name = "START_DATE")
	private LocalDate startDate;

	@Column(name = "END_DATE")
	private LocalDate endDate;

	@Column(name = "IS_DEFAULT")
	private Boolean isDefault;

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

	@Override
	public String toString() {

		return "UserProjectRoleEntity [userProjectRoleId=" + userProjectRoleId + ", userId=" + userId
		        + ", projectRoleId=" + projectRoleId + ", startDate=" + startDate + ", endDate=" + endDate
		        + ", createdOn=" + getCreatedOn() + ", createdBy=" + getCreatedBy() + ", updatedOn=" + getUpdatedOn()
				+ ", updatedBy=" + getUpdatedBy() + ", isDefault=" + isDefault + ", genericFieldText1="
				+ genericFieldText1 + ", genericFieldText2=" + genericFieldText2 + ", genericFieldText3="
				+ genericFieldText3 + ", genericFieldText4=" + genericFieldText4 + ", genericFieldNumber1="
				+ genericFieldNumber1 + ", genericFieldNumber2=" + genericFieldNumber2 + ", genericFieldNumber3="
				+ genericFieldNumber3 + ", genericFieldNumber4=" + genericFieldNumber4 + ", genericFieldDate1="
				+ genericFieldDate1 + ", genericFieldDate2=" + genericFieldDate2 + ", genericFieldDate3="
				+ genericFieldDate3 + ", genericFieldDate4=" + genericFieldDate4 + ", correlationId=" + correlationId
				+ ", uiid=" + uiid + "]";
	}

}
