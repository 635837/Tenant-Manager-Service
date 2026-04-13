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
@Table(name = "USER_ACTIVITY_DETAILS")
public class UserActivityDetailsEntityV2 extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 6295981074680073446L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ACTIVITY_ID")
	private Long activityId;

	@Column(name = "USER_ID")
	private Long userId;

	@Column(name = "STAFF_ID")
	private Long staffId;

	@Column(name = "PROJECT_ID")
	private Long projectId;

	@Column(name = "ACTION_ID")
	private String actionId;

	@Column(name = "REFERENCE_OBJECT_ID")
	private String referenceobjectId;

	@Column(name = "SESSION_TIME")
	private ZonedDateTime sessionTime;

	@Column(name = "APPLICATION_TYPE")
	private String applicationType;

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
