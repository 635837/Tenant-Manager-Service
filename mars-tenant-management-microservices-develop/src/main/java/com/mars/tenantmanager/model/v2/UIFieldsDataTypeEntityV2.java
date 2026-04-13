package com.mars.tenantmanager.model.v2;

import java.io.Serial;
import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;
import com.maximus.mars.crm.multitenant.model.Auditable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "FIELDV2_REPO")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class)
public class UIFieldsDataTypeEntityV2 extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 8708106088063642276L;

	@Id
	@Column(name = "FIELD_TYPE")
	private String type;

	@Column(name = "KEY_IDENTIFIER")
	private String key;

	@Column(name = "CONFIG")
	private String config;

}
