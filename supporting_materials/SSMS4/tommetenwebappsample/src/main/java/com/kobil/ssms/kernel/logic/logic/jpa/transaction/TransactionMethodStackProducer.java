package com.kobil.ssms.kernel.logic.logic.jpa.transaction;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Produces;

/**
 * 
 * @author Tarana Desai / FlexSecure GmbH
 * @author Manuel Hartl / FlexSecure GmbH
 *
 */
@ApplicationScoped
public class TransactionMethodStackProducer {

	@Produces
	@RequestScoped
	public Deque<Method> getMethodStack() {
		return new ArrayDeque<>();
	}
}