package com.mars.tenantmanager.model;

import com.maximus.mars.crm.multitenant.model.Auditable;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "PRODUCT")
@Generated
public class ProductEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 7565476080444059827L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PRODUCT_ID")
	private Long productId;

	@Column(name = "PRODUCT_NAME")
	private String productName;

	@Column(name = "PRODUCT_DESC")
	private String productDesc;

	@Column(name = "CORRELATION_ID")
	private String correlationId;

	@Column(name = "UIID")
	private String uiid;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JoinColumn(name = "PRODUCT_ID", insertable = false)
	private List<ProjectEntity> projectEntity;

}
