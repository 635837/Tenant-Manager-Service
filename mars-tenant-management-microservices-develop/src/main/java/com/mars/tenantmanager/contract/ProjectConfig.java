package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
public class ProjectConfig implements Serializable {

	@Serial
	private static final long serialVersionUID = -9202068380525760737L;

	private ProjectStandaloneResponse project;

	private List<BusinessUnitConfigVO> businessUnits;

	private List<ProjectRoleVO> roles;

	private List<PermissionGroupVO> permissions;

	private List<BusinessDaysVO> businessDays;

	private List<HolidayVO> holidays;

	private List<PageNewVO> pages;

	private Map<String, Object> templates;

	private Map<String, Object> taskTypes;

}
