package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class TransactionsRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = -3402600078195107043L;

	private Long transactionId;

	private String moduleName;

	private String transactionType;

	private String userId;

	private String fileName;

}
