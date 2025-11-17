# SecOVID Module - Views

**Source:** https://developer.kobil.com/docs/ssms-docs/ssmsgui/modules/secovid-module/secovid-views

## SecOVID Token View

The SecOVID Token view manages all registered tokens. Access via: **SecOVID Module** → **SecOVID Token**

### Token Table Columns

| Column | Description |
|--------|-------------|
| **Select** | Checkbox for selection |
| **Serial Number** | Unique token identifier |
| **Locked** | Lock status icon (token lock, user+token lock) |
| **Lock Reason** | Reason if token is locked |
| **Token Digits** | OTP length (6 or 8 digits) |
| **Token Type** | Hardware or Software token |
| **OTP Password Required** | Indicates if token requires password |
| **Import Date** | Token registration date |
| **Last Verification** | Last time token was used |
| **Assigned to User-ID** | User who owns the token |
| **Actions** | Get reporting, lock for re-sync |

### Token Management Operations

#### Import SecOVID Tokens

1. Click "Import Tokens" button
2. Select import file (XML, 3DES encrypted, RSA encrypted, or plain text)
3. Enter transport key password (from Configuration Utility certificates)
4. Tokens imported and displayed in view

#### Export SecOVID Tokens

**Selected tokens:**
1. Select token(s) in left-most column
2. Click "Export selected Tokens"

**All tokens:**
- Click "Export all Tokens" (no selection needed)

**Export process:**
1. Select target SSMS-CA certificate
2. Click "Create Export Data"
3. Download generated XML file

#### Remove Tokens

1. Select one or more tokens
2. Click "Remove Tokens" button
3. Confirm deletion in popup

#### Lock or Unlock Tokens

**Lock reasons:**
- stolen
- lost
- defect
- unknown
- resync

**To lock/unlock:**
1. Select token(s)
2. Click "Lock Token" or "Unlock Token"
3. Choose lock reason (if locking)

#### Resync Tokens

1. Select one or more tokens
2. Click "Resync Tokens"
3. Lock reason automatically set to "Re-Synchronization"

#### Assign/Unassign User

**Assign:**
1. Select token(s)
2. Click "Assign User"
3. Enter and search for User ID
4. Select user from list
5. Click "OK"

**Unassign:**
1. Select token(s)
2. Click "Unassign User"

#### Enable/Disable OTP Password

Token-generated OTP can be combined with password (see PAM module).

**Enable:** Select token(s) → Click "Enable OTP Password"

**Disable:** Select token(s) → Click "Disable OTP Password"

#### Export as XML

Export all currently available token data (not just visible):

1. Click "Export as XML"
2. Select required attributes by checkbox
3. Click "Create Export Data"
4. Download generated XML file

**Note:** Apply token filter before export to limit data.

## Users View

Manage users assigned to tokens. Displays all SSMS users (including users without tokens).

### User Table Columns

| Column | Description |
|--------|-------------|
| **Select** | Checkbox for selection |
| **User-ID** | Unique user identifier |
| **Group Name** | Assigned group |
| **Assigned Tokens** | Number of tokens user owns |
| **Remaining Failed Tries** | OTP retry attempts left |
| **Locked** | User lock status icon |
| **PAM Locked** | PAM password lock status |
| **Temporary lock ends** | When temporary lock expires |
| **Lock Reason** | Reason if user is locked |
| **STP Uses** | Static Time Password usage count |
| **STP expires** | STP validity period (seconds) |
| **STP Password Required** | Shows checkmark if STP requires password |
| **Actions** | View tokens, get logs, lock user, create STP |

### User Management Operations

#### Add User

1. Click "Add User" button
2. Enter unique User-ID string
3. User appears in all SSMS modules

#### Lock or Unlock User

**Multiple users:**
1. Select user(s) in "Select" column
2. Click "Lock User" or "Unlock User"

**Single user:**
- Click lock icon in Actions column

Locked users cannot log in and receive error message.

#### Remove User

1. Select user(s)
2. Click "Remove User"
3. Confirm deletion in popup

**Note:** Failure indicated in status column with error notification.

#### Create SoftToken

