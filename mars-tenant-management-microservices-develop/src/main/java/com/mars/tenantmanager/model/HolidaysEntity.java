package com.mars.tenantmanager.model;

import com.maximus.mars.crm.multitenant.model.Auditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "HOLIDAYS")
@Generated
public class HolidaysEntity extends Auditable implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "HOLIDAY_ID")
	private Long holidayId;

	@Column(name = "PROJECT_ID")
	private Long projectId;

	@Column(name = "HOLIDAY_YEAR")
	private String holidayYear;

	@Column(name = "HOLIDAY_DATE")
	private LocalDate holidayDate;

	@Column(name = "HOLIDAY_NAME")
	private String holidayName;

	@Column(name = "EXCLUDE_FOR_TASKS_IND")
	private Boolean excludeForTasksInd;

	@Column(name = "EXCLUDE_FOR_SR_IND")
	private Boolean excludeForSrInd;

	@Column(name = "YEAR_START_DATE")
	private String yearStartDate;

	@Column(name = "YEAR_END_DATE")
	private String yearEndDate;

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

	@OneToMany(fetch = FetchType.LAZY, cascade = { jakarta.persistence.CascadeType.PERSIST,
			jakarta.persistence.CascadeType.MERGE })
	@Cascade({ CascadeType.REMOVE })
	@JoinColumn(name = "HOLIDAY_ID", insertable = false, nullable = false)
	private List<HolidayHistoryEntity> holidayHistories;

	@Override
	public String toString() {

		return "HolidaysEntity [holidayId=" + holidayId + ", projectId=" + projectId + ", holidayYear=" + holidayYear
				+ ", holidayDate=" + holidayDate + ", holidayName=" + holidayName + ", excludeForTasksInd="
				+ excludeForTasksInd + ", excludeForSrInd=" + excludeForSrInd + ", yearStartDate=" + yearStartDate
				+ ", yearEndDate=" + yearEndDate + ", createdOn=" + getCreatedOn() + ", createdBy=" + getCreatedBy()
				+ ", updatedOn=" + getUpdatedOn() + ", updatedBy=" + getUpdatedBy() + ", holidayHistories="
				+ holidayHistories + "]";
	}

}
