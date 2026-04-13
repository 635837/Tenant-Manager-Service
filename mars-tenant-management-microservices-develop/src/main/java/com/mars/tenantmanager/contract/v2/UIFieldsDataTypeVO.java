package com.mars.tenantmanager.contract.v2;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Data
public class UIFieldsDataTypeVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -5876822480400223017L;

	private String type;

	private String key;

	private String config;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

}
