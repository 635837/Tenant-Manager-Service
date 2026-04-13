package com.mars.tenantmanager.contract.v2;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class UITemplateReqVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -3468798858330590095L;

	private String projectName;
	private String pageKey;
	private String templateKey;
	private Long roleId;

}
