package com.kobil.ssms.kernel.presentation.rest;

import static com.kobil.ssms.kernel.presentation.rest.RestConstants.LIST_DATA;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.USER_AFFILIATIONS;
import static com.kobil.ssms.kernel.presentation.rest.RestConstants.USER_DATA;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.kobil.ssms.kernel.logic.syncservice.list.dto.UserID;
import com.kobil.ssms.kernel.logic.tracing.TraceAttributesBuilder;
import com.kobil.ssms.kernel.presentation.rest.list.ListData;
import com.kobil.ssms.kernel.presentation.rest.list.ListID;
import com.kobil.ssms.kernel.presentation.rest.user.UserAffiliations;
import com.kobil.ssms.kernel.presentation.rest.user.UserData;

/**
 * Builder for tracing attributes for rest
 */
public class RestTraceAttributesBuilder extends TraceAttributesBuilder {

	private static final String TRACING_DELIMITER = ".";
	private static final String TRACING_TENANT_LOGIN_ID = TRACING_DELIMITER + "tenantId";
	private static final String TRACING_LISTID = TRACING_DELIMITER + "listId";
	private static final String TRACING_ATTR = TRACING_DELIMITER + "attributes";
	private static final String TRACING_CATEGORY = TRACING_DELIMITER + "category";
	private static final String TRACING_TYPE = TRACING_DELIMITER + "type";
	private static final String TRACING_USER_TYPE = TRACING_DELIMITER + "userType";
	private static final String TRACING_USERID = TRACING_DELIMITER + "userId";

	private static final String TRACING_CONTACT_LISTS_MEMBER = TRACING_DELIMITER + "contactListsMember";
	private static final String TRACING_CONTACT_LISTS_ACCESSOR = TRACING_DELIMITER + "contactListsAccessor";
	private static final String TRACING_CHAT_GROUPS_MEMBER = TRACING_DELIMITER + "chatGroupsMember";
	private static final String TRACING_BROADCAST_LISTS_MEMBER = TRACING_DELIMITER + "broadcastListsMember";
	private static final String TRACING_BROADCAST_LISTS_SENDER = TRACING_DELIMITER + "broadcastListsSender";

	private static final String TRACING_STATIC_ATTRIBUTES = TRACING_DELIMITER + "staticAttributes";

	public RestTraceAttributesBuilder() {
		super();
		prefix = RestConstants.TRACING_INPUT_PREFIX;
	}

	@Override
	public RestTraceAttributesBuilder add(String key, String value) {
		super.add(key, value);
		return this;
	}

	public RestTraceAttributesBuilder add(String key, List<UserID> users) {
		if (StringUtils.isNotBlank(key)) {
			key = prefix + key;
			if (users != null && !users.isEmpty()) {
				for (int i = 0; users.size() > i; i++) {
					UserID user = users.get(i);
					if (user != null) {
						attributes.put(key + i + TRACING_TENANT_LOGIN_ID, defaultIfEmpty(user.getEcoId()));
						attributes.put(key + i + TRACING_USERID, defaultIfEmpty(user.getUserId()));
					}
				}
			} else {
				attributes.put(key, defaultValue);
			}
		}
		return this;
	}

	public RestTraceAttributesBuilder add(String key, Map<String, String> value) {
		if (StringUtils.isNotBlank(key)) {
			String keyWithPrefix  = prefix + key;
			if (value != null && !value.isEmpty()) {
				value.forEach(
						(key1, value1) -> attributes.put(keyWithPrefix + TRACING_DELIMITER + key1, defaultIfEmpty(value1)));
			} else {
				attributes.put(keyWithPrefix, defaultValue);
			}
		}
		return this;
	}

	public RestTraceAttributesBuilder add(UserAffiliations userAffiliations) {
		String userAffiliationsKey = prefix + USER_AFFILIATIONS;
		if (userAffiliations != null) {
			fillListIDAttributes(userAffiliationsKey + TRACING_CONTACT_LISTS_MEMBER,
					userAffiliations.getContactListsMember());
			fillListIDAttributes(userAffiliationsKey + TRACING_CONTACT_LISTS_ACCESSOR,
					userAffiliations.getContactListsAccessor());
			fillListIDAttributes(userAffiliationsKey + TRACING_CHAT_GROUPS_MEMBER,
					userAffiliations.getChatGroupsMember());
			fillListIDAttributes(userAffiliationsKey + TRACING_BROADCAST_LISTS_MEMBER,
					userAffiliations.getBroadcastListsMember());
			fillListIDAttributes(userAffiliationsKey + TRACING_BROADCAST_LISTS_SENDER,
					userAffiliations.getBroadcastListsSender());
		} else {
			attributes.put(userAffiliationsKey, defaultValue);
		}
		return this;
	}

	public RestTraceAttributesBuilder add(ListData listData) {
		String listDataKey = prefix + LIST_DATA;
		if (listData != null) {
			attributes.put(listDataKey + TRACING_TYPE, defaultIfEmpty(listData.getType()));
			attributes.put(listDataKey + TRACING_CATEGORY, defaultIfEmpty(listData.getCategory()));

			if (listData.getAttributes() != null && !listData.getAttributes().isEmpty()) {
				listData.getAttributes().forEach((key, value) -> attributes
						.put(listDataKey + TRACING_ATTR + TRACING_DELIMITER + key,
								defaultIfEmpty(value)));
			} else {
				attributes.put(listDataKey + TRACING_ATTR, defaultValue);
			}
		} else {
			attributes.put(listDataKey, defaultValue);
		}
		return this;
	}

	public RestTraceAttributesBuilder add(UserData userData) {
		String userDataKey = prefix + USER_DATA;
		if (userData != null) {
			attributes.put(userDataKey + TRACING_USER_TYPE, defaultIfEmpty(userData.getUserType()));

			if (userData.getStaticAttributes() != null && !userData.getStaticAttributes().isEmpty()) {
				userData.getStaticAttributes().forEach((key, value) -> attributes
						.put(userDataKey + TRACING_STATIC_ATTRIBUTES + TRACING_DELIMITER + key,
								defaultIfEmpty(value)));
			} else {
				attributes.put(userDataKey + TRACING_STATIC_ATTRIBUTES,
						defaultValue);
			}
		} else {
			attributes.put(userDataKey, defaultValue);
		}
		return this;
	}

	private void fillListIDAttributes(String valueName, List<ListID> listIDs) {
		if (listIDs != null && !listIDs.isEmpty()) {
			for (int i = 0; listIDs.size() > i; i++) {
				ListID listID = listIDs.get(i);
				if (listID != null) {
					attributes.put(valueName + i + TRACING_TENANT_LOGIN_ID,
							defaultIfEmpty(listID.getEcoId()));
					attributes.put(valueName + i + TRACING_LISTID,
							defaultIfEmpty(listID.getListId()));
				}
			}
		} else {
			attributes.put(valueName, defaultValue);
		}
	}
}
