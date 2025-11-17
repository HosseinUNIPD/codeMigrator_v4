package com.kobil.ssms.kernel.logic.jgroups.server;

import java.lang.annotation.Annotation;
import java.util.Map;

import javax.enterprise.context.spi.Contextual;
import javax.enterprise.context.spi.CreationalContext;

import org.jboss.weld.context.bound.BoundRequestContext;

public class BoundRequestContextImpl implements BoundRequestContext {

	@Override
	public void activate() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void deactivate() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void invalidate() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public Class<? extends Annotation> getScope() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public <T> T get(Contextual<T> contextual, CreationalContext<T> creationalContext) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public <T> T get(Contextual<T> contextual) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isActive() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean associate(Map<String, Object> storage) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean dissociate(Map<String, Object> storage) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void destroy(Contextual<?> arg0) {
		// TODO Auto-generated method stub
		
	}

}
