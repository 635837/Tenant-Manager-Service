package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;

@Data
public class BusinessDaysVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -7969148146121971339L;

	private Long businessDaysId;

	private Long projectId;

	private String businessDayName;

	private LocalDate startDate;

	private LocalDate endDate;

	private String businessDays;

	private boolean taskIndicator;

	private boolean srIndicator;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

}
