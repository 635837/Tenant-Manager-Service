package com.mars.tenantmanager.model;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

import com.maximus.mars.crm.multitenant.model.Auditable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "TEAM")
public class TeamEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 6892675868336352547L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "TEAM_ID")
	private Long teamId;

	@Column(name = "PROJECT_ID")
	private Long projectId;

	@Column(name = "TEAM_NAME")
	private String teamName;

	@Column(name = "DESCRIPTION")
	private String description;

	@Column(name = "EFFECTIVE_START_DATE")
	private LocalDate effectiveStartDate;

	@Column(name = "EFFECTIVE_END_DATE")
	private LocalDate effectiveEndDate;

	@Transient
	private String teamStatus;

	@Column(name = "BUSINESS_UNIT_ID")
	private Long businessUnitId;

}
