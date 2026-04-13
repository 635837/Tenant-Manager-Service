package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

@Getter
@Setter
public class DateFieldVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -3547878365464561975L;

	private Long dateFieldId;

	private Long fieldId;

	private Boolean keyboardInput;

	private Boolean disablePast;

	private Boolean disableFuture;

	private Boolean maskable;

	private Boolean maskValue;

	private String dateDisplayFormat;

	private String minimumDate;

	private String maximumDate;

	private String minDateErrorMessage;

	private String maxDateErrorMessage;

	private String invalidDateMessage;

	private String pastDateMessage;

	private String futureDateMessage;

	private String emptyDateErrorMsg;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String correlationId;

	private String uiid;

}
