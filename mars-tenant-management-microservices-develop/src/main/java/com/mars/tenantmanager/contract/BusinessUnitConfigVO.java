package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;

@Data
public class BusinessUnitConfigVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -7323403509594608660L;

	private Long businessUnitId;

	private Long projectId;

	private String businessUnitName;

	private String description;

	private String businessUnitStatus;

	private LocalDate effectiveStartDate;

	private LocalDate effectiveEndDate;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private List<TeamVO> teams;

	private List<Map<String, String>> taskTypes;

}
