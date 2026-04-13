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
public class UIPageVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -1680247395719948425L;

	private Long pageId;

	private Long projectId;

	private String key;

	private String name;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private List<UITemplatesVO> templates = Collections.synchronizedList(new ArrayList<>());

	private List<UiPermissionsVO> permissions = Collections.synchronizedList(new ArrayList<>());

}
