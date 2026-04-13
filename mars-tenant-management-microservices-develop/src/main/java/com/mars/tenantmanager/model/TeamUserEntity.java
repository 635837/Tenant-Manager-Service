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
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "TEAM_USER")
public class TeamUserEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = -321911637624643873L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "TEAM_USER_ID")
	private Long teamUserId;

	@Column(name = "TEAM_ID")
	private Long teamId;

	@Column(name = "USER_ID")
	private Long userId;

	@Column(name = "SUPERVISOR_FLAG")
	private boolean supervisorFlag;

	@Column(name = "EFFECTIVE_START_DATE")
	private LocalDate effectiveStartDate;

	@Column(name = "EFFECTIVE_END_DATE")
	private LocalDate effectiveEndDate;

}
