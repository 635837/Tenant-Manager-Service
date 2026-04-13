package com.mars.tenantmanager.contract;

import lombok.Data;
import lombok.Generated;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

@Data
@Generated
public class ProjectRolePermissionVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 7490304556963938355L;

	private Long projectRolePermissionId;

	private Long projectRoleId;

	private Long permissionGroupId;

	private String permissionType;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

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

	private ZonedDateTime startDate;

	private ZonedDateTime endDate;

	private List<ProjectRolePermissionVO> permissions;

}
