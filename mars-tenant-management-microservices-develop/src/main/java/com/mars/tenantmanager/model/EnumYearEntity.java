package com.mars.tenantmanager.model;

import com.maximus.mars.crm.multitenant.model.Auditable;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "ENUM_YEAR")
@Generated
public class EnumYearEntity extends Auditable implements Serializable {

	@Id
	@Column(name = "VALUE")
	private String value;

	@Column(name = "DESCRIPTION")
	private String description;

	@Column(name = "REPORT_LABEL")
	private String reportLabel;

	@Column(name = "SCOPE")
	private String scope;

	@Column(name = "ORDER_BY_DEFAULT")
	private Float orderByDefault;

	@Column(name = "EFFECTIVE_START_DATE")
	private ZonedDateTime effectiveStartDate;

	@Column(name = "EFFECTIVE_END_DATE")
	private ZonedDateTime effectiveEndDate;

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
	@JoinColumn(name = "HOLIDAY_YEAR", insertable = false, nullable = false)
	private List<HolidaysEntity> holidays;

	@Override
	public String toString() {

		return "EnumYearEntity [value=" + value + ", description=" + description + ", reportLabel=" + reportLabel
		        + ", scope=" + scope + ", orderByDefault=" + orderByDefault + ", effectiveStartDate="
		        + effectiveStartDate + ", effectiveEndDate=" + effectiveEndDate + ", createdOn=" + getCreatedOn()
		        + ", createdBy=" + getCreatedBy() + ", updatedOn=" + getUpdatedOn() + ", updatedBy=" + getUpdatedBy() + ", holidays="
		        + holidays + "]";
	}

}
