package com.mars.tenantmanager.contract;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommonResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = -5092372229746293943L;

	private String value;

	private Long id;

}
