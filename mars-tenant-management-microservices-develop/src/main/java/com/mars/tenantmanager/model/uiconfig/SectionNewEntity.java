package com.mars.tenantmanager.model.uiconfig;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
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
@Table(name = "SECTION")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "permissions")
public class SectionNewEntity extends Auditable implements Serializable {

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

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "SECTION_ID", insertable = false)
	private List<FieldNewEntity> fields;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "OBJECT_ID", insertable = false)
	private List<UiPermissionsEntity> permissions;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "SECTION_ID", insertable = false)
	private List<DisplayLabelEntity> labels;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "SECTION_ID", insertable = false)
	private List<GridNewEntity> grids;

}
