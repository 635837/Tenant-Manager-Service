package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Data
public class SectionNewVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -481595404538017104L;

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

	private List<UiPermissionsVO> permissions = Collections.synchronizedList(new ArrayList<>());

	private List<FieldNewVO> fields = Collections.synchronizedList(new ArrayList<>());

	private List<DisplayLabelVO> labels = Collections.synchronizedList(new ArrayList<>());

	private List<GridVO> grids = Collections.synchronizedList(new ArrayList<>());

	private String name;

}
