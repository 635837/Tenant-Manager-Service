package com.mars.tenantmanager.contract.v2;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class UIPermissionConfigurationRequestV2 implements Serializable {

	@Serial
	private static final long serialVersionUID = 7075408930666727929L;

	private String transactionType;
	private String userId;
	private Long roleId;
	private Long projectId;
	private String correlationId;
	private List<UIPageVO> pageV2Payload;
	private List<UITemplatesVO> templateV2Payload;
	private List<UIFieldV2VO> fieldV2Payload;
	private UIGridV2VO gridV2Payload;
	private List<UIGridColumnV2VO> gridColumnV2Payload;

}
