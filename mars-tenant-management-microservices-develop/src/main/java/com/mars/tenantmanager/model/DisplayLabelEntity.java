package com.mars.tenantmanager.model;

import com.maximus.mars.crm.multitenant.model.Auditable;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
@Entity
@Table(name = "DISPLAY_LABEL")
public class DisplayLabelEntity extends Auditable implements Serializable {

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
