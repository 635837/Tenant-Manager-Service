package com.mars.tenantmanager.util;

import com.mars.tenantmanager.contract.MUser;
import com.maximus.mars.contract.ValidationError;
import com.maximus.mars.crm.multitenant.service.DateTimeProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.naming.NamingEnumeration;
import javax.naming.NamingException;
import javax.naming.directory.Attribute;
import javax.naming.directory.Attributes;
import javax.naming.directory.SearchControls;
import javax.naming.directory.SearchResult;
import javax.naming.ldap.InitialLdapContext;
import javax.naming.ldap.LdapContext;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.List;

import static com.mars.tenantmanager.util.TenantManagerConstants.ACCOUNT_EXPIRY;
import static com.mars.tenantmanager.util.TenantManagerConstants.EMAIL;
import static com.mars.tenantmanager.util.TenantManagerConstants.FIRST_NAME;
import static com.mars.tenantmanager.util.TenantManagerConstants.LAST_NAME;
import static com.mars.tenantmanager.util.TenantManagerConstants.USER_ID;

@Service
@Slf4j
public class ActiveDirectoryUtil {

	public MUser lookUpAd(Hashtable<String, String> ldapEnv, String searchFilter, String value)
			throws NamingException { // NOSONAR

		MUser returnUser = new MUser();

		try {

			LdapContext ctxGC = new InitialLdapContext(ldapEnv, null);
			NamingEnumeration<SearchResult> answer = ctxGC.search(TenantManagerConstants.SEARCH_BASE, searchFilter,
					new String[] { value }, getSearchControls());
			returnUser.setStatus(
					TenantManagerConstants.FAIL); // set the status to fail before lookup, so that if lookup
			// doesn't return any user, status will reflect it.

			while (answer.hasMoreElements()) {

				SearchResult sr = answer.next();
				Attributes attrs = sr.getAttributes();

				if (attrs != null) {

					NamingEnumeration<? extends Attribute> ne = attrs.getAll();

					while (ne.hasMore()) {

						Attribute attr = ne.next();
						setUserAttributes(attr, returnUser);
					}

					ne.close();
				}

				boolean expiredDate;

				if (!returnUser.getAccountExpiry().equals("0")) {

					expiredDate = convertToDate(returnUser.getAccountExpiry());

				} else {

					expiredDate = true;
				}

				if (!expiredDate) {

					errorResponse(returnUser);

				} else {

					setSuccessResponse(returnUser);
				}

				break;
			}
		} catch (Exception e) {

			log.error("Error while looking up user for {}", value, e);
			throw e;
		}

		return returnUser;
	}

	private SearchControls getSearchControls() {

		SearchControls searchControls = new SearchControls();
		searchControls.setReturningAttributes(getReturnedAttributes());
		searchControls.setSearchScope(SearchControls.SUBTREE_SCOPE);

		return searchControls;
	}

	private void setUserAttributes(Attribute attr, MUser returnUser) throws NamingException {

		log.info("attr ID = {} {} ", attr.getID(), attr.get());

		if (EMAIL.equalsIgnoreCase(attr.getID())) {

			returnUser.setEmail((String) attr.get());

		} else if (FIRST_NAME.equalsIgnoreCase(attr.getID())) {

			returnUser.setFirstName((String) attr.get());

		} else if (LAST_NAME.equalsIgnoreCase(attr.getID())) {

			returnUser.setLastName((String) attr.get());

		} else if (ACCOUNT_EXPIRY.equalsIgnoreCase(attr.getID())) {

			returnUser.setAccountExpiry((String) attr.get());

		} else if (USER_ID.equalsIgnoreCase(attr.getID())) {

			returnUser.setEmployeeId((String) attr.get());
		}
	}

	private void setSuccessResponse(MUser returnUser) {

		List<ValidationError> validationList = new ArrayList<>();
		ValidationError validation = new ValidationError();
		validation.setValidationErrorCode(TenantManagerConstants.ACCOUNT_NOT_EXPIRED);
		returnUser.setStatus(TenantManagerConstants.SUCCESS);
		validationList.add(validation);
		returnUser.setValidationList(validationList);
	}

	private void errorResponse(MUser returnUser) {

		List<ValidationError> validationList = new ArrayList<>();
		ValidationError validation = new ValidationError();
		validation.setValidationErrorCode(TenantManagerConstants.ACCOUNT_EXPIRED);
		returnUser.setStatus(TenantManagerConstants.FAIL);
		validationList.add(validation);
		returnUser.setValidationList(validationList);
	}

	private String[] getReturnedAttributes() {

		return new String[] { LAST_NAME, FIRST_NAME, EMAIL, ACCOUNT_EXPIRY, USER_ID };
	}

	private boolean convertToDate(String accountExpiry) {

		boolean s;
		long nanoSeconds = Long.parseLong(accountExpiry);
		long mills = (nanoSeconds / 10000000);
		long unix = (((1970 - 1601) * 365) - 3 + ((1970 - 1601) / 4)) * 86400L;
		long timeStamp = mills - unix;
		Instant instant = Instant.ofEpochMilli(timeStamp * 1000L);
		ZonedDateTime date = ZonedDateTime.ofInstant(instant, ZoneOffset.UTC);
		ZonedDateTime sysDate = DateTimeProvider.get().timeNow().withZoneSameInstant(ZoneOffset.UTC);
		log.info("date={}", date);
		log.info("sysDate={}", sysDate);
		log.info("date comparison={}", date.compareTo(sysDate));
		s = date.compareTo(sysDate) > 0;

		return s;
	}

}
