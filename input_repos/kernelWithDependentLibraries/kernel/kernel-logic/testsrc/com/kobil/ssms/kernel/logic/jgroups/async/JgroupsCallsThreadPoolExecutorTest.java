package com.kobil.ssms.kernel.logic.jgroups.async;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;

import com.kobil.ssms.kernel.logic.settings.SettingsProducer;
import com.kobil.ssms.test.UnitTestUtils;

/**
 * @author emil
 *
 */
public class JgroupsCallsThreadPoolExecutorTest {
	
	private static JgroupsCallsThreadPoolExecutor jgroupsCallsThreadPoolExecutor;
	
	private static final AtomicInteger counter = new AtomicInteger();
	
	static class MyRunnable implements Runnable {
		@Override
		public void run() {
			counter.incrementAndGet();
			try {
				Thread.sleep(1000);
			} catch (InterruptedException ignored) {}
		}
	}
	
	@BeforeClass
	public static void beforeClass() {
		UnitTestUtils.setSSMSInstallIfnotSet();
		UnitTestUtils.setSSMSHomeIfnotSet();
		SettingsProducer.setMgtRunning(true);
		jgroupsCallsThreadPoolExecutor = new JgroupsCallsThreadPoolExecutor();
		jgroupsCallsThreadPoolExecutor.init();
	}
	
	@After
	public void after() throws InterruptedException {
		Thread.sleep(3000);
	}
	
	@Test
	public void testExecute() throws InterruptedException {
		int currValue = counter.get();
		jgroupsCallsThreadPoolExecutor.execute(new MyRunnable());
		Thread.sleep(500);
		assertEquals("Unexpected value", currValue + 1, counter.get()); 
	}
	
	@Test
	public void testGetActiveCount() throws InterruptedException {
		assertEquals("Unexpected value", 0, jgroupsCallsThreadPoolExecutor.getActiveCount()); 
		jgroupsCallsThreadPoolExecutor.execute(new MyRunnable());
		Thread.sleep(500);
		assertEquals("Unexpected value", 1, jgroupsCallsThreadPoolExecutor.getActiveCount()); 
	}
	
	@Test
	public void testGetTaskCount() throws InterruptedException {
		int currValue = counter.get();
		jgroupsCallsThreadPoolExecutor.execute(new MyRunnable());
		jgroupsCallsThreadPoolExecutor.execute(new MyRunnable());
		jgroupsCallsThreadPoolExecutor.execute(new MyRunnable());
		Thread.sleep(2000);
		assertEquals("Unexpected value", currValue + 3, jgroupsCallsThreadPoolExecutor.getTaskCount()); 
	}
	
	@Test
	public void testGetPoolSize() {
		assertEquals("Unexpected value", Math.min(counter.get(), 20), jgroupsCallsThreadPoolExecutor.getPoolSize());
	}
	
	@Test
	public void testGetLargestPoolSize() throws InterruptedException {
		assertEquals("Unexpected value", Math.min(counter.get(), 20), jgroupsCallsThreadPoolExecutor.getLargestPoolSize());
		
		for (int i=0; i < 100; i++) {
			jgroupsCallsThreadPoolExecutor.execute(new MyRunnable());
		}
		
		Thread.sleep(2000);
		assertEquals("Unexpected value", 20, jgroupsCallsThreadPoolExecutor.getLargestPoolSize()); 
	}
	
	@Test
	public void testGetCompletedTaskCount() throws InterruptedException {
		int currValue = counter.get();
		jgroupsCallsThreadPoolExecutor.execute(new MyRunnable());
		jgroupsCallsThreadPoolExecutor.execute(new MyRunnable());
		jgroupsCallsThreadPoolExecutor.execute(new MyRunnable());
		Thread.sleep(2000);
		assertEquals("Unexpected value", currValue + 3, jgroupsCallsThreadPoolExecutor.getCompletedTaskCount()); 
	}
	
	@Test
	public void testGetMaximumPoolSize() {
		assertEquals("Unexpected value", 40, jgroupsCallsThreadPoolExecutor.getMaximumPoolSize());
	}
	
	@Test
	public void testGetQueueSize() {
		assertEquals("Unexpected value", 0, jgroupsCallsThreadPoolExecutor.getQueueSize());
		for (int i=0; i < 50; i++) {
			jgroupsCallsThreadPoolExecutor.execute(new MyRunnable());
		}
		assertTrue("Unexpected value", jgroupsCallsThreadPoolExecutor.getQueueSize() > 0);
	}
	
	@Test
	public void testGetCorePoolSize() {
		assertEquals("Unexpected value", 20, jgroupsCallsThreadPoolExecutor.getCorePoolSize());
	}
	
	@Test
	public void testDestroyExecutor() throws NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException {
		jgroupsCallsThreadPoolExecutor.destroyExecutor();
		Field f = jgroupsCallsThreadPoolExecutor.getClass().getDeclaredField("executor");
		f.setAccessible(true);
		ThreadPoolExecutor executor = (ThreadPoolExecutor) f.get(jgroupsCallsThreadPoolExecutor); //IllegalAccessException
		assertTrue(executor.isShutdown());
		jgroupsCallsThreadPoolExecutor.init();
		counter.set(0);
	}
	
	
	@Test
	public void testDestroyExecutor_used() throws NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException {
		jgroupsCallsThreadPoolExecutor.execute(() -> {
			try {
				Thread.sleep(5000);
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		});
		jgroupsCallsThreadPoolExecutor.destroyExecutor();
		Field f = jgroupsCallsThreadPoolExecutor.getClass().getDeclaredField("executor");
		f.setAccessible(true);
		ThreadPoolExecutor executor = (ThreadPoolExecutor) f.get(jgroupsCallsThreadPoolExecutor); //IllegalAccessException
		assertTrue(executor.isShutdown());
		jgroupsCallsThreadPoolExecutor.init();
		counter.set(0);
	}
	
}
