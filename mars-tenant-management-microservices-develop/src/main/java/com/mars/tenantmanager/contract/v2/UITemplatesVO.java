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
public class UITemplatesVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -5343879345958335080L;

	private Long templateId;

	private Long pageId;

	private String key;

	private String name;

	private String templateType;

	private String config;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private List<UiPermissionsVO> permissions = Collections.synchronizedList(new ArrayList<>());

	private List<UIFieldV2VO> fields = Collections.synchronizedList(new ArrayList<>());

	private UIGridV2VO grid;

}
