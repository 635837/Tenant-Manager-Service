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

@Entity
@Data
@EqualsAndHashCode(callSuper = false)
@Table(name = "GRID_COLUMNS")
public class GridColumnEntityV2 extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = -8115643364871605297L;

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

}
