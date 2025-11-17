package com.kobil.ssms.test.db;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.junit.Test;

import com.kobil.ssms.kernel.logic.DatabaseTypes;

public class ModuleDependenciesIT {

	private class MyDBCreator extends AbstractDBCreator {

		private String name;
	
		public MyDBCreator(String name) {
			this.name = name;			
		}

		public void addDependency(MyDBCreator dependency) {
			this.dependency.add(dependency);
		}
		
		@Override
		public String getModuleName() {
			return name;
		}

		public void uninstallAllDatabaseTables(DatabaseTypes dbType, Connection con) throws IOException, SQLException {
		}

		protected void createDatabaseTable(DatabaseTypes dbType, Connection con) 
				throws IOException, SQLException {
		}

		public String toString() {
			return getModuleName();
		}
	}

	@Test
	public void testDependencies_ASM() {

		MyDBCreator asm = new MyDBCreator("ASM");
		MyDBCreator svm = new MyDBCreator("SVM");
		MyDBCreator kernel = new MyDBCreator("KERNEL");
				
		asm.addDependency(svm);		
		svm.addDependency(kernel);

		List<AbstractDBCreator> modules = AbstractDBCreator.getDependencies(asm);

		assertNotNull(modules);
		assertEquals(3, modules.size());
		assertEquals("ASM", modules.get(0).getModuleName());
		assertEquals("SVM", modules.get(1).getModuleName());
		assertEquals("KERNEL", modules.get(2).getModuleName());
	}
	
	@Test
	public void testDependencies_FCM() {

		MyDBCreator fcm = new MyDBCreator("FCM");
		MyDBCreator asm = new MyDBCreator("ASM");
		MyDBCreator svm = new MyDBCreator("SVM");
		MyDBCreator som = new MyDBCreator("SOM");
		MyDBCreator pam = new MyDBCreator("PAM");
		MyDBCreator kernel = new MyDBCreator("KERNEL");
		
		fcm.addDependency(asm);
		fcm.addDependency(som);
		fcm.addDependency(pam);
		
		asm.addDependency(svm);
		
		svm.addDependency(kernel);
		
		som.addDependency(kernel);
		
		pam.addDependency(kernel);

		List<AbstractDBCreator> modules = AbstractDBCreator.getDependencies(fcm);

		assertNotNull(modules);
		assertEquals(6, modules.size());
		assertEquals("FCM", modules.get(0).getModuleName());
		assertEquals("ASM", modules.get(1).getModuleName());
		assertEquals("SVM", modules.get(2).getModuleName());
		assertEquals("SOM", modules.get(3).getModuleName());
		assertEquals("PAM", modules.get(4).getModuleName());
		assertEquals("KERNEL", modules.get(5).getModuleName());
	}

	@Test
	public void testDependencies_FCM_ChangedOrder_1() {

		MyDBCreator fcm = new MyDBCreator("FCM");
		MyDBCreator asm = new MyDBCreator("ASM");
		MyDBCreator svm = new MyDBCreator("SVM");
		MyDBCreator som = new MyDBCreator("SOM");
		MyDBCreator pam = new MyDBCreator("PAM");
		MyDBCreator kernel = new MyDBCreator("KERNEL");

		fcm.addDependency(som);
		fcm.addDependency(asm);
		fcm.addDependency(pam);
		
		asm.addDependency(svm);
		
		svm.addDependency(kernel);
		
		som.addDependency(kernel);
		
		pam.addDependency(kernel);

		List<AbstractDBCreator> modules = AbstractDBCreator.getDependencies(fcm);

		assertNotNull(modules);
		assertEquals(6, modules.size());
		assertEquals("FCM", modules.get(0).getModuleName());
		assertEquals("SOM", modules.get(1).getModuleName());
		assertEquals("ASM", modules.get(2).getModuleName());
		assertEquals("SVM", modules.get(3).getModuleName());
		assertEquals("PAM", modules.get(4).getModuleName());
		assertEquals("KERNEL", modules.get(5).getModuleName());
	}
	
