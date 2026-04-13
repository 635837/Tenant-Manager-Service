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
@Table(name = "FIELDSV2")
public class UIFieldEntityV2 extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 6428317165239682673L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "FIELD_ID")
	private Long fieldId;

	@Column(name = "NAME")
	private String name;

	@Column(name = "KEY_IDENTIFIER")
	private String key;

	@Column(name = "FIELD_TYPE")
	private String fieldType;

	@Column(name = "TEMPLATE_ID")
	private Long templateId;

	@Column(name = "CONFIG")
	private String config;

}
