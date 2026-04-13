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
@Table(name = "GRID_COLUMNSV2")
public class UIGridColumnEntityV2 extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = -6181235949682796043L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "GRID_COLUMN_ID")
	private Long gridColumnId;

	@Column(name = "NAME")
	private String name;

	@Column(name = "KEY_IDENTIFIER")
	private String key;

	@Column(name = "CONFIG")
	private String config;

	@Column(name = "GRID_ID")
	private Long gridId;

}
