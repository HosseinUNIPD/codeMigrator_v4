# SFTP Access for SSMS Installation

**Source:** https://developer.kobil.com/docs/ssms-docs/ssmsinstall/sftp-access

## Overview

KOBIL provides SFTP (Secure File Transfer Protocol) access for downloading Security Server installation packages and updates. This ensures secure transmission of software components.

## Access Credentials

Contact KOBIL support to obtain:
- SFTP server hostname
- Username
- Password or SSH key
- Installation package directory path

## Connecting to SFTP Server

### Using Command Line (Linux/macOS)

```bash
sftp username@sftp.kobil.com
# Enter password when prompted
cd /path/to/ssms/packages
ls
get ssms-installation-package.zip
quit
```

### Using FileZilla (Windows/Linux/macOS)

1. Open FileZilla
2. File → Site Manager → New Site
3. Protocol: SFTP - SSH File Transfer Protocol
4. Host: sftp.kobil.com
5. Logon Type: Normal or Key file
6. Enter credentials
7. Connect and download packages

### Using WinSCP (Windows)

1. Open WinSCP
2. New Session
3. File protocol: SFTP
4. Host name: sftp.kobil.com
5. Enter credentials
6. Login and transfer files

## Available Packages

Typical directory structure on SFTP server:

```
/ssms/
├── 3.9.x/
│   ├── ssms-3.9.250808-linux.tar.gz
│   ├── ssms-3.9.250808-windows.zip
│   └── checksums.txt
├── 3.8.x/
│   └── ...
└── documentation/
    ├── installation-guide.pdf
    └── administrator-manuals.zip
```

## Package Verification

After downloading, verify package integrity:

```bash
# Linux/macOS
sha256sum ssms-installation-package.zip
# Compare with checksums.txt

# Windows PowerShell
Get-FileHash ssms-installation-package.zip -Algorithm SHA256
```

## Security Best Practices

1. **Change Password**: Change the default SFTP password after first login
2. **SSH Keys**: Use SSH key authentication instead of passwords
3. **Secure Storage**: Store credentials in a secure password manager
4. **Limited Access**: Grant SFTP access only to authorized administrators
5. **Audit Logging**: Monitor and log all SFTP access

## Troubleshooting

### Connection Refused
- Check firewall rules allow SFTP (port 22)
- Verify VPN connection if required
- Confirm SFTP server address is correct

### Authentication Failed
- Verify username and password
- Check if SSH key is correctly configured
- Contact KOBIL support to reset credentials

### Slow Transfers
- Check network bandwidth
- Use compression option in SFTP client
- Download during off-peak hours
