package com.mars.tenantmanager.contract;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Data
public class FieldNewVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -7563970843428129858L;

	private Long fieldId;

	private Long sectionId;

	private String languageCode;

	private String key;

	private String type;

	private String fieldDataType;

	private String dataFormat;

	private Long maxLength;

	private Long minLength;

	private Boolean required;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String correlationId;

	private String uiid;

	private String minLengthErrorMsg;

	private String formatErrorMsg;

	private String requiredErrorMsg;

	private String helperText;

	private Long maskField;

	private String icon;

	private String name;

	private Boolean requiredIfValueEntered;

	private String dependentFields;

	private List<UiPermissionsVO> permissions = Collections.synchronizedList(new ArrayList<>());

	private List<DisplayLabelVO> labels = Collections.synchronizedList(new ArrayList<>());

	private List<DateFieldVO> dateConfig = Collections.synchronizedList(new ArrayList<>());

	@Override
	public String toString() {

		return "FieldNewVO [fieldId=" + fieldId + ", sectionId=" + sectionId + ", languageCode=" + languageCode
				+ ", key=" + key + ", type=" + type + ", fieldDataType=" + fieldDataType + ", dataFormat=" + dataFormat
				+ ", maxLength=" + maxLength + ", minLength=" + minLength + ", createdOn=" + createdOn + ", createdBy="
				+ createdBy + ", updatedOn=" + updatedOn + ", updatedBy=" + updatedBy + ", correlationId="
				+ correlationId + ", uiid=" + uiid + ", permission=" + permissions + "]";
	}

}
