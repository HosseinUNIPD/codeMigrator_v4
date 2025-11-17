package com.kobil.ssms.kernel.logic.logic.validators;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * This validator check for proper Dns name. The Dns name is propper if: 
 * 		- the name is not null 
 * 		- the name is not empty 
 * 		- the name is no valid ip address
 * 
 * @author Markus Alberstadt / FlexSecure GmbH
 * 
 */
public class DnsNameValidator implements ConstraintValidator<DnsName, String> {

	@Override
	public void initialize(DnsName dnsName) {
	}

	@Override
	public boolean isValid(String dnsName, ConstraintValidatorContext ctx) {

		if (dnsName == null || dnsName.trim().isEmpty()) {
			return false;
		}
		return !AllowedIpAddressValidator.validateIpAddress(dnsName);
	}
}
