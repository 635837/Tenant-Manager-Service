package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class ConfigDeleteVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -8737912103626879494L;

	private String transactionType;
	private Long projectId;
	private List<ConfigDataVO> configData;

}
