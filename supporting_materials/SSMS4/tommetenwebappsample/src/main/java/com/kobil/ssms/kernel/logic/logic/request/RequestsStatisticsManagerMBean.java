package com.kobil.ssms.kernel.logic.logic.request;

import com.kobil.ssms.kernel.logic.logic.jmx.DescriptionJmx;

public interface RequestsStatisticsManagerMBean {

	@DescriptionJmx("Allows the user to enable or disable AST requests monitoring.")
	boolean isEnabledAST();

	void setEnabledAST(boolean enableAST);

	@DescriptionJmx("Allows the user to enable or disable SOAP requests monitoring.")
	boolean isEnabledSOAP();

	void setEnabledSOAP(boolean enableSOAP);

	@DescriptionJmx("Allows the user to enable or disable REST requests monitoring.")
	boolean isEnabledREST();

	void setEnabledREST(boolean enableREST);

}
