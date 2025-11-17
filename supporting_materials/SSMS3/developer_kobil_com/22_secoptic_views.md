# SecOPTIC Module (SOM) - Views

**Source:** https://developer.kobil.com/docs/ssms-docs/ssmsgui/modules/SecOPTIC-module/Secoptic-views

## Tokens View

Manage SecOPTIC tokens. Access via: **SecOPTIC Module** → **SecOPTIC Token**

### Token Table Columns

| Column | Description |
|--------|-------------|
| **Select** | Checkbox for selection |
| **Serial Number** | Unique token identifier |
| **User-ID** | Assigned user |
| **Locked** | Lock status (true/false) |
| **Lock Reason** | Reason for lock (e.g., "Device imported") |
| **Token Type** | SecOPTIC compact or SecOPTIC elegance |
| **Remaining tries** | Retry counter (resets on successful OTP) |
| **Firmware version** | Token firmware version number |
| **Import Date** | Token registration date |
| **Token Unique Key Checksum** | Device unique key checksum |

### Last Verification Details

| Column | Description |
|--------|-------------|
| **Date** | Last usage date |
| **Operation** | Last operation (OTP or Resync) |
| **Result** | Success (true) or failure (false) |

### Actions

| Icon | Description |
|------|-------------|
| **Protocol** | Opens protocol view for token |

### Token Operations

#### Import SecOPTIC Tokens

**Methods:**
1. External "Token Importer" application
2. SOAP interface

**Import Behavior:**
- All imported tokens have `locked = true`
- Lock reason: "Device imported"
- Must be manually unlocked before use

#### Lock or Unlock Tokens

1. Select one or more tokens
2. Click "Lock Token" or "Unlock Token"

**Lock Reasons:**

Configurable via SOAP function `getLockReasons`. Lock reason properties files:
- `<SSMS_INSTALL>/modules/som/resources/som/token-lock-reasons-config.properties`
- `<SSMS_INSTALL>/modules/som/resources/som/token-lock-reasons-config_de.properties`
- `<SSMS_INSTALL>/modules/som/resources/som/token-lock-reasons-config_en.properties`

**Automatic Locking:**
- After import (Lock reason: "Device imported")
- By administrator via GUI
- By administrator via SOAP `lockToken` function
- After repeated wrong OTP entries

**Unlock:**
- Administrator unlocks via SecOPTIC Token view
- Changes status to allow OTP verification

#### Remove Tokens

1. Select token(s)
2. Click "Remove Token"
3. Token deleted from database

## Users View

Manage users and assign activation codes for token registration.

### User Table Columns

| Column | Description |
|--------|-------------|
| **Select** | Checkbox for selection |
| **User-ID** | Unique user identifier |
| **Token Serial Number** | Assigned token serial |
| **Token Type** | SecOPTIC elegance or compact |

### Activation Data Columns

| Column | Description |
|--------|-------------|
| **Activation Code** | One-time activation code string |
| **Valid until** | Activation code expiry date |

### Actions

| Icon | Description |
|------|-------------|
| **Tokens** | List tokens owned by user |
| **Protocol** | Protocol view for user |

**Note:** SSMS manages users across all modules. Users appear in all module views (e.g., ASM devices view).

### User Operations

#### Add User

1. Click "Add user" button
2. Enter unique User-ID string
3. User created in database
4. User appears in all SSMS modules

**Note:** Activation code must be defined manually (can be done later).

#### Remove User

1. Select user(s) in "Select" column
2. Click "Remove user"
3. Confirm deletion in popup

**Failure Handling:**
- Failure indicated in status column
- Error notification shown above table

#### Set Activation Code

Activation code enables secure self-service token assignment.

**Purpose:** One-time password (OTP) legitimating user for token assignment

**User provides:**
- User name
- Activation code
- Token serial number
- Valid OTP from SecOPTIC token

**Process:**
1. Select user
2. Click "Set Activation Code(s)"
3. Set validity date (calendar view available)
4. Generate activation code
5. Send code to user

**SOAP Integration:** Services node provides SOAP function for web portal integration

#### Delete Activation Codes

1. Select activation code(s)
2. Click "Delete Activation Code(s)"
3. Confirm deletion in popup

## Reporting View

Audit log of all SecOPTIC actions.

### Reporting Table Columns

| Column | Description |
|--------|-------------|
| **Date** | Action timestamp |
| **User-ID** | User identifier |
| **Action** | Action performed (system-generated) |
| **Status** | Success/failure notification with code |
| **Token Serial Number** | Assigned token serial |
| **Firmware Version** | Token firmware version |
| **Details** | Action description |
| **Operator** | Operator who performed action |

## Advanced Settings View

Module configuration parameters. Access restricted to Super Administrator and Administrator.

### Configuration Parameters

| Setting | Description | Default |
|---------|-------------|---------|
| **Maximum Retry Counter** | Max OTP verification retries | 5 |
| **Atc Variance** | ATC variance for OTP verification | Custom |
| **Maximum Challenge Age** | Challenge validity time (seconds) | 60 |
| **Allow Self Assignment Token to User** | Enable self-service token assignment | Custom |
| **Activation Number Length** | Activation code length | 8 |
| **Evict Device Locked Since** | Days before removing locked devices | 0 (disabled) |

### Parameter Details

#### Maximum Retry Counter

- Decreases with each failed OTP verification
- Resets to maximum on successful verification
- Default: 5 retries

#### Atc Variance

Application Transaction Counter (ATC) variance:
- If OTP with ATC fails
- System tries: ATC+1, ATC+2, ... ATC+[ATC-Variance]
- Compensates for counter drift

#### Maximum Challenge Age

- Challenge validity period in seconds
- Default: 60 seconds
- Applies to synchronization challenges

#### Allow Self Assignment Token to User

**Enabled:**
- Users can assign locked tokens to themselves
- Token automatically unlocked upon assignment
- Supports self-service registration

**Disabled:**
- Administrator must unlock token first
- User can only assign unlocked tokens

#### Activation Number Length

- Length of generated activation codes
- Default: 8 characters
- Used for self-service registration

#### Evict Device Locked Since

**Value > 0:**
- Automatically removes locked devices
- Removal occurs after specified days
- Database cleanup job runs periodically

**Value = 0:**
- Cleanup job disabled
- Locked devices retained indefinitely

## Search and Filter

Search and filter options described in Kernel administrator manual under "Search" section.

## Notes

⚠️ **Imported tokens always locked.** Tokens must be manually unlocked after import before users can use them.

⚠️ **Users managed globally.** Users created in SecOPTIC view appear in all SSMS module views.

⚠️ **Lock reasons configurable.** Customize lock reasons via properties files in `<SSMS_INSTALL>/modules/som/resources/som/`.

⚠️ **Self-assignment requires configuration.** Enable "Allow Self Assignment Token to User" in Advanced Settings to support self-service registration.
