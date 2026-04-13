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
@Table(name = "SECTION")
@Generated
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "permissions")
public class SectionEntity extends Auditable implements Serializable {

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

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "SECTION_ID", insertable = false)
	private List<FieldEntity> fields;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "OBJECT_ID", insertable = false)
	private List<UiPermissionsEntity> permissions;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "SECTION_ID", insertable = false)
	private List<DisplayLabelEntity> labels;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "SECTION_ID", insertable = false)
	private List<GridEntity> grids;

	@Override
	public String toString() {

		return "SectionEntity [sectionId=" + sectionId + ", pageId=" + pageId + ", key=" + key + ", createdOn="
		        + getCreatedOn() + ", createdBy=" + getCreatedBy() + ", updatedOn=" + getUpdatedOn() + ", updatedBy="
				+ getUpdatedBy() + ", correlationId=" + correlationId + ", uiid=" + uiid + ", icon=" + icon
				+ ", fields=" + fields + ", permissions=" + permissions + "]";
	}

}
