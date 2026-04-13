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
@Table(name = "DISPLAY_LABEL")
public class DisplayLabelEntityV2 extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 223390059310795546L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "DISPLAY_LABEL_ID")
	private Long displayLabelId;

	@Column(name = "SECTION_ID")
	private Long sectionId;

	@Column(name = "FIELD_ID")
	private Long fieldId;

	@Column(name = "LANGUAGE_CD")
	private String languageCode;

	@Column(name = "VALUE")
	private String value;

	@Column(name = "ADDITIONAL_LABEL")
	private String additionalLabel;

}
