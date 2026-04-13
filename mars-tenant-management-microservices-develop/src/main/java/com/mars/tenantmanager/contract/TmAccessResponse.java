package com.mars.tenantmanager.contract;

import com.maximus.mars.contract.BaseResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.http.HttpHeaders;

import java.io.Serial;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
public class TmAccessResponse extends BaseResponse implements Serializable {

	@Serial
	private static final long serialVersionUID = 1325933086738663031L;

	private HttpHeaders accessToken;

	private User user;

	private StaffVO staff;

}
