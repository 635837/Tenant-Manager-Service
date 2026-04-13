package com.mars.tenantmanager.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/ngen")
public class PingController {

	@SuppressWarnings("SameReturnValue")
	@GetMapping(value = "/ping")
	public String ping() {

		return "{'status':'alive'}";
	}

}
