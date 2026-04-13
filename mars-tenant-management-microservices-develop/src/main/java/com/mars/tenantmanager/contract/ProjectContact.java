/**
 * 
 */
package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
public class ProjectContact implements Serializable {

	@Serial
	private static final long serialVersionUID = -5548124786040772616L;

	private Long projectContactId;

	private Long projectId;

	private String projectRole;

	private String contactFirstName;

	private String contactLastName;

	private String contactMiddleName;

	private String contactPhoneNumber;

	private String contactEmail;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private ZonedDateTime effectiveStartDate;

	private ZonedDateTime effectiveEndDate;

	private String correlationId;

	private String uuid;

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

}
