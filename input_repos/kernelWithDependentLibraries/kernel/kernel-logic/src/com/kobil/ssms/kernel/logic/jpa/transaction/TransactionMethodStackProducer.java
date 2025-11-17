package com.kobil.ssms.kernel.logic.jpa.transaction;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.Deque;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.context.RequestScoped;
import javax.enterprise.inject.Produces;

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