package com.kobil.ssms.kernel.logic.logic.util;

import java.util.regex.Pattern;

import jakarta.servlet.http.HttpServletRequest;

import com.google.common.net.InetAddresses;

/**
 * 
 * @author Tarana Desai
 *
 */
public class IPAddressUtils {

	private static final String X_FORWARDED_FOR = "X-Forwarded-For";
	private static final String PROXY_CLIENT_IP = "Proxy-Client-IP";
	private static final String WL_PROXY_CLIENT_IP = "WL-Proxy-Client-IP";
	private static final String HTTP_X_FORWARDED_FOR = "HTTP_X_FORWARDED_FOR";
	private static final String HTTP_X_FORWARDED = "HTTP_X_FORWARDED";
	private static final String HTTP_X_CLUSTER_CLIENT_IP = "HTTP_X_CLUSTER_CLIENT_IP";
	private static final String HTTP_CLIENT_IP = "HTTP_CLIENT_IP";
	private static final String HTTP_FORWARDED_FOR = "HTTP_FORWARDED_FOR";
	private static final String HTTP_FORWARDED = "HTTP_FORWARDED";
	private static final String HTTP_VIA = "HTTP_VIA";
	private static final String REMOTE_ADDR = "REMOTE_ADDR";
	
	private static final String UNKNOWN = "unknown";

	private static final String[] HEADERS_TO_TRY = { X_FORWARDED_FOR, PROXY_CLIENT_IP, 
													WL_PROXY_CLIENT_IP,
													HTTP_X_FORWARDED_FOR, 
													HTTP_X_FORWARDED, 
													HTTP_X_CLUSTER_CLIENT_IP, 
													HTTP_CLIENT_IP, 
													HTTP_FORWARDED_FOR,
													HTTP_FORWARDED, 
													HTTP_VIA, 
													REMOTE_ADDR };
	
    private static final Pattern IPV4_PATTERN = Pattern.compile("^(25[0-5]|2[0-4]\\d|[0-1]?\\d?\\d)(\\.(25[0-5]|2[0-4]\\d|[0-1]?\\d?\\d)){3}$");
    private static final Pattern IPV6_STD_PATTERN = Pattern.compile("^(?:[0-9a-fA-F]{1,4}:){7}[0-9a-fA-F]{1,4}$");
    private static final Pattern IPV6_HEX_COMPRESSED_PATTERN = Pattern.compile("^((?:[0-9A-Fa-f]{1,4}(?::[0-9A-Fa-f]{1,4})*)?)::((?:[0-9A-Fa-f]{1,4}(?::[0-9A-Fa-f]{1,4})*)?)$");
    
	/**
	 * This method retrieves Client IP address from HTTP Request.
	 *  
	 * @param req {@link HttpServletRequest}
	 * 
	 * @return String Client IP address
	 */
	public static final String getRemoteAddress(final HttpServletRequest req) {

		for (String header : HEADERS_TO_TRY) {
			String ip = req.getHeader(header);
			if (ip != null && ip.length() != 0 && !UNKNOWN.equalsIgnoreCase(ip)) {
				if (header.equals(X_FORWARDED_FOR)) {
					String[] addrs = ip.split(",");
					if (addrs != null && addrs.length > 0) {
						ip = addrs[0];
						return ip;
					}
				} else {
					return ip;
				}
			}
		}
		
		return req.getRemoteAddr();
	}
	
	private static boolean isNullOrEmpty(final String ipAddress){
		return (ipAddress == null || ipAddress.isEmpty());
	}
	
	
	/**
	 * Validate given String is IPv4 address.
	 * 
	 * @param ipAddress String
	 * 
	 * @return true, if given String is IPv4 address otherwise returns false.
	 */
	public static boolean isIPv4Address(final String ipAddress) {
		if(isNullOrEmpty(ipAddress)) {
			return false;
		}
		
		return IPV4_PATTERN.matcher(ipAddress).matches();
	}

	
	/**
	 * Validate given String is standard IPv6 address.
	 * 
	 * @param ipAddress String
	 * 
	 * @return true, if given String is standard IPv6 address otherwise returns false.
	 */
	public static boolean isIPv6StdAddress(final String ipAddress) {
		if(isNullOrEmpty(ipAddress)) {
			return false;
		}
		
		return IPV6_STD_PATTERN.matcher(ipAddress).matches();
	}
	
	
	/**
	 * Validate given String is Hexadecimal compressed IPv6 address.
	 * 
	 * @param ipAddress String
	 * 
	 * @return true, if given String is Hexadecimal compressed IPv6 address otherwise returns false.
	 */
	public static boolean isIPv6HexCompressedAddress(final String ipAddress) {
		if(isNullOrEmpty(ipAddress)) {
			return false;
		}
		
		return IPV6_HEX_COMPRESSED_PATTERN.matcher(ipAddress).matches();
	}
	
	
	/**
	 * Validate given String is IPv4 address or standard IPv6 address or Hexadecimal compressed IPv6 address.
	 * 
	 * @param ipAddress String
	 * 
	 * @return true, if given String is IPv4 address or standard IPv6 address or Hexadecimal compressed IPv6 address otherwise returns false.
	 */
	public static final boolean isIPAddress(final String ipAddress) {
		if(isNullOrEmpty(ipAddress)) {
			return false;
		}
		
		return isIPv4Address(ipAddress) || isIPv6StdAddress(ipAddress) || isIPv6HexCompressedAddress(ipAddress);
	}
	
	/**
	 * Validate given String is IP-address by using {@link com.google.common.net.InetAddresses} class.
	 * It validates IPv4 address, standard IPv6 address, Hexadecimal compressed IPv6 address and IPv4 Tunneling Address.
	 * 
	 * @param ipAddress String
	 * 
	 * @return true, if given String is IPv4 address or standard IPv6 address or Hexadecimal compressed IPv6 address or IPv4 Tunneling Address 
	 * 				otherwise returns false.
	 */
	public static final boolean isInetAddress(final String ipAddress) {
		if(isNullOrEmpty(ipAddress)) {
			return false;
		}
		
		return InetAddresses.isInetAddress(ipAddress); 
	}
}
