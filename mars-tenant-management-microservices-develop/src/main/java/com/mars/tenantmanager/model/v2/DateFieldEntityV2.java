package com.mars.tenantmanager.model.v2;

import java.io.Serial;
import java.io.Serializable;

import com.maximus.mars.crm.multitenant.model.Auditable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "DATE_FIELD")
public class DateFieldEntityV2 extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 4672523519231118690L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "DATE_FIELD_ID")
	private Long dateFieldId;

	@Column(name = "FIELD_ID")
	private Long fieldId;

	@Column(name = "KEYBOARD_INPUT_IND")
	private Boolean keyboardInput;

	@Column(name = "DISABLE_PAST_IND")
	private Boolean disablePast;

	@Column(name = "DISABLE_FUTURE_IND")
	private Boolean disableFuture;

	@Column(name = "MASKABLE_IND")
	private Boolean maskable;

	@Column(name = "DATE_MASK_VALUE")
	private Boolean maskValue;

	@Column(name = "DATE_DISPLAY_FORMAT")
	private String dateDisplayFormat;

	@Column(name = "MIN_DATE")
	private String minimumDate;

	@Column(name = "MAX_DATE")
	private String maximumDate;

	@Column(name = "MIN_DATE_ERROR_MSG")
	private String minDateErrorMessage;

	@Column(name = "MAX_DATE_ERROR_MSG")
	private String maxDateErrorMessage;

	@Column(name = "INVALID_DATE_ERROR_MSG")
	private String invalidDateMessage;

	@Column(name = "PAST_DATE_ERROR_MSG")
	private String pastDateMessage;

	@Column(name = "FUTURE_DATE_ERROR_MSG")
	private String futureDateMessage;

	@Column(name = "CORRELATION_ID")
	private String correlationId;

	@Column(name = "UIID")
	private String uiid;

}
