package com.mars.tenantmanager.model;

import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

import com.maximus.mars.crm.multitenant.model.Auditable;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "STAFF")
public class StaffEntity extends Auditable implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "STAFF_ID")
	private Long staffId;

	@Column(name = "FIRST_NAME")
	private String firstName;

	@Column(name = "LAST_NAME")
	private String lastName;

	@Column(name = "MIDDLE_NAME")
	private String middleName;

	@Column(name = "IS_MAXIMUS_INTERNAL_EMPLOYEE")
	private String isMaximusInternalEmployee;

	@Column(name = "EMAIL")
	private String email;

	@Column(name = "MAXIMUS_ID")
	private String maxId;

	@Column(name = "DATE_OF_BIRTH")
	private ZonedDateTime dateOfBirth;

	@Column(name = "SOCIAL_SECURITY_NUMBER")
	private String socialSecurityNumber;

	@Column(name = "GENDER_CODE")
	private String genderCode;

	@Column(name = "PHONE_NUMBER")
	private String phoneNumber;

	@Column(name = "FAX_NUMBER")
	private String faxNumber;

	@Column(name = "DEPLOYMENT_STAFF_NUM")
	private String deploymentStaffName;

	@Column(name = "STAFF_TYPE_CODE")
	private String staffTypeCode;

	@Column(name = "UNIQUE_STAFF_ID")
	private Long uniqueStaffId;

	@Column(name = "VOID_IND")
	private Long voidInd;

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

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "STAFF_ID", insertable = false)
	private List<UserEntity> usersList;

	@Override
	public String toString() {

		return "StaffEntity [staffId=" + staffId + ", firstName=" + firstName + ", lastName=" + lastName
		        + ", middleName=" + middleName + ", isMaximusInternalEmployee=" + isMaximusInternalEmployee + ", email="
		        + email + ", maxId=" + maxId + ", dateOfBirth=" + dateOfBirth + ", socialSecurityNumber="
		        + socialSecurityNumber + ", genderCode=" + genderCode + ", phoneNumber=" + phoneNumber + ", faxNumber="
		        + faxNumber + ", deploymentStaffName=" + deploymentStaffName + ", staffTypeCode=" + staffTypeCode
		        + ", uniqueStaffId=" + uniqueStaffId + ", voidInd=" + voidInd + ", createdOn=" + getCreatedOn()
		        + ", createdBy=" + getCreatedBy() + ", updatedOn=" + getUpdatedOn() + ", updatedBy=" + getUpdatedBy()
		        + ", genericFieldText1=" + genericFieldText1 + ", genericFieldText2=" + genericFieldText2
		        + ", genericFieldText3=" + genericFieldText3 + ", genericFieldText4=" + genericFieldText4
		        + ", genericFieldNumber1=" + genericFieldNumber1 + ", genericFieldNumber2=" + genericFieldNumber2
		        + ", genericFieldNumber3=" + genericFieldNumber3 + ", genericFieldNumber4=" + genericFieldNumber4
		        + ", genericFieldDate1=" + genericFieldDate1 + ", genericFieldDate2=" + genericFieldDate2
		        + ", genericFieldDate3=" + genericFieldDate3 + ", genericFieldDate4=" + genericFieldDate4
		        + ", correlationId=" + correlationId + ", uiid=" + uiid + ", usersList=" + usersList + "]";
	}

}
