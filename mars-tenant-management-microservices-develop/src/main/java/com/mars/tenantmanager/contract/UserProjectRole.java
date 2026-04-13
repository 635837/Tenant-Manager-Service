package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZonedDateTime;

@Data
public class UserProjectRole implements Serializable {

	@Serial
	private static final long serialVersionUID = -4272438306272395431L;

	private Long userProjectRoleId;

	private Long userId;

	private Long projectRoleId;

	private LocalDate startDate;

	private LocalDate endDate;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private Boolean isDefault;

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

}
