package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class PermissionConfigurationRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = 4273638959245533271L;

	private String transactionType;

	private String userId;

	private Long roleId;

	private Long projectId;

	private String correlationId;

	private List<PageNewVO> pagePayload;

	private List<SectionNewVO> sectionPayload;

	private List<FieldNewVO> fieldPayload;

	private List<GridVO> gridPayload;

	private List<GridColumnVO> gridColumnPayload;

}
