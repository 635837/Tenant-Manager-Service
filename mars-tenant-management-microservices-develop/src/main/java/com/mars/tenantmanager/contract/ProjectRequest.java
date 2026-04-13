package com.mars.tenantmanager.contract;

import lombok.Data;
import lombok.Generated;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

@Data
@Generated
public class ProjectRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = -9078835840849255511L;

	private Long projectId;

	private Long roleId;

	private Long productId;

	private String state;

	private String country;

	private String contractId;

	private LocalDate contractStartDate;

	private LocalDate contractEndDate;

	private String projectName;

	private String programName;

	private String stateAgencyName;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String correlationId;

	private String uuid;

	private String genericField1Txt;

	private String genericField2Txt;

	private String genericField3Txt;

	private String genericField4Txt;

	private Long genericField1Num;

	private Long genericField2Num;

	private Long genericField3Num;

	private Long genericField4Num;

	private ZonedDateTime genericField1Date;

	private ZonedDateTime genericField2Date;

	private ZonedDateTime genericField3Date;

	private ZonedDateTime genericField4Date;

	private String userStatus;

	private List<PageNewVO> pages;

	private ProjectStatus projectStatus;

	private List<ProjectContact> projectContact;

	private LocalDate goLiveDate;

	private String timeZone;

}
