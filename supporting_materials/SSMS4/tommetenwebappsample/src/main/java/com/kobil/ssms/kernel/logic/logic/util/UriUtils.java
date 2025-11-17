package com.kobil.ssms.kernel.logic.logic.util;

import java.io.ByteArrayOutputStream;
import java.io.UnsupportedEncodingException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A class containing utility functions for working with URIs. At the moment, this limits to escaping user input URIs
 * according to RFC 2396 and RFC 3986.
 *
 * @author Johannes Leupold
 */
public abstract class UriUtils {
	protected static class UriPartEscapeBuffer {
		private byte[] bytes;
		private int cursor = 0;
		private boolean changed = false;

		private ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();

		public UriPartEscapeBuffer(String part) {
			bytes = part.getBytes(StandardCharsets.UTF_8);
		}

		public void consume() {
			consume(1);
		}

		public void consume(int num) {
			if (cursor + num > bytes.length) {
				throw new IllegalStateException("Trying to consume " + num + " bytes but there are only "
						+ (bytes.length - cursor) + " left.");
			}
			for (int i = 1; i <= num; ++i) {
				// write byte to output buffer unchanged and advance cursor
				outputBuffer.write(bytes[cursor++]);
			}
		}

		public void replace(int b) {
			if (cursor == bytes.length) {
				throw new IllegalStateException("There are no bytes left.");
			}
			// Set change flag, if applicable
			if (b != current()) {
				changed = true;
			}
			outputBuffer.write(b);
			// consume current byte
			cursor++;
		}

		public void escape() {
			changed = true;
			// % to indicate escaped character
			outputBuffer.write('%');
			// convert character to its 2-digit hex representation
			outputBuffer.write(Character.toUpperCase(Character.forDigit((bytes[cursor] >> 4) & 0xF, 16)));
			outputBuffer.write(Character.toUpperCase(Character.forDigit(bytes[cursor] & 0xF, 16)));
			// consume current byte
			cursor++;
		}

		public boolean finished() {
			return cursor == bytes.length;
		}

		public int remaining() {
			return bytes.length - cursor;
		}

		public byte current() {
			if (cursor == bytes.length) {
				throw new IllegalStateException("There are no bytes left.");
			}
			return bytes[cursor];
		}

		public boolean changed() {
			return changed;
		}

		public byte[] lookahead(int count) {
			if (count < 1) {
				throw new IllegalArgumentException("Must at least look 1 byte ahead.");
			}
			if (cursor + count > bytes.length - 1) {
				throw new IllegalStateException("Trying to look " + count + " bytes ahead but there are only "
						+ (bytes.length - cursor - 1) + " left.");
			}

			return Arrays.copyOfRange(bytes, cursor + 1, cursor + count + 1);
		}

		public String get() {
			if (cursor != bytes.length) {
				throw new IllegalStateException("There are " + (bytes.length - cursor) + " unprocessed bytes left.");
			}

			return new String(outputBuffer.toByteArray(), StandardCharsets.UTF_8);
		}
	}

	/**
	 * See {@link UriUtils#encode(URI)}.
	 *
	 * @param url an URI string which may be not escaped
	 * @return the escaped URI string
	 * @throws MalformedURLException if the string wasn't a valid URL
	 */
	public static String encode(String url) throws URISyntaxException, MalformedURLException {
		assert url != null;
		// Use java.net.URL to split the URL string in its respective building blocks:
		return encode(new URL(url)).toString();
	}

	/**
	 * See {@link UriUtils#encode(URI)}.
	 *
	 * @param url an URL
	 * @return a new, escaped URL
	 * @throws URISyntaxException if the URL doesn't contain a valid URI
	 * @throws MalformedURLException if the escaped URI isn't a valid URL anymore
	 */
	public static URL encode(URL url) throws URISyntaxException, MalformedURLException {
		assert url != null;
		// This line escapes already escaped characters and allows umlauts (as non-ASCII characters are allowed in
		// RFC 2396). However, it takes care of creating a valid URI syntax, which can in turn be used in its decoded
		// form (reversing the unintended encodings) as a basis for our URI escaper
		// We cannot simply use url.toURI(), because if the URL isn't already escaped, this would throw an
		// URISyntaxException
		URI validUri = new URI(url.getProtocol(), null, url.getHost(), url.getPort(), url.getPath(),
				url.getQuery(), url.getRef());
		return encode(validUri).toURL();
	}

	/**
	 * Encodes the path, query and fragment parts of the given URI, i.e. escapes forbidden characters. Already escaped
	 * characters won't be escaped again (i.e. the % sign will be kept), only the hex notation will be transformed to
	 * upper case.
	 *
	 * @param uri the URI to escape
	 * @return a new, escaped URI
	 * @throws URISyntaxException if the escaping of invalid characters created a malformed URI
	 */
	public static URI encode(URI uri) throws URISyntaxException {
		assert uri != null;

		String protocol = uri.getScheme();
		String host = uri.getHost();
		int port = uri.getPort();
		String path = encodePath(uri.getPath());
		String query = encodeQuery(uri.getQuery());
		String fragment = encodeFragment(uri.getFragment());

		StringBuilder uriBuilder = new StringBuilder();
		uriBuilder.append(protocol + "://" + host);
		if (port > 0) {
			uriBuilder.append(":" + port);
		}
		uriBuilder.append(path);
		if (query != null) {
			uriBuilder.append("?" + query);
		}
		if(fragment != null) {
			uriBuilder.append("#" + fragment);
		}

		// We need to use the new URI(String) here, as the creation from the individual components would again
		// do escaping of our previously created % characters
		URI result = new URI(uriBuilder.toString());
		return result;
	}

