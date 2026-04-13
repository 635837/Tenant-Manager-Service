package com.mars.tenantmanager.model.uiconfig;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import com.mars.tenantmanager.model.UiPermissionsEntity;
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
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "PAGE")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "permissions")
public class PageNewEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 1638611976228030412L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PAGE_ID")
	private Long pageId;

	@Column(name = "PROJECT_ID")
	private Long projectId;

	@Column(name = "KEY_IDENTIFIER")
	private String key;

	@Column(name = "CORRELATION_ID")
	private String correlationId;

	@Column(name = "UIID")
	private String uiid;

	@Column(name = "NAME")
	private String name;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "PAGE_ID", insertable = false)
	private List<SectionNewEntity> sections;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	@JoinColumn(name = "OBJECT_ID", insertable = false)
	private List<UiPermissionsEntity> permissions;

}
