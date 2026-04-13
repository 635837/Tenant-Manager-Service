package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Getter
@Setter
public class GridColumnPropertiesVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -2495767096193212196L;

	private Long gridColumnPropertyId;

	private Long gridColumnId;

	private String value;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private Integer propertyPosition;

}
