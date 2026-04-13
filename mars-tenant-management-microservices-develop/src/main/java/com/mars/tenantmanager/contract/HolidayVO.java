package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;

@Data
public class HolidayVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 7056708826385198589L;

	private Long holidayId;

	private Long projectId;

	private String holidayYear;

	private LocalDate holidayDate;

	private String holidayName;

	private Boolean excludeForTasksInd;

	private Boolean excludeForSrInd;

	private String yearStartDate;

	private String yearEndDate;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String genericFieldText1;

	private String genericFieldText2;

	private String genericFieldText3;

	private String genericFieldText4;

	private String correlationId;

	private String uiid;

}
