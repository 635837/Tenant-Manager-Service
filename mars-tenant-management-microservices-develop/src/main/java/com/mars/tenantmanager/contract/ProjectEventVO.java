package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

@Data
public class ProjectEventVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -1672841832958875929L;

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
	private String uiid;
	private String userStatus;
	private List<PageNewVO> pages;
	private List<ProjectStatusEventVO> projectStatus;
	private List<ProjectContactEventVO> projectContact;
	private LocalDate goLiveDate;
	private String timeZone;

}
