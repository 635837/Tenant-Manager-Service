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
public class ProjectStatusEventVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -1018156028799005104L;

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

	private String uiid;

}
