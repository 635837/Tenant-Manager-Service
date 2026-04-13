package com.mars.tenantmanager.model.v2;

import java.io.Serial;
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

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "STAFF")
public class StaffEntityV2 extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = -8572500929761273997L;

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

}
