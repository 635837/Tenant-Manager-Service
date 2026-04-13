package com.mars.tenantmanager.events;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Getter
@Setter
public class BaseEvent implements Serializable {

	@Serial
	private static final long serialVersionUID = 1065839730536214077L;

	private Long projectId;

	private String projectName;

	private String action;

	private String recordType;

	private ZonedDateTime eventCreatedOn;

}
