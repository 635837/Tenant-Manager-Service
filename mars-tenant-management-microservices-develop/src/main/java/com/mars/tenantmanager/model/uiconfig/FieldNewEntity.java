package com.mars.tenantmanager.model.uiconfig;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import com.mars.tenantmanager.model.DateFieldEntity;
import com.mars.tenantmanager.model.DisplayLabelEntity;
import com.mars.tenantmanager.model.UiPermissionsEntity;
import com.maximus.mars.crm.multitenant.model.Auditable;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "FIELDS")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "permissions")
public class FieldNewEntity extends Auditable implements Serializable {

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

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "FIELD_ID", insertable = false)
	private List<DisplayLabelEntity> labels;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "FIELD_ID", insertable = false)
	private List<DateFieldEntity> dateConfig;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "OBJECT_ID", insertable = false)
	private List<UiPermissionsEntity> permissions;

}
