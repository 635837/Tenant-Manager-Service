package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class ExportConfigVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 7393385668207763834L;

	Long projectId;

	String moduleName;

	String transactionId;

	String userId;

	String fileName;

	String transactionType;

	String message;

	String status;

}
