package com.mars.tenantmanager.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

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
@Table(name = "BUSINESS_DAYS_HISTORY")
public class BusinessDaysHistoryEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = -8507603576469405526L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "BUSINESS_DAY_HISTORY_ID")
	private Long businessDaysHistoryId;

	@Column(name = "BUSINESS_DAY_ID")
	private Long businessDaysId;

	@Column(name = "PROJECT_ID")
	private Long projectId;

	@Column(name = "BUSINESS_DAY_NAME")
	private String businessDayName;

	@Column(name = "START_DATE")
	private LocalDate startDate;

	@Column(name = "END_DATE")
	private LocalDate endDate;

	@Column(name = "EXCLUDE_TASK_IND")
	private boolean taskIndicator;

	@Column(name = "EXCLUDE_SR_IND")
	private boolean srIndicator;

	@Column(name = "BUSINESS_DAYS")
	private String businessDays;

}
