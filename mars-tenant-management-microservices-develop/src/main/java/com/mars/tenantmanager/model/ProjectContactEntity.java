package com.mars.tenantmanager.model;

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

@SuppressWarnings("serial")
@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "PROJECT_CONTACT")
public class ProjectContactEntity extends Auditable implements Serializable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PROJECT_CONTACT_ID")
	private Long projectContactId;

	@Column(name = "PROJECT_ID")
	private Long projectId;

	@Column(name = "PROJECT_ROLE")
	private String projectRole;

	@Column(name = "CONTACT_FNAME")
	private String contactFirstName;

	@Column(name = "CONTACT_LNAME")
	private String contactLastName;

	@Column(name = "CONTACT_MNAME")
	private String contactMiddleName;

	@Column(name = "CONTACT_PHONE_NUM")
	private String contactPhoneNumber;

	@Column(name = "CONTACT_EMAIL")
	private String contactEmail;

	@Column(name = "CORRELATION_ID")
	private String correlationId;

	@Column(name = "UIID")
	private String uiid;

}
