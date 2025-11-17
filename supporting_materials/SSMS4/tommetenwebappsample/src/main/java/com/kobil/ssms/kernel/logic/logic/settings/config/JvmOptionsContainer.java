package com.kobil.ssms.kernel.logic.logic.settings.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**Container class holding parsed JVM options "-D", "-X", "-XX" and "-javaagent" as Map or List:
 * <br>- Map paramsMinusD
 * <br>- List paramsMinusX
 * <br>- List paramsMinusXX
 * <br>- List paramsMinusJavaAgent
 * @author Joachim Frank
 *
 */
public class JvmOptionsContainer {
	private Map<String,String> paramsMinusD = new HashMap<>();	
	private List<String> paramsMinusX = new ArrayList<>();
	private List<String> paramsMinusXX = new ArrayList<>();
	private List<String> paramsMinusJavaAgent = new ArrayList<>();
	
	public JvmOptionsContainer(Map<String, String> paramsMinusD, List<String> paramsMinusX,
			List<String> paramsMinusXX, List<String> paramsMinusJavaAgent) {
		this.paramsMinusD = paramsMinusD;
		this.paramsMinusX = paramsMinusX;
		this.paramsMinusXX = paramsMinusXX;
		this.paramsMinusJavaAgent = paramsMinusJavaAgent;
	}

	public Map<String, String> getParamsMinusD() {
		return paramsMinusD;
	}

	public List<String> getParamsMinusX() {
		return paramsMinusX;
	}

	public List<String> getParamsMinusXX() {
		return paramsMinusXX;
	}
	
	public List<String> getParamsMinusJavaAgent() {
		return paramsMinusJavaAgent;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		JvmOptionsContainer other = (JvmOptionsContainer) obj;
		return Objects.equals(paramsMinusD, other.paramsMinusD)
				&& Objects.equals(paramsMinusX, other.paramsMinusX)
				&& Objects.equals(paramsMinusXX, other.paramsMinusXX)
				&& Objects.equals(paramsMinusJavaAgent, other.paramsMinusJavaAgent);
	}
}
