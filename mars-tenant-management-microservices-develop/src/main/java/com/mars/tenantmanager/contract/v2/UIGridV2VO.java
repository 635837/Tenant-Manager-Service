package com.mars.tenantmanager.contract.v2;

import com.mars.tenantmanager.contract.UiPermissionsVO;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Data
public class UIGridV2VO implements Serializable {

	@Serial
	private static final long serialVersionUID = 1502054234739909050L;

	private Long gridId;

	private String name;

	private String key;

	private Long templateId;

	private String config;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private List<UIGridColumnV2VO> gridColumns = Collections.synchronizedList(new ArrayList<>());

	private List<UiPermissionsVO> permissions = Collections.synchronizedList(new ArrayList<>());

}
