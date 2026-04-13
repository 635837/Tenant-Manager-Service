package com.mars.tenantmanager.contract;

import lombok.Data;
import lombok.Generated;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Generated
public class ProjectNewConfigurationRequest implements Serializable {

	@Serial
	private static final long serialVersionUID = 3382775927444032916L;

	private Boolean overwrite;
	private String transactionType;
	private Long projectId;
	private List<PageNewVO> pages;
	private List<SectionNewVO> sections;
	private List<FieldNewVO> fields;
	private List<GridVO> grids;

}
