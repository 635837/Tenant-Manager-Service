package com.mars.tenantmanager.model;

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
@Table(name = "GRID")
@Generated
public class GridEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = -2586846057696938969L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "GRID_ID")
	private Long gridId;

	@Column(name = "KEY_IDENTIFIER")
	private String key;

	@Column(name = "SECTION_ID")
	private Long sectionId;

	@Column(name = "NAME")
	private String name;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "GRID_ID", insertable = false)
	private List<GridColumnEntity> columns;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "OBJECT_ID", insertable = false)
	private List<UiPermissionsEntity> permissions;

	@Override
	public String toString() {

		return "GridEntity [gridId=" + gridId + ", sectionId=" + sectionId + ", createdOn=" + getCreatedOn() + ", createdBy="
		        + getCreatedBy() + ", updatedOn=" + getUpdatedOn() + ", updatedBy=" + getUpdatedBy() + ", columns=" + columns
		        + ", permissions=" + permissions + "]";
	}

}
