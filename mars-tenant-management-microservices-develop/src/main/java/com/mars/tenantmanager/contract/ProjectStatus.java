/**
 * 
 */
package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

/**
 * @author 80759
 *
 */
@Data
public class ProjectStatus implements Serializable {

	@Serial
	private static final long serialVersionUID = -5800258748160370005L;

	private Long projectStatusId;

	private Long projectId;

	private String provisioningStatus;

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