	@Test
	public void testDependencies_FCM_ChangedOrder_2() {

		MyDBCreator fcm = new MyDBCreator("FCM");
		MyDBCreator asm = new MyDBCreator("ASM");
		MyDBCreator svm = new MyDBCreator("SVM");
		MyDBCreator som = new MyDBCreator("SOM");
		MyDBCreator pam = new MyDBCreator("PAM");
		MyDBCreator kernel = new MyDBCreator("KERNEL");

		fcm.addDependency(som);
		fcm.addDependency(pam);
		fcm.addDependency(asm);
		
		asm.addDependency(svm);
		
		svm.addDependency(kernel);
		
		som.addDependency(kernel);
		
		pam.addDependency(kernel);

		List<AbstractDBCreator> modules = AbstractDBCreator.getDependencies(fcm);

		assertNotNull(modules);
		assertEquals(6, modules.size());
		assertEquals("FCM", modules.get(0).getModuleName());
		assertEquals("SOM", modules.get(1).getModuleName());
		assertEquals("PAM", modules.get(2).getModuleName());
		assertEquals("ASM", modules.get(3).getModuleName());
		assertEquals("SVM", modules.get(4).getModuleName());
		assertEquals("KERNEL", modules.get(5).getModuleName());
	}
	
	@Test
	public void testDependencies_PseudoOrder_SeperateChains() {

		/*
		 * SM1 - 1 - 3
		 *     \ 2 - 4
		 */

		MyDBCreator superModule1 = new MyDBCreator("superModule1");
		MyDBCreator module1 = new MyDBCreator("module1");
		MyDBCreator module2 = new MyDBCreator("module2");
		MyDBCreator module3 = new MyDBCreator("module3");
		MyDBCreator module4 = new MyDBCreator("module4");

		superModule1.addDependency(module1);
		superModule1.addDependency(module2);
		
		module1.addDependency(module3);		
		module2.addDependency(module4);

		List<AbstractDBCreator> modules = AbstractDBCreator.getDependencies(superModule1);

		assertNotNull(modules);
		assertEquals(5, modules.size());
		assertEquals("superModule1", modules.get(0).getModuleName());
		assertEquals("module1", modules.get(1).getModuleName());
		assertEquals("module3", modules.get(2).getModuleName());
		assertEquals("module2", modules.get(3).getModuleName());
		assertEquals("module4", modules.get(4).getModuleName());
	}
	
	@Test
	public void testDependencies_PseudoOrder_MixedChains() {

		/*
		 * SM1 - 1 - 3 - 4
		 *     \ 2 /
		 */
		
		MyDBCreator superModule1 = new MyDBCreator("superModule1");
		MyDBCreator module1 = new MyDBCreator("module1");
		MyDBCreator module2 = new MyDBCreator("module2");
		MyDBCreator module3 = new MyDBCreator("module3");
		MyDBCreator module4 = new MyDBCreator("module4");

		superModule1.addDependency(module1);
		superModule1.addDependency(module2);
		
		module1.addDependency(module3);
		module2.addDependency(module3);
		module3.addDependency(module4);

		List<AbstractDBCreator> modules = AbstractDBCreator.getDependencies(superModule1);

		assertNotNull(modules);
		assertEquals(5, modules.size());
		assertEquals("superModule1", modules.get(0).getModuleName());
		assertEquals("module1", modules.get(1).getModuleName());
		assertEquals("module2", modules.get(2).getModuleName());
		assertEquals("module3", modules.get(3).getModuleName());
		assertEquals("module4", modules.get(4).getModuleName());
	}

	@Test
	public void testDependencies_PseudoOrder_MultipleMixedChains() {
		
		/*     / 5 - 6 \
		 * SM1 ------- 1 - 3 - 4
		 *     \-- 2 ------/
		 */

		MyDBCreator superModule1 = new MyDBCreator("superModule1");
		MyDBCreator module1 = new MyDBCreator("module1");
		MyDBCreator module2 = new MyDBCreator("module2");
		MyDBCreator module3 = new MyDBCreator("module3");
		MyDBCreator module4 = new MyDBCreator("module4");
		MyDBCreator module5 = new MyDBCreator("module5");
		MyDBCreator module6 = new MyDBCreator("module6");

		superModule1.addDependency(module1);
		superModule1.addDependency(module2);
		superModule1.addDependency(module5);
		
		module1.addDependency(module3);
		module2.addDependency(module3);
		module3.addDependency(module4);
		module5.addDependency(module6);
		
		module6.addDependency(module1);

		List<AbstractDBCreator> modules = AbstractDBCreator.getDependencies(superModule1);

		assertNotNull(modules);
		assertEquals(7, modules.size());
		assertEquals("superModule1", modules.get(0).getModuleName());
		assertEquals("module5", modules.get(1).getModuleName());
		assertEquals("module6", modules.get(2).getModuleName());
		assertEquals("module1", modules.get(3).getModuleName());
		assertEquals("module2", modules.get(4).getModuleName());
		assertEquals("module3", modules.get(5).getModuleName());
		assertEquals("module4", modules.get(6).getModuleName());
	}
}
