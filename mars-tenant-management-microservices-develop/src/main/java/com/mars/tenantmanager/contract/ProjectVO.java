package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;

@Data
public class ProjectVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -4441350824058474340L;

	private Long projectId;

	private Long productId;

	private String state;

	private String country;

	private String projectName;

	private String programName;

	private String contractId;

	private LocalDate contractStartDate;

	private LocalDate contractEndDate;

	private String stateAgencyName;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private LocalDate goLiveDate;

	private String updatedBy;

	private String genericFieldText1;

	private String genericFieldText2;

	private String genericFieldText3;

	private String genericFieldText4;

	private Long genericFieldNumber1;

	private Long genericFieldNumber2;

	private Long genericFieldNumber3;

	private Long genericFieldNumber4;

	private ZonedDateTime genericFieldDate1;

	private ZonedDateTime genericFieldDate2;

	private ZonedDateTime genericFieldDate3;

	private ZonedDateTime genericFieldDate4;

	private String correlationId;

	private String uiid;

	private String timeZone;

}
