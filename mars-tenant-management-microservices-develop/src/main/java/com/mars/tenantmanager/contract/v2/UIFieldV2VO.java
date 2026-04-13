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
public class UIFieldV2VO implements Serializable {

	@Serial
	private static final long serialVersionUID = 6483675953360573809L;

	private Long fieldId;

	private String name;

	private String key;

	private String fieldType;

	private Long templateId;

	private String config;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private List<UiPermissionsVO> permissions = Collections.synchronizedList(new ArrayList<>());

}
