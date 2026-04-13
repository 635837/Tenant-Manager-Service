package com.mars.tenantmanager.model;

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
@Table(name = "TRANSACTIONS")
public class TransactionsEntity extends Auditable implements Serializable {

	@Serial
	private static final long serialVersionUID = 1932631531882961127L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "TRANSACTION_ID")
	private Long transactionId;

	@Column(name = "MODULE_NAME")
	private String moduleName;

	@Column(name = "TRANSACTION_TYPE")
	private String transactionType;

	@Column(name = "FILE_NAME")
	private String fileName;

	@Column(name = "CORELATION_ID")
	private String corelationId;

	@Column(name = "STATUS")
	private String status;

	@Column(name = "MESSAGE")
	private String message;

	@Column(name = "PROJECT_ID")
	private Long projectId;

}
