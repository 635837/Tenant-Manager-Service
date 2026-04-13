package com.mars.tenantmanager.contract;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Data
public class GridVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 607403891601650868L;

	private Long gridId;

	private Long sectionId;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String key;

	private String name;

	private List<GridColumnVO> columns = Collections.synchronizedList(new ArrayList<>());

	private List<UiPermissionsVO> permissions = Collections.synchronizedList(new ArrayList<>());

}
