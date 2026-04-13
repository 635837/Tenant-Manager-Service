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
@Table(name = "GRID_COLUMN_PROPERTIES")
public class GridColumnPropertiesEntityV2 extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 8182542698910179392L;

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
