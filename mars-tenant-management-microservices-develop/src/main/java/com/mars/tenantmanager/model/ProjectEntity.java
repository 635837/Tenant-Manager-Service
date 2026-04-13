package com.mars.tenantmanager.model;

import java.io.Serializable;
import java.time.LocalDate;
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
@Table(name = "PROJECT")
public class ProjectEntity extends Auditable implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PROJECT_ID")
	private Long projectId;

	@Column(name = "PRODUCT_ID")
	private Long productId;

	@Column(name = "STATE")
	private String state;

	@Column(name = "COUNTRY")
	private String country;

	@Column(name = "PROJECT_NAME")
	private String projectName;

	@Column(name = "PROGRAM_NAME")
	private String programName;

	@Column(name = "CONTRACT_ID")
	private String contractId;

	@Column(name = "CONTRACT_START_DATE")
	private LocalDate contractStartDate;

	@Column(name = "CONTRACT_END_DATE")
	private LocalDate contractEndDate;

	@Column(name = "STATE_AGENCY_NAME")
	private String stateAgencyName;

	@Column(name = "GO_LIVE_DATE")
	private LocalDate goLiveDate;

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

	@Column(name = "TIME_ZONE")
	private String timeZone;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "PROJECT_ID", insertable = false)
	private List<ProjectStatusEntity> provisioningStatus;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "PROJECT_ID", insertable = false)
	private List<ProjectContactEntity> projectContacts;

}