	/**
	 * Encodes a string as the path part of an URI.
	 * @param path
	 * @return
	 */
	public static String encodePath(String path) {
		assert path != null;
		return encodeUriPart(path, UriUtils::isAllowedInPath);
	}

	/**
	 * Encodes a string as the query part of an URI.
	 * @param query
	 * @return
	 */
	public static String encodeQuery(String query) {
		if (query == null)
			return query;

		Stream<String> queryParams = Stream.of(query.split("&"));
		String results = queryParams.map(p -> p.split("=", 2))
				.map(p -> {
					if (p.length == 2) {
						p[1] = encodeUriPart(p[1], UriUtils::isAllowedInQuery);
					}
					return p;
				})
				.map(p -> p.length == 2 ? p[0] + "=" + p[1] : p[0]).collect(Collectors.joining("&"));
		return results;
	}

	/**
	 * Encodes a string as the fragment part of an URI.
	 * @param fragment
	 * @return
	 */
	public static String encodeFragment(String fragment) {
		if (fragment == null)
			return fragment;
		return encodeUriPart(fragment, UriUtils::isAllowedInFragment);
	}

	/**
	 * Encodes all forward slashes in string. This is necessary in case the fragment is not considered as part of the
	 * URL, that's why we can not use the standard class URLEncoder or
	 * @param fragment
	 * @return
	 */
	public static String encodeSlashes(String fragment) {
		if (fragment == null)
			return fragment;
		return fragment.replaceAll("/", "%2f");
	}
	
	/**
	 * Decodes all forward slashes in string. This is necessary in case the fragment is not considered as part of the
	 * URL, that's why we can not use the standard class URLEncoder or
	 * @param fragment
	 * @return
	 */
	public static String decodeSlashes(String fragment) {
		if (fragment == null)
			return fragment;
		return fragment.replaceAll("%2f", "/");
	}
	
	/**
     * Translates a string into {@code application/x-www-form-urlencoded}
     * format using a UTF-8 encoding scheme. This method uses the
     * supplied encoding scheme to obtain the bytes for unsafe
     * characters.
	 * @param fragment {@code String} to be translated.
     * @return  the translated {@code String}.
     * @exception  UnsupportedEncodingException
     *             If the encoding "UTF-8" is not supported
	 */
	public static String urlEncode(String fragment) throws UnsupportedEncodingException {
		if (fragment == null) {
			return fragment;
		}

		//URLEncoder.encode converted the space character into a plus sign. After that, we replace them with the code "%20"
		//It is necessary for correct decoding of the space character with different URL decoders 
		return URLEncoder.encode(fragment, StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
	}

	protected static String encodeUriPart(String input, Function<Byte, Boolean> allowedFilter) {
		UriPartEscapeBuffer buffer = new UriPartEscapeBuffer(input);

		while (!buffer.finished()) {
			byte current = buffer.current();

			if (allowedFilter.apply(current)) {
				// no special char, consume
				buffer.consume();
			} else if (current == '%') {
				// special treatment to avoid double-escaping already escaped URIs
				if (buffer.remaining() < 3) {
					// cannot be an escape sequence, too less bytes left
					buffer.escape();
				} else {
					byte[] lookahead = buffer.lookahead(2);
					boolean isHexNumber = isHex(lookahead[0]) && isHex(lookahead[1]);

					if (isHexNumber == false) {
						// no hex number -> no escape sequence -> escape % sign
						buffer.escape();
					} else {
						// We assume this is an already escaped character
						// Consume % sign
						buffer.consume();
						// Consume the hex digits and assert upper case
						buffer.replace(Character.toUpperCase(lookahead[0]));
						buffer.replace(Character.toUpperCase(lookahead[1]));
					}
				}
			} else {
				buffer.escape();
			}
		}

		return buffer.changed() ? buffer.get() : input;
	}

	protected static boolean isHex(int c) {
		return isDigit(c) || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
	}

	protected static boolean isAlpha(int c) {
		return (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z');
	}

	protected static boolean isDigit(int c) {
		return (c >= '0' && c <= '9');
	}

	protected static boolean isSubDelimiter(int c) {
		return ('!' == c || '$' == c || '&' == c || '\'' == c || '(' == c || ')' == c || '*' == c || '+' == c ||
				',' == c || ';' == c || '=' == c);
	}

	protected static boolean isUnreserved(int c) {
		return (isAlpha(c) || isDigit(c) || '-' == c || '.' == c || '_' == c || '~' == c);
	}

	protected static boolean isAllowedInPath (int c) {
		return (isUnreserved(c) || isSubDelimiter(c) || ':' == c || '@' == c || '/' == c);
	}

	public static boolean isAllowedInFragment(int c) {
		return (isUnreserved(c) || isSubDelimiter(c) || ':' == c || '@' == c || '/' == c || '?' == c);
	}

	public static boolean isAllowedInQuery(int c) {
		return '=' != c && '&' != c
				&& (isUnreserved(c) || isSubDelimiter(c) || ':' == c || '@' == c || '/' == c || '?' == c);
	}

}
