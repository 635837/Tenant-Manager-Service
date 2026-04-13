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
@Table(name = "TEMPLATES")
public class UITemplatesEntityV2 extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 9034355087754411151L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "TEMPLATE_ID")
	private Long templateId;

	@Column(name = "PAGE_ID")
	private Long pageId;

	@Column(name = "KEY_IDENTIFIER")
	private String key;

	@Column(name = "NAME")
	private String name;

	@Column(name = "TEMPLATE_TYPE")
	private String templateType;

	@Column(name = "CONFIG")
	private String config;

}
