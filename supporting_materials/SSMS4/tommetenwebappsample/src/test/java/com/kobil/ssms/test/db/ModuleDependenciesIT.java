package com.kobil.ssms.test.db;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;

class ModuleDependenciesIT {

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
    void testDependencies_ASM() {

		MyDBCreator asm = new MyDBCreator("ASM");
		MyDBCreator svm = new MyDBCreator("SVM");
		MyDBCreator kernel = new MyDBCreator("KERNEL");
				
		asm.addDependency(svm);		
		svm.addDependency(kernel);

		List<AbstractDBCreator> modules = AbstractDBCreator.getDependencies(asm);

		Assertions.assertNotNull(modules);
		Assertions.assertEquals(3, modules.size());
		Assertions.assertEquals("ASM", modules.get(0).getModuleName());
		Assertions.assertEquals("SVM", modules.get(1).getModuleName());
		Assertions.assertEquals("KERNEL", modules.get(2).getModuleName());
	}
	
	@Test
    void testDependencies_FCM() {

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

		Assertions.assertNotNull(modules);
		Assertions.assertEquals(6, modules.size());
		Assertions.assertEquals("FCM", modules.get(0).getModuleName());
		Assertions.assertEquals("ASM", modules.get(1).getModuleName());
		Assertions.assertEquals("SVM", modules.get(2).getModuleName());
		Assertions.assertEquals("SOM", modules.get(3).getModuleName());
		Assertions.assertEquals("PAM", modules.get(4).getModuleName());
		Assertions.assertEquals("KERNEL", modules.get(5).getModuleName());
	}

	@Test
    void testDependencies_FCM_ChangedOrder_1() {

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

		Assertions.assertNotNull(modules);
		Assertions.assertEquals(6, modules.size());
		Assertions.assertEquals("FCM", modules.get(0).getModuleName());
		Assertions.assertEquals("SOM", modules.get(1).getModuleName());
		Assertions.assertEquals("ASM", modules.get(2).getModuleName());
		Assertions.assertEquals("SVM", modules.get(3).getModuleName());
		Assertions.assertEquals("PAM", modules.get(4).getModuleName());
		Assertions.assertEquals("KERNEL", modules.get(5).getModuleName());
	}
	
	@Test
    void testDependencies_FCM_ChangedOrder_2() {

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

		Assertions.assertNotNull(modules);
		Assertions.assertEquals(6, modules.size());
		Assertions.assertEquals("FCM", modules.get(0).getModuleName());
		Assertions.assertEquals("SOM", modules.get(1).getModuleName());
		Assertions.assertEquals("PAM", modules.get(2).getModuleName());
		Assertions.assertEquals("ASM", modules.get(3).getModuleName());
		Assertions.assertEquals("SVM", modules.get(4).getModuleName());
		Assertions.assertEquals("KERNEL", modules.get(5).getModuleName());
	}
	
	@Test
    void testDependencies_PseudoOrder_SeperateChains() {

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

		Assertions.assertNotNull(modules);
		Assertions.assertEquals(5, modules.size());
		Assertions.assertEquals("superModule1", modules.get(0).getModuleName());
		Assertions.assertEquals("module1", modules.get(1).getModuleName());
		Assertions.assertEquals("module3", modules.get(2).getModuleName());
		Assertions.assertEquals("module2", modules.get(3).getModuleName());
		Assertions.assertEquals("module4", modules.get(4).getModuleName());
	}
	
	@Test
    void testDependencies_PseudoOrder_MixedChains() {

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

		Assertions.assertNotNull(modules);
		Assertions.assertEquals(5, modules.size());
		Assertions.assertEquals("superModule1", modules.get(0).getModuleName());
		Assertions.assertEquals("module1", modules.get(1).getModuleName());
		Assertions.assertEquals("module2", modules.get(2).getModuleName());
		Assertions.assertEquals("module3", modules.get(3).getModuleName());
		Assertions.assertEquals("module4", modules.get(4).getModuleName());
	}

	@Test
    void testDependencies_PseudoOrder_MultipleMixedChains() {
		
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

		Assertions.assertNotNull(modules);
		Assertions.assertEquals(7, modules.size());
		Assertions.assertEquals("superModule1", modules.get(0).getModuleName());
		Assertions.assertEquals("module5", modules.get(1).getModuleName());
		Assertions.assertEquals("module6", modules.get(2).getModuleName());
		Assertions.assertEquals("module1", modules.get(3).getModuleName());
		Assertions.assertEquals("module2", modules.get(4).getModuleName());
		Assertions.assertEquals("module3", modules.get(5).getModuleName());
		Assertions.assertEquals("module4", modules.get(6).getModuleName());
	}
}
