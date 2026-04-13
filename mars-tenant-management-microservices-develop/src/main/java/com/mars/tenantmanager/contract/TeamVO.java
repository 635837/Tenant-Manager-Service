package com.mars.tenantmanager.contract;

import com.mars.tenantmanager.model.BusinessUnitEntity;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;

@Data
public class TeamVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 1359719312101534706L;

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

	private String teamStatus;

	private List<BusinessUnitEntity> businessUnit;

}
