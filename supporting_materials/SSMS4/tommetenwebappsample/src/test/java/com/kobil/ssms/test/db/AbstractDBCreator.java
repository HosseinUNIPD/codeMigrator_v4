package com.kobil.ssms.test.db;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.kobil.ssms.kernel.logic.logic.DatabaseTypes;
import com.kobil.ssms.kernel.logic.logic.util.ScriptRunner;

/**
 * 
 * @author Simon Kulessa
 */
public abstract class AbstractDBCreator {

	private static final Logger logger = LogManager.getLogger(AbstractDBCreator.class);
	protected List<AbstractDBCreator> dependency = new ArrayList<AbstractDBCreator>();

	public abstract String getModuleName();

	public static AbstractDBCreator retrieveInstance(String moduleName) throws InstantiationException,
			IllegalAccessException, ClassNotFoundException {
		logger.debug("Retrieve DBCreator for " + moduleName);
		return (AbstractDBCreator) Class.forName("com.kobil.ssms." + moduleName + ".logic.db.DBCreator").newInstance();
	}

	protected void addDependency(String moduleName) throws InstantiationException, IllegalAccessException,
			ClassNotFoundException {
		dependency.add(retrieveInstance(moduleName));
	}

	/*
	public void create(DB_TYPE dbType, Connection con) 
				throws InstantiationException, IllegalAccessException, ClassNotFoundException, 
					   IOException, SQLException {
		
		if (DB_TYPE.HSQL.equals(dbType)) {
			runUninstall(dbType, con, getModuleName());
			for (int i = dependency.size() - 1; i >= 0; i--) {
				runUninstall(dbType, con, dependency.get(i).getModuleName());
			}
		}
		for (AbstractDBCreator abstractDBCreator : dependency) {
			abstractDBCreator.create(dbType, con);
		}

		createDatabaseTable(dbType, con);
	}*/

	/**
	 * This method is designed to work for the FCM database setup.
	 *
	 * @See ModuleDependenciesIT 		for new dependency relations have a look at the test and add 
	 * 									the scenario you want to have - if you're lucky it might work ;)
	 */
	@Deprecated
	protected static List<AbstractDBCreator> getDependencies(AbstractDBCreator base) {
		List<AbstractDBCreator> newDependencies = new ArrayList<AbstractDBCreator>();

		newDependencies.add(base);

		for (AbstractDBCreator module : base.dependency) {

			AbstractDBCreator m = module;

			List<AbstractDBCreator> moduleDependencies = new ArrayList<AbstractDBCreator>();
			while (!m.dependency.isEmpty()) {

				assert (m.dependency.size() == 1) : "dependency structure is not supported";

				moduleDependencies.add(m);
				m = m.dependency.get(0);
			}
			moduleDependencies.add(m);

			boolean knownDependency = false;
			AbstractDBCreator lastFound = null;

			int size = moduleDependencies.size() - 1;
			while (size > -1) {

				AbstractDBCreator d = moduleDependencies.get(size);
				if (knownDependency) {

					if (!newDependencies.contains(d)) {
						int index = newDependencies.indexOf(lastFound);
						assert (index != -1);
						newDependencies.add(index, d);
					}

					lastFound = d;

				} else if (newDependencies.contains(d)) {

					knownDependency = true;

					if (size > 0) {

						boolean newDependencyFound = false;

						lastFound = d;
						do {
							d = moduleDependencies.get(--size);

							if (!newDependencies.contains(d)) {
								newDependencyFound = true;
							} else {
								lastFound = d;
							}
						} while (!newDependencyFound && size > 0);

						if (newDependencyFound) {

							int index = newDependencies.indexOf(lastFound);
							assert (index != -1);
							newDependencies.add(index, d);

							lastFound = d;
						}
					}
				}

				size--;
			}

			if (!knownDependency) {
				newDependencies.addAll(moduleDependencies);
			}
		}

		return newDependencies;
	}

	/**
	 * This method is designed to work for the FCM database setup.
	 *
	 * @See ModuleDependenciesIT 		for new dependency relations have a look at the test and add 
	 * 									the scenario you want to have - if you're lucky it might work ;)
	 */
	public void createIterative(DatabaseTypes dbType, Connection con) throws IOException, SQLException {

		List<AbstractDBCreator> dependencies = getDependencies(this);

		switch (dbType) {
		case HSQL:
		case ORACLE:
			_uninstallAllDatabaseTables(dbType, con, dependencies);
			break;
		default:
			break;
		}

		for (int i = dependencies.size() - 1; i > -1; i--) {
			AbstractDBCreator dd = dependencies.get(i);
			dd.createDatabaseTable(dbType, con);
		}
	}

	protected void createDatabaseTable(DatabaseTypes dbType, Connection con) throws IOException, SQLException {

		String moduleName = getModuleName().toLowerCase();
		InputStream sqlInputStream = getSQLInputStream(moduleName,
				"install_" + moduleName + "_tables_" + dbType.getType() + ".sql");
		assert sqlInputStream != null;

		if (sqlInputStream == null) {
			throw new FileNotFoundException("sql install script for " + moduleName + " with type " + dbType.getType()
					+ " not found");
		}

		runScript(con, sqlInputStream);
	}

	public void uninstallAllDatabaseTables(DatabaseTypes dbType, Connection con) throws IOException, SQLException {

		List<AbstractDBCreator> dependencies = getDependencies(this);
		_uninstallAllDatabaseTables(dbType, con, dependencies);
	}

	private void _uninstallAllDatabaseTables(DatabaseTypes dbType, Connection con, List<AbstractDBCreator> dependencies)
			throws IOException, SQLException {

		for (AbstractDBCreator dd : dependencies) {
			runUninstall(dbType, con, dd.getModuleName());
		}

		runUninstall(dbType, con, getModuleName());
	}

	protected void runUninstall(DatabaseTypes dbType, Connection con, String moduleID) throws IOException, SQLException {
		logger.info("uninstall for " + moduleID);
		InputStream sqlInputStream = getSQLInputStream(moduleID,
				"uninstall_" + moduleID + "_tables_" + dbType.getType() + ".sql");

		if (sqlInputStream == null) {
			throw new FileNotFoundException("sql uninstall script for " + moduleID + " with type " + dbType.getType()
					+ " not found");
		}
		runScript(con, sqlInputStream);
	}

	protected InputStream getSQLInputStream(String module, String script) {
		String fileName = "META-INF/config/" + module + "/db/" + script;
		logger.debug("Read file: " + fileName);
		return ClassLoader.getSystemResourceAsStream(fileName);
	}

	protected static void runScript(Connection con, InputStream scriptInputStream) throws SQLException, IOException {
		InputStreamReader reader = null;
		try {
			ScriptRunner scriptRunner = new ScriptRunner(con, true, true);

			reader = new InputStreamReader(scriptInputStream);
			scriptRunner.runScript(reader);
		} finally {
			if (reader != null) {
				reader.close();
			}
		}
	}

	public boolean equals(Object o) {

		if (o == null || !(o instanceof AbstractDBCreator)) {
			return false;
		}

		return this.getModuleName().equals(((AbstractDBCreator) o).getModuleName());
	}
}
