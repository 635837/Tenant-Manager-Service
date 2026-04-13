package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.List;

@Data
public class SectionConfigVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 586299292488839194L;

	private Long sectionId;

	private Long pageId;

	private String key;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String correlationId;

	private String uiid;

	private String icon;

	private List<UiPermissionsVO> permissions;

	private String name;

}
