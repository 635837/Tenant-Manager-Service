package com.mars.tenantmanager.model.v2;

import java.io.Serial;
import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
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
@Table(name = "SECTION")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "permissions")
public class SectionEntityV2 extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 7549237485728594428L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "SECTION_ID")
	private Long sectionId;

	@Column(name = "PAGE_ID")
	private Long pageId;

	@Column(name = "KEY_IDENTIFIER")
	private String key;

	@Column(name = "CORRELATION_ID")
	private String correlationId;

	@Column(name = "UIID")
	private String uiid;

	@Column(name = "ICON")
	private String icon;

	@Column(name = "NAME")
	private String name;

}
