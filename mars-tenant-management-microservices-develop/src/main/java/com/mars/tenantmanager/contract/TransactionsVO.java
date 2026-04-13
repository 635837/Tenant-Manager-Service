package com.mars.tenantmanager.contract;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;

import lombok.Data;

@Data
public class TransactionsVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 7310744022729366372L;

	private Long transactionId;

	private String moduleName;

	private String transactionType;

	private String fileName;

	private String corelationId;

	private String status;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String message;

	private Long projectId;

}
