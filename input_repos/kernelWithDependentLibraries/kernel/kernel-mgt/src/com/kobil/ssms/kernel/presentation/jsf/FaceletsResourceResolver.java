package com.kobil.ssms.kernel.presentation.jsf;

import java.net.URL;

import javax.faces.view.facelets.ResourceResolver;

/**
 * this class is a custom resolver for facelet templates (.xhtml). it has to be registered in web.xml:
 * 	<context-param>
 * 		<param-name>javax.faces.FACELETS_RESOURCE_RESOLVER</param-name>
 * 		<param-value>com.kobil.ssms.kernel.servlet.FaceletsResourceResolver</param-value>
 * 	</context-param>
 * 	
 * @author Manuel Hartl / FlexSecure GmbH
 * 
 */
public class FaceletsResourceResolver extends ResourceResolver {

	static final String JAR_RES_PATH = "/META-INF/resources";

	private ResourceResolver parent;

	public FaceletsResourceResolver(ResourceResolver parent) {
		this.parent = parent;
	}

	@Override
	public URL resolveUrl(String path) {
		/**
		 * 1)try WAR
		 */
		URL url = parent.resolveUrl(path);

		/**
		 * 2) try JAR (classpath)
		 */
		if (url == null) {
			url = getClass().getResource(JAR_RES_PATH + path);
		}
		return url;
	}

}
