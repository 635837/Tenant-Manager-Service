package com.mars.tenantmanager.util;

import com.mars.tenantmanager.contract.MUser;
import com.maximus.mars.common.credentials.service.CredentialsService;
import com.maximus.mars.common.credentials.vo.MarsDBSecret;
import com.maximus.mars.contract.ErrorResponse;
import com.maximus.mars.contract.ValidationError;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.naming.Context;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.mars.tenantmanager.util.TenantManagerConstants.SEARCH_FILTER_EXPRESSION;
import static com.mars.tenantmanager.util.TenantManagerConstants.SEARCH_FILTER_EXPRESSION_BY_EMAIL;

@Service
@Slf4j
@RequiredArgsConstructor
public class ADAuthentication {

	private final CredentialsService credentialsService;

	private final ActiveDirectoryUtil activeDirectoryUtil;

	@Value("${maximus.ad.mars.secret}")
	private String secret;

	@Value("${maximus.ad.mars.provider.url}")
	private String providerUrl;

	@Value("${maximus.ad.mars.security.authentication.type}")
	private String authenticationType;

	@Value("${maximus.ad.mars.ldap.context}")
	private String ldapContext;

	private static final Pattern VALID_EMAIL_ADDRESS_REGEX = Pattern.compile(
			"^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,6}$", Pattern.CASE_INSENSITIVE);

	private static final String[] serviceAccounts = { "SVC_mars_user_1", "SVC_mars_user_2", "SVC_mars_user_3",
			"SVC_mars_user_4", "SVC_mars_user_5", "SVC_mars_user_6", "SVC_mars_user_7", "SVC_mars_user_8",
			"SVC_mars_user_9", "SVC_mars_user_10", "SVC_mars_user_11", "SVC_mars_user_12", "SVC_mars_tester_1",
			"SVC_mars_tester_2", "SVC_mars_tester_3", "SVC_mars_tester_4", "SVC_mars_tester_5", "SVC_mars_tester_6",
			"SVC_mars_tester_7" };

	public MUser activeDirectoryLookup(String user) {

		MUser returnUser = new MUser();

		if (!isValidUserId(user)) {

			errorResponse(returnUser, "employeeId", "Invalid maximus id");

			return returnUser;
		}

		// This exception should never occur as we are validating the user already. But it
		// is in place to fix Contrast security violation.
		if ((!user.matches("\\d+")) && !isServiceAccount(user)) {

			throw new IllegalArgumentException("User id has to be numeric");
		}

		try {

			returnUser = activeDirectoryUtil.lookUpAd(getLdapEnv(), SEARCH_FILTER_EXPRESSION, user);

		} catch (Exception ex) {

			log.error("In activeDirectoryLookup, unable to call ldap: {}", ExceptionUtils.getRootCauseMessage(ex));
			setErrorResponse(returnUser);
		}

		return returnUser;
	}

	public MUser activeDirectoryLookupByEmail(String maxEmail) {

		MUser returnUser = new MUser();

		if (!isValidEmail(maxEmail)) {

			errorResponse(returnUser, "maxEmail", "Invalid email format");

			return returnUser;
		}

		try {

			returnUser = activeDirectoryUtil.lookUpAd(getLdapEnv(), SEARCH_FILTER_EXPRESSION_BY_EMAIL, maxEmail);

		} catch (Exception ex) {

			log.error("unable to call ldap: {}", ExceptionUtils.getRootCauseMessage(ex));
			setErrorResponse(returnUser);
		}

		return returnUser;
	}

	private boolean isValidEmail(String maxEmail) {

		boolean validEmail = false;

		if (StringUtils.isNotBlank(maxEmail)) {

			Matcher matcher = VALID_EMAIL_ADDRESS_REGEX.matcher(maxEmail);

			if (matcher.find()) {

				validEmail = true;
			}

			if (!maxEmail.toLowerCase().endsWith("@maximus.com")) {

				validEmail = false;
			}
		}

		return validEmail;
	}

	protected Hashtable<String, String> getLdapEnv() { // NOSONAR

		MarsDBSecret adSecret = credentialsService.getCachedSecret(secret, false, MarsDBSecret.class);
		Hashtable<String, String> ldapEnv = new Hashtable<>(); // NOSONAR
		ldapEnv.put(Context.INITIAL_CONTEXT_FACTORY, ldapContext);
		ldapEnv.put(Context.PROVIDER_URL, providerUrl);
		ldapEnv.put(Context.SECURITY_AUTHENTICATION, authenticationType);
		ldapEnv.put(Context.SECURITY_PRINCIPAL, adSecret.getUsername());
		ldapEnv.put(Context.SECURITY_CREDENTIALS, adSecret.getPassword());

		return ldapEnv;
	}

	private boolean isValidUserId(String user) {

		boolean isValidUserId = isServiceAccount(user);

		if (!isValidUserId) {

			try {

				long number = Long.parseLong(user);

				if (number > 0) {

					isValidUserId = true;
				}

			} catch (NumberFormatException nfe) {

				log.error("Found exception {}", nfe.getLocalizedMessage());
			}
		}

		return isValidUserId;
	}

	private boolean isServiceAccount(String user) {

		boolean isServiceAccount = false;

		for (String accountName : serviceAccounts) {

			if (user.equalsIgnoreCase(accountName)) {

				isServiceAccount = true;
				break;
			}
		}

		return isServiceAccount;
	}

	private void setErrorResponse(MUser returnUser) {

		ErrorResponse response = new ErrorResponse();
		response.setErrorCode(TenantManagerConstants.STAFF_VALIDATION_CODE_5);
		returnUser.setErrorResponse(response);
	}

	private void errorResponse(MUser returnUser, String fieldName, String errorMessage) {

		List<ValidationError> validationList = new ArrayList<>();
		ValidationError validation = new ValidationError();
		validation.setFieldName(fieldName);
		validation.setValidationErrorCode(errorMessage);
		returnUser.setStatus(TenantManagerConstants.FAIL);
		validationList.add(validation);
		returnUser.setValidationList(validationList);
	}

}
