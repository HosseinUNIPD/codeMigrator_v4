package com.kobil.ssms.utilities;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import org.apache.http.NameValuePair;
import org.apache.http.client.utils.URLEncodedUtils;

import com.nimbusds.jose.util.StandardCharset;

public class UrlComparer {
	public static final int OK = 0;
	public static final int ERR_SCHEME = 1;
	public static final int ERR_HOST = 2;
	public static final int ERR_PATH = 3;
	public static final int ERR_PORT = 4;
	public static final int ERR_QUERY = 5;
	public static final int ERR_EXCEPTION = 6;

	private static boolean hostIsCaseSensitive = true;
	private static boolean pathIsCaseSensitive = true;
	private static boolean queryStringKeysAreCaseSensitive = true;
	private static boolean queryStringValuesAreCaseSensitive = true;
	private static boolean schemeIsCaseSensitive = true;

	public static int urlsMatch(String url1, String url2) {
		try {
			if (Objects.equals(url1, url2)) {
				return OK;
			}

			URI uri1 = new URI(url1);
			URI uri2 = new URI(url2);

			// Compare scheme (http or https)
			if (stringsAreEqual(uri1.getScheme(), uri2.getScheme(), getSchemeIsCaseSensitive()) == false) {
				return ERR_SCHEME;
			}

			// Compare host
			if (stringsAreEqual(uri1.getHost(), uri2.getHost(), getHostIsCaseSensitive()) == false) {
				return ERR_HOST;
			}

			// Compare path
			if (stringsAreEqual(uri1.getPath(), uri2.getPath(), getPathIsCaseSensitive()) == false) {
				return ERR_PATH;
			}

			// Compare ports
			if (portsAreEqual(uri1, uri2) == false) {
				return ERR_PORT;
			}

			// Compare Query String Parameters
			Map<String, String> mapParams1 = getQueryStringParams(uri1);
			Map<String, String> mapParams2 = getQueryStringParams(uri2);
			if (mapsAreEqual(mapParams1, mapParams2, getQueryStringValuesAreCaseSensitive()) == false) {
				return ERR_QUERY;
			}

			return OK;
		} catch (Exception e) {
			e.printStackTrace();
			return ERR_EXCEPTION;
		}
	}

	private static Map<String, String> getQueryStringParams(URI uri) {
		Map<String, String> result = getListAsMap(URLEncodedUtils.parse(uri, StandardCharset.UTF_8), getQueryStringKeysAreCaseSensitive());
		return result;
	}

	private static boolean stringsAreEqual(String s1, String s2, boolean caseSensitive) {
		if (s1 == null || s2 == null) {
			if (s1 == s2) {
				return true;
			}

			return false;
		}

		if (caseSensitive) {
			return s1.equals(s2);
		}

		return s1.equalsIgnoreCase(s2);
	}

	private static boolean mapsAreEqual(Map<String, String> map1, Map<String, String> map2,
			boolean caseSensitiveValues) {
		if (map1.size() != map2.size()) {
			return false;
		}

		for (Map.Entry<String, String> entry : map1.entrySet()) {
			String key = entry.getKey();
			String map1value = entry.getValue();
			String map2value = map2.get(key);

			if (stringsAreEqual(map1value, map2value, caseSensitiveValues) == false) {
				System.out.println("values different for key " + key + ": " + map1value + " vs. " + map2value);
				return false;
			}
		}

		return true;
	}

	private static boolean portsAreEqual(URI uri1, URI uri2) {
		int port1 = uri1.getPort();
		int port2 = uri2.getPort();

		if (port1 == port2) {
			return true;
		}

		if (port1 == -1) {
			String scheme1 = (uri1.getScheme() == null ? "http" : uri1.getScheme()).toLowerCase();
			port1 = scheme1.equals("http") ? 80 : 443;
		}
		if (port2 == -1) {
			String scheme2 = (uri2.getScheme() == null ? "http" : uri2.getScheme()).toLowerCase();
			port2 = scheme2.equals("http") ? 80 : 443;
		}

		boolean result = (port1 == port2);
		return result;
	}

	protected static Map<String, String> getListAsMap(List<NameValuePair> list, boolean caseSensitiveKeys) {
		Map<String, String> result;

		if (caseSensitiveKeys) {
			result = new HashMap<String, String>();
		} else {
			result = new TreeMap<String, String>(String.CASE_INSENSITIVE_ORDER);
		}

		for (NameValuePair param : list) {
			if (caseSensitiveKeys) {
				if (result.containsKey(param.getName()) == false) {
					result.put(param.getName(), param.getValue());
				}
			} else {
				result.put(param.getName(), param.getValue());
			}
		}

		return result;
	}

	public static boolean getSchemeIsCaseSensitive() {
		return schemeIsCaseSensitive;
	}

	public void setSchemeIsCaseSensitive(boolean schemeIsCaseSensitive) {
		UrlComparer.schemeIsCaseSensitive = schemeIsCaseSensitive;
	}

	public static boolean getHostIsCaseSensitive() {
		return hostIsCaseSensitive;
	}

	public void setHostIsCaseSensitive(boolean hostIsCaseSensitive) {
		UrlComparer.hostIsCaseSensitive = hostIsCaseSensitive;
	}

	public static boolean getPathIsCaseSensitive() {
		return pathIsCaseSensitive;
	}

	public void setPathIsCaseSensitive(boolean pathIsCaseSensitive) {
		UrlComparer.pathIsCaseSensitive = pathIsCaseSensitive;
	}

	public static boolean getQueryStringKeysAreCaseSensitive() {
		return queryStringKeysAreCaseSensitive;
	}

	public void setQueryStringKeysAreCaseSensitive(boolean queryStringKeysAreCaseSensitive) {
		UrlComparer.queryStringKeysAreCaseSensitive = queryStringKeysAreCaseSensitive;
	}

	public static boolean getQueryStringValuesAreCaseSensitive() {
		return queryStringValuesAreCaseSensitive;
	}

	public void setQueryStringValuesAreCaseSensitive(boolean queryStringValuesAreCaseSensitive) {
		UrlComparer.queryStringValuesAreCaseSensitive = queryStringValuesAreCaseSensitive;
	}

}
