package com.mars.tenantmanager.contract;

import com.mars.tenantmanager.util.ConversionUtility;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Data
public class TeamCombinedVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -3023076152183687865L;

	private Long teamId;

	private Long businessUnitId;

	private Long projectId;

	private String teamName;

	private String description;

	private LocalDate effectiveStartDate;

	private LocalDate effectiveEndDate;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String businessUnitName;

	private String teamStatus;

	private List<UserStaffCombinedVO> users;

	public TeamCombinedVO(Long teamId, Long businessUnitId, Long projectId, String teamName, String description,
	        LocalDate effectiveStartDate, LocalDate effectiveEndDate, Date createdOn, String createdBy,
	        Date updatedOn, String updatedBy, String businessUnitName) {

		super();
		this.teamId = teamId;
		this.businessUnitId = businessUnitId;
		this.projectId = projectId;
		this.teamName = teamName;
		this.description = description;
		this.effectiveStartDate = effectiveStartDate;
		this.effectiveEndDate = effectiveEndDate;
		this.createdBy = createdBy;
		this.updatedBy = updatedBy;
		this.businessUnitName = businessUnitName;
		if (Objects.nonNull(createdOn))
			this.createdOn = ConversionUtility.dateToZonedDateTime(createdOn);
		if (Objects.nonNull(updatedOn))
			this.updatedOn = ConversionUtility.dateToZonedDateTime(updatedOn);
	}

}
