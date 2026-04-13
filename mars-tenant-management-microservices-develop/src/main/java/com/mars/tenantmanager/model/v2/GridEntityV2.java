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
@Table(name = "GRID")
public class GridEntityV2 extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 5822628475761131169L;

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

}
