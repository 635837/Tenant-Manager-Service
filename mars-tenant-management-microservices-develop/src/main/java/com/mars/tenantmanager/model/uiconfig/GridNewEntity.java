package com.mars.tenantmanager.model.uiconfig;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

import com.mars.tenantmanager.model.GridColumnEntity;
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
@Table(name = "GRID")
public class GridNewEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = -2818236946746150996L;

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

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "GRID_ID", insertable = false)
	private List<GridColumnEntity> columns;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "OBJECT_ID", insertable = false)
	private List<UiPermissionsEntity> permissions;

}
