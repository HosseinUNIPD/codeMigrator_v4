package com.kobil.utils.evictlists;

public interface EvictMapListener {
		
	void onMapEviction (Object key, Object value);
}