1. Select one or more users
2. Click "Create SoftToken"
3. Choose if password required
4. Download CSV file containing:
   - Software token serial number
   - Activation code
   - Password (if requested)

#### Assign/Unassign Group

**Assign:** Select user(s) → Click "Assign Group" → Choose group

**Unassign:** Select user(s) → Click "Unassign Group"

#### Add Static Time Password (STP)

STPs are temporary passwords for users without token access.

1. Select user
2. Click lock icon → "Add STP"
3. Configure:
   - Expiration time (from Advanced Settings)
   - Maximum usage count
   - Password requirement (optional)
4. Click "Add"
5. STP displayed (send to user)

**STP invalidation:**
- After reaching usage limit
- After user logs in with real token

#### Remove STP

1. Select user(s) with STP
2. Click "Remove STP"

#### Export as XML

Export all user data (not just visible):

1. Click "Export as XML"
2. Select required attributes
3. Click "Create Export Data"
4. Download XML file

**Note:** Apply user filter before export to limit data.

## Groups View

Manage user groups for organizing users.

### Group Operations

**Add Group:**
1. Click "Add Group"
2. Enter unique group name

**Remove Group:**
1. Select group(s)
2. Click "Remove Groups"

Users can be assigned to groups from Users view.

## Reporting View

Audit log of all SecOVID actions.

### Reporting Table Columns

| Column | Description |
|--------|-------------|
| **Date** | Action timestamp |
| **User-ID** | User involved |
| **Action** | Action performed |
| **Result** | OK (success) or FAILED |
| **Serial number** | Token serial number |
| **Message** | Result description |

## Advanced Settings View

Configuration for SecOVID module. Access restricted to Super Administrator and Administrator.

### Settings

| Setting | Description | Default |
|---------|-------------|---------|
| **Maximum Retry Counter** | OTP entry retries before lock | 10 |
| **Max Verify Window Size** | Consecutive OTPs to search | 3 |
| **Max Resync Window Size** | OTPs for re-synchronization | 100 |
| **Maximum Number Assigned Tokens** | Tokens per user | 10 |
| **Temporary User Lock Period** | Lock duration after max retries (seconds) | 600 |
| **Default STP Expire Duration** | STP expiration time | Custom |
| **Default STP Usage** | STP usage count before expiry | Custom |
| **Old Password OTP Sequence** | Input order for OTP verification | New format |
| **Allow User Initiated Resynchronization** | User can manually resync | Off |
| **Path to File Crypt3 DES** | 3DES shared secret path | - |
| **Path to File Crypt RSA 1024 Private** | RSA private key path | - |
| **Regex Pattern** | STP password validation pattern | Custom |
| **Stp Length** | Auto-generated STP length | Custom |
| **Stp Generation Pattern** | STP character set | Custom |
| **challengeTimeToIdle** | CHAP challenge expiry (seconds) | Custom |
| **Maximum Simultaneous Challenges** | Max concurrent CHAP challenges | Custom |

#### OTP Sequence Options

**Unchecked (default - new SecOVID):**
- Format: `[#1,2,3#][$OTP$][$password$]`

**Checked (old SecOVID):**
- Format: `[$password$][$OTP$][#1,2,3#]`

#### User Initiated Resynchronization

When enabled:
- User enters: `#1#` + token serial number
- Initiates resync request
- See RADIUS manual chapters 4.2 and 4.3 for details

#### CHAP Support Settings

Required when using RADIUS with CHAP authentication:

**Challenge Cache:**
- Holds intermediate verification results
- Used for "MUST CHANGE" passwords
- Used for token resynchronization
- ~300 bytes per entry in memory
- Logged at WARN level if dropped

**Settings:**
- `challengeTimeToIdle`: Challenge timeout
- `Maximum Simultaneous Challenges`: Cache size

### Text Resources

Text resource templates for transaction messages. See Kernel module administrator manual for details.

## Notes

⚠️ **SSMS manages users across all modules.** Users in SecOVID view also appear in other module views (e.g., ASM devices).

⚠️ **Lock reasons configured via SOAP method `getLockReason`.**

⚠️ **Confirm settings with "Save" button** to make them effective.
