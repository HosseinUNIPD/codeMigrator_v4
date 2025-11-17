package com.kobil.utils;

public class ThreadUtils {

	public static void join(Thread t) {
		if (t != null) {
			try {
				t.join();
			} catch (InterruptedException e) {
			}
		}
	}

	public static void sleep(long timeout) {
		try {
			Thread.sleep(timeout);
		} catch (InterruptedException e) {
		}
	}

	public static void notify(Object notificationObject) {

		if (notificationObject != null) {
			synchronized (notificationObject) {
				notificationObject.notify();
			}
		}
	}
}
