package com.mars.tenantmanager.model;

import com.maximus.mars.crm.multitenant.model.Auditable;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "BUSINESS_UNIT")
@Generated
public class BusinessUnitEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 4303176313127931152L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "BUSINESS_UNIT_ID")
	private Long businessUnitId;

	@Column(name = "PROJECT_ID")
	private Long projectId;

	@Column(name = "BUSINESS_UNIT_NAME")
	private String businessUnitName;

	@Column(name = "DESCRIPTION")
	private String description;

	@Column(name = "EFFECTIVE_START_DATE")
	private LocalDate effectiveStartDate;

	@Column(name = "EFFECTIVE_END_DATE")
	private LocalDate effectiveEndDate;

	@Transient
	private String businessUnitStatus;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "BUSINESS_UNIT_ID", insertable = false)
	private List<TeamEntity> teams;

	@Column(name = "MANAGER_ID")
	private Long managerId;

}
