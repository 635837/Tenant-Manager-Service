package com.mars.tenantmanager.contract;

import com.mars.tenantmanager.model.ProjectContactEntity;
import com.mars.tenantmanager.model.ProjectStatusEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

@Data
public class ProjectStandaloneResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 6129097018715194543L;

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
	private List<ProjectStatusEntity> provisioningStatus;
	private List<ProjectContactEntity> projectContacts;
	private ProjectStatus projectStatus;
	private List<ProjectContact> projectContact;
	private LocalDate goLiveDate;
	private String timeZone;

	@Override
	public String toString() {
		return "ProjectStandaloneResponse [projectId=" + projectId + ", roleId=" + roleId + ", productId=" + productId
				+ ", state=" + state + ", country=" + country + ", contractId=" + contractId + ", contractStartDate="
				+ contractStartDate + ", contractEndDate=" + contractEndDate + ", projectName=" + projectName
				+ ", programName=" + programName + ", stateAgencyName=" + stateAgencyName + ", createdOn=" + createdOn
				+ ", createdBy=" + createdBy + ", updatedOn=" + updatedOn + ", updatedBy=" + updatedBy
				+ ", provisioningStatus=" + provisioningStatus + ", projectContacts=" + projectContacts
				+ ", projectStatus=" + projectStatus + ", projectContact=" + projectContact + ", goLiveDate="
				+ goLiveDate + "]";
	}

}
