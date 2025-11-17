# Password Authentication Module (PAM) - Overview

**Source:** https://developer.kobil.com/docs/ssms-docs/ssmsgui/modules/pam-module/pam

## Introduction

The Password Authentication Module (PAM) manages and verifies passwords for users on the KOBIL Smart Security Management Server (SSMS). This module can be used in combination with other SSMS modules.

## Purpose

- Manage user passwords
- Lock and unlock users
- Verify password authentication
- Support CHAP (Challenge Handshake Authentication Protocol) compatibility

## Dependencies

- **Required**: Kernel module
- **Optional**: Can be used with SecOVID and other modules

## Key Features

### Password Management
- Encrypted and salted hash storage (default)
- CHAP-compatible password storage (optional)
- Individual password policies per user
- Password state management (MUST CHANGE)

### CHAP Compatibility

By default, PAM stores passwords as encrypted and salted hash values. However, when using CHAP protocol (e.g., with SecOVID module and RADIUS connector), passwords need to be accessible in plaintext.

**CHAP Mode Features:**
- Passwords stored encrypted using DB-encryption facility
- Values individualized per user (same password → different stored values)
- Plaintext decryption only when required
- Hash-based verification when plaintext not needed

**Important:** Enable CHAP compatibility in Advanced Settings if using with RADIUS/CHAP authentication.

## Module Views

The Password Authentication Module provides three main views:

1. **Users View**: Manage users, set passwords, lock/unlock
2. **Reporting View**: View password-related activities and audit logs
3. **Advanced Settings View**: Configure password policies and module behavior

## Management Capabilities

### Management Node (GUI & SOAP)
- Add, remove, lock, unlock users
- Set password states (MUST CHANGE, normal)
- Configure password policies
- View reporting and audit logs

### Services Node (SOAP)
- Verify passwords and users
- Integrate with web portals
- Authentication services

## Role Management

A role-based access control system defines operator authorizations:
- Roles must be assigned to each operator
- Different roles have different permission levels
- Role management described in Kernel module manual
- SOAP services secured via SSL server authentication

## Integration

The PAM module can be integrated into existing IT infrastructure via:
- **SOAP Interface**: Programmatic access to management functions
- **GUI**: Web-based administration interface
- **Web Portal Integration**: Services node for user authentication

## Security Features

- Encrypted password storage
- Salted hashing (default mode)
- DB-encryption facility (CHAP mode)
- Individual user password policies
- Configurable retry limits
- Automatic user locking after failed attempts

## Version Compatibility

PAM depends only on the Kernel module. Check the SSMS Installation Manual for version compatibility with other modules that may use PAM.
