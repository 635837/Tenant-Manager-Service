package com.mars.tenantmanager.contract;

import lombok.Data;
import lombok.Generated;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Data
@Generated
public class PageNewVO implements Serializable {

	@Serial
	private static final long serialVersionUID = 721912697307616876L;

	private Long pageId;

	private Long projectId;

	private String key;

	private ZonedDateTime createdOn;

	private String createdBy;

	private ZonedDateTime updatedOn;

	private String updatedBy;

	private String correlationId;

	private String uiid;

	private List<SectionNewVO> sections = Collections.synchronizedList(new ArrayList<>());

	private List<UiPermissionsVO> permissions = Collections.synchronizedList(new ArrayList<>());

	private String transactionType;

	private String name;

}
