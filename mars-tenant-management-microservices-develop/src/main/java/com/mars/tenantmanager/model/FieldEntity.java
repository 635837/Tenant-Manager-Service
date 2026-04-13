package com.mars.tenantmanager.model;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import com.maximus.mars.crm.multitenant.model.Auditable;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "FIELDS")
@Generated
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "permissions")
public class FieldEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 3927190398159681484L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "FIELD_ID")
	private Long fieldId;

	@Column(name = "SECTION_ID")
	private Long sectionId;

	@Column(name = "KEY_IDENTIFIER")
	private String key;

	@Column(name = "FIELD_TYPE")
	private String type;

	@Column(name = "FIELD_DATA_TYPE")
	private String fieldDataType;

	@Column(name = "DATA_FORMAT")
	private String dataFormat;

	@Column(name = "MAX_LENGTH")
	private Long maxLength;

	@Column(name = "MIN_LENGTH")
	private Long minLength;

	@Column(name = "REQUIRED_IND")
	private Boolean required;

	@Column(name = "MIN_LENGTH_ERROR_MSG")
	private String minLengthErrorMsg;

	@Column(name = "FORMAT_ERROR_MSG")
	private String formatErrorMsg;

	@Column(name = "HELPER_TEXT")
	private String helperText;

	@Column(name = "REQ_ERROR_MSG")
	private String requiredErrorMsg;

	@Column(name = "CORRELATION_ID")
	private String correlationId;

	@Column(name = "UIID")
	private String uiid;

	@Column(name = "ICON")
	private String icon;

	@Column(name = "MASK_FIELD")
	private Long maskField;

	@Column(name = "NAME")
	private String name;

	@Column(name = "REQUIRED_IF_VALUE_ENTERED")
	private Boolean requiredIfValueEntered;

	@Column(name = "DEPENDENT_FIELDS")
	private String dependentFields;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "FIELD_ID", insertable = false)
	private List<DisplayLabelEntity> labels;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "FIELD_ID", insertable = false)
	private List<DateFieldEntity> dateConfig;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "OBJECT_ID", insertable = false)
	private List<UiPermissionsEntity> permissions;


	@Override
	public String toString() {

		return "FieldEntity [fieldId=" + fieldId + ", sectionId=" + sectionId + ", key=" + key + ", type=" + type
		        + ", fieldDataType=" + fieldDataType + ", dataFormat=" + dataFormat + ", maxLength=" + maxLength
		        + ", minLength=" + minLength + ", required=" + required + ", minLengthErrorMsg=" + minLengthErrorMsg
		        + ", formatErrorMsg=" + formatErrorMsg + ", helperText=" + helperText + ", requiredErrorMsg="
		        + requiredErrorMsg + ", createdOn=" + getCreatedOn() + ", createdBy=" + getCreatedBy() + ", updatedOn="
		        + getUpdatedOn() + ", updatedBy=" + getUpdatedBy() + ", correlationId=" + correlationId + ", uiid=" + uiid
		        + ", maskField=" + maskField + ", labels=" + labels + ", dateConfig=" + dateConfig + ", permissions="
		        + permissions + "]";
	}

}
