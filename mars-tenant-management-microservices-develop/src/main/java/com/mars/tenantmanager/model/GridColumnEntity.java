package com.mars.tenantmanager.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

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
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "GRID_COLUMNS")
@Generated
public class GridColumnEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = -3869855959358196205L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "GRID_COLUMN_ID")
	private Long gridColumnId;

	@Column(name = "GRID_ID")
	private Long gridId;

	@Column(name = "UNIQUE_KEY")
	private String uniqueKey;

	@Column(name = "COLUMN_LABEL")
	private String columnLabel;

	@Column(name = "LABEL_SEPARATOR")
	private String separator;

	@Column(name = "CLICKABLE")
	private Boolean clickable;

	@Column(name = "COLUMN_DATA_TYPE")
	private String type;

	@Column(name = "COLUMN_SORT_ORDER")
	private String sortOrder;

	@Column(name = "COLUMN_POSITION")
	private Integer columnPosition;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "GRID_COLUMN_ID", insertable = false)
	private List<GridColumnPropertiesEntity> properties;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "OBJECT_ID", insertable = false)
	private List<UiPermissionsEntity> permissions;

}
