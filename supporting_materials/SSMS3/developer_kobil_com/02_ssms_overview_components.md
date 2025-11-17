# KOBIL Security Server Components

**Source:** https://developer.kobil.com/docs/ssms-docs/ssmsoverview/components

## Hardware Requirements

### Minimum Requirements
- **CPU**: Multi-core processor (2+ cores recommended)
- **RAM**: 4GB minimum, 8GB+ recommended for production
- **Storage**: 50GB+ for application and logs
- **Network**: Gigabit Ethernet for cluster communication

### Production Recommendations
- **CPU**: 4+ cores for MGT nodes, 8+ cores for SVC nodes
- **RAM**: 16GB+ for high-traffic deployments
- **Storage**: SSD storage for database and logs
- **Redundancy**: Multiple nodes for high availability

## Load Balancers

### Purpose
- Distribute traffic across multiple services nodes
- Provide high availability and failover
- SSL/TLS termination
- Health checks and automatic node removal

### Supported Load Balancers
- F5 BIG-IP
- HAProxy
- NGINX
- Apache HTTP Server with mod_proxy_balancer
- Hardware load balancers

### Configuration Requirements
- Session affinity (sticky sessions) for GUI access
- Health check endpoints for node status monitoring
- SSL certificate management
- Timeout configuration for long-running operations

## Database Support

### Supported Database Systems

#### Microsoft SQL Server (MSSQL)
- Version 2012 or higher
- SQL Server Authentication or Windows Authentication
- JDBC connection pooling
- Transaction isolation level: READ_COMMITTED

#### MySQL
- Version 5.7 or higher
- InnoDB storage engine required
- UTF-8 character set
- Binary logging for replication

#### Oracle Database
- Version 11g or higher
- Oracle JDBC driver
- Tablespace requirements
- Sequence support for ID generation

#### PostgreSQL
- Version 9.6 or higher
- pg_hba.conf configuration for remote access
- Schema-based multi-tenancy support
- Connection pooling via c3p0

### Database Connection Pooling

The Security Server uses the **c3p0 library** for connection pooling:

- **Minimum Pool Size**: 5 connections
- **Maximum Pool Size**: 100 connections (configurable)
- **Connection Timeout**: 30 seconds
- **Idle Connection Test Period**: 300 seconds
- **Max Idle Time**: 600 seconds

### Database Requirements

- **Isolation**: Each tenant can have separate schemas or databases
- **Backup**: Regular backup and recovery procedures
- **Performance**: Indexed tables for fast lookups
- **Scalability**: Support for millions of users and devices
- **Security**: Encrypted connections (SSL/TLS)
