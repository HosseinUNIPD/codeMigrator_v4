package com.kobil.ssms.kernel.logic.jpa;

import java.sql.Types;

import org.hibernate.dialect.SQLServer2012Dialect;
import org.hibernate.type.StandardBasicTypes;

/**
 * @author Tarana Desai
 *
 */
public class SsmsSQLServerDialect extends SQLServer2012Dialect {
	
	public SsmsSQLServerDialect() {
		super();
		//registerColumnType( Types.NVARCHAR, "nvarchar(max)" );
		registerHibernateType(Types.NVARCHAR, StandardBasicTypes.STRING.getName());
	}

}
