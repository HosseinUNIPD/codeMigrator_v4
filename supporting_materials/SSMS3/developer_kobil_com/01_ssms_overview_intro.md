# KOBIL Security Server Overview

**Source:** https://developer.kobil.com/docs/ssms-docs/ssmsoverview/intro

## Multi-Tenancy Architecture

The KOBIL Smart Security Management Server (SSMS) is designed with multi-tenancy as a core feature, allowing multiple independent tenants (organizations, customers, or business units) to share the same infrastructure while maintaining complete data isolation and security.

## System Architecture

### Management Nodes (MGT)
- Central administration and configuration
- Operator authentication and authorization
- Certificate management
- Multi-tenant management

### Services Nodes (SVC)
- Handle end-user authentication requests
- Process transactions
- Provide REST/SOAP APIs
- Can be scaled horizontally for high availability

### Database Layer
- Centralized data storage
- Multi-tenant data isolation
- Supports MSSQL, MySQL, Oracle, PostgreSQL
- Connection pooling via c3p0 framework

## Key Features

- **Multi-Tenancy**: Complete tenant isolation at data and configuration level
- **Scalability**: Horizontal scaling of services nodes
- **High Availability**: Load balancer support, cluster configuration
- **Security**: SSL/TLS encryption, certificate-based authentication
- **Flexibility**: RESTful and SOAP APIs for integration
- **Module System**: Kernel, ASM, SVM, PAM, SecOVID, SOM modules

## Deployment Architecture

```
                    Load Balancer
                         |
        +----------------+----------------+
        |                                 |
   MGT Node(s)                      SVC Node(s)
        |                                 |
        +----------------+----------------+
                         |
                   Database Layer
```

## Multi-Tenant Benefits

1. **Cost Efficiency**: Shared infrastructure reduces costs per tenant
2. **Simplified Management**: Centralized administration for all tenants
3. **Scalability**: Add new tenants without infrastructure changes
4. **Isolation**: Complete data and configuration separation
5. **Customization**: Per-tenant configurations and branding
