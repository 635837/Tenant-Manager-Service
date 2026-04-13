package com.mars.tenantmanager.util;

import com.mars.tenantmanager.contract.MUser;
import com.maximus.mars.common.credentials.service.CredentialsService;
import com.maximus.mars.common.credentials.vo.MarsDBSecret;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.util.ReflectionTestUtils;

import javax.naming.NamingException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith({ MockitoExtension.class })
@AutoConfigureMockMvc
class ADAuthenticationTest {

	@InjectMocks
	ADAuthentication adAuthentication;

	@Mock
	CredentialsService credentialsService;

	@Mock
	ActiveDirectoryUtil activeDirectoryUtil;

	public void setupAdAuthentication() {

		ReflectionTestUtils.setField(adAuthentication, "secret", "secret");
		ReflectionTestUtils.setField(adAuthentication, "providerUrl", "ldap://UVACPMMDMC01INT.maxcorp.maximus:389");
		ReflectionTestUtils.setField(adAuthentication, "authenticationType", "simple");
		ReflectionTestUtils.setField(adAuthentication, "ldapContext", "com.sun.jndi.ldap.LdapCtxFactory");
	}

	@Test
	void activeDirectoryLookupTest() throws NamingException {

		setupAdAuthentication();
		MUser mUser = new MUser();
		mUser.setEmail("soumyammetagudli@maximus.com");
		mUser.setFirstName("Soumya");
		mUser.setLastName("testLastName");
		mUser.setStatus("Active");
		mUser.setAccountExpiry("2022");
		MarsDBSecret adSecret = new MarsDBSecret();
		adSecret.setUsername("userName");
		adSecret.setPassword("password");

		when(credentialsService.getCachedSecret("secret", false, MarsDBSecret.class)).thenReturn(adSecret);
		when(activeDirectoryUtil.lookUpAd(adAuthentication.getLdapEnv(), TenantManagerConstants.SEARCH_FILTER_EXPRESSION, "SVC_mars_user_6")).thenReturn(mUser);

		MUser user = adAuthentication.activeDirectoryLookup("SVC_mars_user_6");

		assertEquals("testLastName", user.getLastName());
	}

	@Test
	void activeDirectoryLookupByEmailTest() throws NamingException {

		setupAdAuthentication();
		MUser mUser = new MUser();
		mUser.setEmail("soumyammetagudli@maximus.com");
		mUser.setFirstName("Soumya");
		mUser.setLastName("testLastName");
		mUser.setStatus("Active");
		mUser.setEmployeeId("1234");
		mUser.setAccountExpiry("2022");
		MarsDBSecret adSecret = new MarsDBSecret();
		adSecret.setUsername("userName");
		adSecret.setPassword("password");

		when(credentialsService.getCachedSecret("secret", false, MarsDBSecret.class)).thenReturn(adSecret);
		when(activeDirectoryUtil.lookUpAd(adAuthentication.getLdapEnv(), TenantManagerConstants.SEARCH_FILTER_EXPRESSION_BY_EMAIL, "soumyammetagudli@maximus.com")).thenReturn(mUser);

		MUser user = adAuthentication.activeDirectoryLookupByEmail("soumyammetagudli@maximus.com");

		assertEquals("1234", user.getEmployeeId());
	}

}
