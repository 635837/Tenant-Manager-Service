package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class TaskTemplateConfig implements Serializable {

	@Serial
	private static final long serialVersionUID = -3606882896510854472L;

	private String content;

	private Boolean status;

	private String errorMessage;

}
