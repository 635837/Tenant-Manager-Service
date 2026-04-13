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
@Table(name = "GRID_COLUMN_PROPERTIES")
public class GridColumnPropertiesEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = -1043740612968184980L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "GRID_COLUMN_PROPERTY_ID")
	private Long gridColumnPropertyId;

	@Column(name = "GRID_COLUMN_ID")
	private Long gridColumnId;

	@Column(name = "PROPERTY_VALUE")
	private String value;

	@Column(name = "PROPERTY_POSITION")
	private Integer propertyPosition;

}
