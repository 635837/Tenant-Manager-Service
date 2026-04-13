package com.mars.tenantmanager.contract;

import lombok.Data;
import lombok.Generated;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;

@Data
@NoArgsConstructor
@Generated
public class TeamRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = 4291182565129448832L;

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

	public TeamRequest(Long teamId, String teamName) {

		this.teamId = teamId;
		this.teamName = teamName;
	}

}
