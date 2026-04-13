package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.domain.Page;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Setter
public class StaffSearchResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 557644424868708050L;

	private Page<UserVO> staffList;

}
