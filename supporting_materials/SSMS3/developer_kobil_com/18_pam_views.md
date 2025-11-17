# Password Authentication Module (PAM) - Views

**Source:** https://developer.kobil.com/docs/ssms-docs/ssmsgui/modules/pam-module/pam-views

## Users View

The Users view manages users and their password assignments. All users are listed in tabular form with the following information:

### User Table Columns

| Column | Description |
|--------|-------------|
| **Select** | Checkbox for selecting one or multiple users |
| **User-ID** | Unique string identifier for the user |
| **Password State** | Indicates if user must change password |
| **CHAP Support** | Shows if user has CHAP-compatible password |
| **Locked** | Lock status (true/false) |
| **Lock Reason** | Reason why user was locked |
| **Locked Until** | Date/time when lock expires |
| **RTC** | Remaining Try Counter - number of login retries left |
| **Last Changed** | Date and time of last password change |
| **Actions** | Set password, lock/unlock user |

### User Management Functions

#### Add User

1. Click "Add user" button
2. Enter User ID (mandatory) and password
3. Optionally set "User must change password?" checkbox
4. User is created and appears in all SSMS modules

**Note:** Only use supported characters (see Kernel administrator manual).

#### Remove User

1. Select user(s) in left-most column
2. Click "Remove User" button
3. Confirm deletion in popup dialog
4. All user data is deleted from database

#### Lock or Unlock Users

**Multiple users:**
1. Select user(s) in "Select" column
2. Click "Lock User" or "Unlock User" button

**Single user:**
- Click lock symbol in Actions column

When locked, users cannot log in and receive error message.

#### Set Password

1. Click password icon in Actions column
2. System suggests password following PAM Advanced Settings
3. Modify suggested password if needed
4. Check "User must change password?" if required
5. Click "Save Password"

**Important:** Setting new password for locked user automatically activates the user. Manually unlock if lock should persist.

#### Set Password State to "MUST CHANGE"

1. Select one or more users
2. Click "Set password MUST CHANGE" button
3. User must change pre-configured password at next login before completing authentication

## Reporting View

Provides audit log of PAM activities with the following information:

### Reporting Table Columns

| Column | Description |
|--------|-------------|
| **Date** | Date and time of activity |
| **User-ID** | User involved in activity |
| **Action** | Action performed (DELETE_USER, LOCK_USER, CHANGE_PASSWORD_STATE, SET_PASSWORD) |
| **Status** | Result of action (system-generated) |
| **Details** | Additional information (e.g., lock reason) |

## Advanced Settings View

Configuration parameters for the Password Authentication Module (default values shown):

### Password Policy Settings

| Setting | Description | Default |
|---------|-------------|---------|
| **Password Min Length** | Minimum number of characters | Varies |
| **Login Maximum Retries Without Delay** | Max retries before introducing delay | 3 |
| **Login Maximum Retries** | Total max login attempts | 6 |
| **Login Retry First Delay** | Wait time (seconds) after first delayed retry | 60 |
| **Regex Pattern** | Regular expression for password validation | Custom |
| **Password Generation Pattern** | Character set for auto-generated passwords | Custom |

### Advanced Configuration

| Setting | Description | Default |
|---------|-------------|---------|
| **Use Custom Restriction Class** | Enable custom password validation Java class | Off |
| **CHAP Compatible Passwords** | Store passwords in CHAP-compatible format | Off |

### Custom Restriction Class Requirements

If enabling custom password validation:

1. Class name: `com.kobil.ssms.pam.PasswordRestriction`
2. Must implement: `com.kobil.ssms.pam.api.PasswordRestriction` interface
3. Package in: `CustomPasswordRestriction.jar`
4. Place in: `<SSMS_HOME>/password_restriction/`

### CHAP Compatible Passwords

When enabled:
- Passwords stored in format compatible with CHAP protocol
- SSMS can decrypt stored passwords
- Applies to passwords changed via UI, SOAP, or user protocols (SecOVID/RADIUS)
- Cannot be individually overruled for user-initiated changes

**Note:** Confirm settings with "Save" button to make them effective.

## Important Warnings

⚠️ **Setting new password for locked user automatically activates the user.** If lock should persist, manually unlock the user after setting password.

⚠️ **Changes to Advanced Settings affect existing passwords.** Passwords should be recreated to match new criteria. Decreasing "Login Maximum Retries" affects already attempted retries.

## Search and Filter

User search and filter options are described in the Kernel administrator manual under "Search" section.
