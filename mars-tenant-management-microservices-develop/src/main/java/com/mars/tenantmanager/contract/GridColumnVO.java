package com.mars.tenantmanager.contract;

import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class GridColumnVO implements Serializable {

	@Serial
	private static final long serialVersionUID = -9036309757745261943L;

	private Long gridColumnId;

	private Long gridId;

	private String uniqueKey;

	private String columnLabel;

	private String separator;

	private Boolean clickable;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String type;

	private String sortOrder;

	private Integer columnPosition;

	private List<GridColumnPropertiesVO> properties = new ArrayList<>();

	private List<UiPermissionsVO> permissions = Collections.synchronizedList(new ArrayList<>());

}
