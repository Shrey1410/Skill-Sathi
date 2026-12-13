# SkillSathi API Test Plan (Postman + Database)

This guide provides repeatable API cases for the endpoints currently implemented under `/api/v1/auth`. Requests assume the backend is running at `http://localhost:8081`. Use a disposable test database and test email account: registration and OTP flows send real email when mail settings are active.

## Before testing

1. Start the backend with database, mail, Cloudinary, and JWT key configuration set.
2. Create a Postman environment with:

   | Variable | Initial value |
   |---|---|
   | `baseUrl` | `http://localhost:8081` |
   | `testEmail` | a mailbox you can access, e.g. `maya@example.com` |
   | `testUsername` | unique value, e.g. `maya_api_test` |
   | `testPassword` | `SkillSathi1!` |
   | `userId` | empty |
   | `otp` | empty; fill with the latest OTP received by email |

3. Use Postman cookie management to retain `accessToken` and `refreshToken`. Since cookies are Secure, if Postman does not send them to local HTTP, explicitly add a `Cookie` header as described in the authenticated cases.
4. Do not assume a successful OTP verification marks an account verified: the current service returns success but does not update `user_info.is_email_verified`. Therefore, the verified-login and refresh success cases require a test account whose `is_email_verified` value has been set to true directly in the test database.

## Shared response and database checks

Most business and validation failures return:

```json
{
  "timestamp": "<ISO-8601 UTC timestamp>",
  "status": 400,
  "error": "Bad Request",
  "errorMessage": "<case-specific message>",
  "fieldErrorsMessages": []
}
```

For DTO validation, expect `errorMessage` to be `Validation failed` and the relevant messages in `fieldErrorsMessages`. Exact order may vary. Authentication filter failures on protected endpoints can instead be Spring Security 401/403 responses.

Useful SQL (adjust database/schema credentials to your environment):

```sql
SELECT id, user_name, email_id, is_email_verified, password_hash,
       first_name, last_name, profile_avatar, description, created_at, updated_at
FROM user_info
WHERE email_id = 'maya@example.com';

SELECT id, email_id, expires_at, no_of_attempts, otp_hash, updated_at
FROM email_verification_code
WHERE email_id = 'maya@example.com'
ORDER BY id DESC;
```

Never compare OTP plaintext to `otp_hash`; the stored value is a BCrypt hash. Check that it is non-empty and changes after OTP regeneration. Do not include password hashes or OTP hashes in shared test reports.

## Test cases

### 1. Register a new account — `POST /api/v1/auth/register`

**Postman request**

- URL: `{{baseUrl}}/api/v1/auth/register`
- Auth: No Auth
- Header: `Content-Type: application/json`
- Body (raw JSON; use unique username and email for each run):

```json
{
  "userName": "maya_api_test",
  "emailId": "maya@example.com",
  "password": "SkillSathi1!",
  "firstName": "Maya",
  "lastName": "Shah",
  "description": "API test account"
}
```

**Expected result:** `201 Created`; response has `userDTO` with generated integer `id`, matching username/email/name, `isEmailVerified: false`, `description`, `profileAvatar` (usually null), plus message `OTP Generated and Sent on Email ID.`. No token cookies.

```json
{
  "userDTO": {
    "userName": "maya_api_test",
    "emailId": "maya@example.com",
    "id": 42,
    "firstName": "Maya",
    "lastName": "Shah",
    "isEmailVerified": false,
    "description": "API test account",
    "profileAvatar": null
  },
  "message": "OTP Generated and Sent on Email ID."
}
```

**Database checks:** exactly one `user_info` row for the test email; `is_email_verified = 0`; password_hash is not equal to the submitted password; an OTP row exists with future `expires_at`, `no_of_attempts = 0`, and non-plaintext `otp_hash`. Confirm the mailbox received a six-digit OTP.

### 2. Reject duplicate registration — `POST /api/v1/auth/register`

Repeat the registration request using the same username or email from case 1.

**Expected result:** `400 Bad Request`, standard error body, with `errorMessage` `Username already exists.` (duplicate username) or `EmailId already exists.` (duplicate email). No second user should be inserted. Note that a transaction may still roll back all work from the duplicate request.

**Database checks:** the count of `user_info` rows for that email/username remains one.

### 3. Reject invalid registration fields — `POST /api/v1/auth/register`

**Request body:**

```json
{
  "userName": "1x",
  "emailId": "bad-email",
  "password": "weak",
  "firstName": "M",
  "lastName": "S",
  "description": ""
}
```

**Expected result:** `400 Bad Request`; `errorMessage` is `Validation failed`; `fieldErrorsMessages` contains username, email, password, first-name, and last-name validation messages. No user or OTP row should be inserted.

### 4. Generate/resend OTP — `GET /api/v1/auth/new-otp`

**Postman request:** `GET {{baseUrl}}/api/v1/auth/new-otp?email={{testEmail}}`; No Auth; no body.

**Expected result:** `200 OK`, plain-text response `OTP Generated and Sent on Email ID.`

**Database checks:** an OTP row for the email has a future expiry, `no_of_attempts = 0`, and a non-empty hash. A newly created row/hash should be present and email should arrive. The current implementation does not explicitly delete old OTP rows, so check the newest row.

### 5. Reject OTP generation for unknown email — `GET /api/v1/auth/new-otp`

Request `GET {{baseUrl}}/api/v1/auth/new-otp?email=missing-user%40example.com`.

**Expected result:** `400 Bad Request`; `errorMessage: "Invalid User."` No row is inserted for that email.

### 6. Verify correct OTP — `POST /api/v1/auth/verify-otp`

Set `{{otp}}` to the latest code delivered by email.

**Request body:**

```json
{ "email": "maya@example.com", "otp": "123456" }
```

Replace the sample OTP with `{{otp}}` in Postman.

**Expected result:** `200 OK`:

```json
{ "isVerified": true, "message": "OTP verified successfully." }
```

**Database checks / behavior to record:** the OTP row's `no_of_attempts` increases by one. The OTP row remains, and `user_info.is_email_verified` remains false with the current implementation. This is a known implementation behavior and means this case alone does not enable successful login.

### 7. Reject incorrect OTP — `POST /api/v1/auth/verify-otp`

Use the test account email and a different valid six-digit value not present in email.

**Request body:**

```json
{ "email": "maya@example.com", "otp": "000000" }
```

**Expected result:** `400 Bad Request`; `errorMessage: "Incorrect OTP."`

**Database checks:** `no_of_attempts` increments by one despite failure. Repeat carefully: after three recorded checks, further verification returns `Maximum OTP verification attempts exceeded.` until a new OTP row is generated.

### 8. Reject malformed OTP request — `POST /api/v1/auth/verify-otp`

**Request body:**

```json
{ "email": "not-an-email", "otp": "123" }
```

**Expected result:** `400 Bad Request`; `errorMessage: "Validation failed"`, with email and OTP messages in `fieldErrorsMessages`. No OTP attempts should be consumed because validation rejects the request before service logic.

### 9. Login with unverified account — `POST /api/v1/auth/login`

Use credentials from case 1 while the database still has `is_email_verified = 0`.

**Request body:**

```json
{ "userNameOrEmailId": "maya_api_test", "password": "SkillSathi1!" }
```

**Expected result:** `403 Forbidden`; response body is the user profile, with `isEmailVerified: false`; no `accessToken` or `refreshToken` cookies. Login also sends another OTP.

```json
{
  "userName": "maya_api_test",
  "emailId": "maya@example.com",
  "id": 42,
  "firstName": "Maya",
  "lastName": "Shah",
  "isEmailVerified": false,
  "description": "API test account",
  "profileAvatar": null
}
```

**Database checks:** user remains unverified; a new OTP row may be added by this login path.

### 10. Reject invalid login credentials — `POST /api/v1/auth/login`

**Request body:**

```json
{ "userNameOrEmailId": "maya_api_test", "password": "WrongSkill1!" }
```

**Expected result:** `400 Bad Request`; `errorMessage: "Incorrect user Password!"`; no cookies. A nonexistent username/email returns `Username does not exists.` or `EmailId does not exists.`.

**Database checks:** no user, password, or verification fields change.

### 11. Login verified account — `POST /api/v1/auth/login`

For this isolated test, set the test account's verification flag directly in the test database (or use a test fixture that creates a verified account):

```sql
UPDATE user_info SET is_email_verified = 1 WHERE email_id = 'maya@example.com';
```

**Request body:**

```json
{ "userNameOrEmailId": "maya@example.com", "password": "SkillSathi1!" }
```

**Expected result:** `200 OK`; profile JSON; response has `Set-Cookie` for `accessToken` and `refreshToken`. Check the cookie attributes and expirations: access 15 minutes, refresh 7 days; both HttpOnly, Secure, SameSite=Strict. Postman should store them.

**Database checks:** user remains verified; no password/OTP field changes. Set `{{userId}}` to response `id` if desired.

### 12. Get authenticated profile — `GET /api/v1/auth/user-profile`

**Postman request:** `GET {{baseUrl}}/api/v1/auth/user-profile`; send the access token cookie from case 11. No body.

**Expected result:** `200 OK` with the authenticated user's full `UserDTO`; ID and profile fields match the database row.

**Database checks:** read-only; row remains unchanged.

### 13. Reject profile request without access token — `GET /api/v1/auth/user-profile`

Clear cookies and send the same request without `accessToken`.

**Expected result:** `401 Unauthorized` (Spring Security response format may vary); no profile body. Database unchanged.

### 14. Update profile — `PUT /api/v1/auth/update-profile`

**Postman request:** URL `{{baseUrl}}/api/v1/auth/update-profile`; method PUT; send `accessToken` cookie. Select `Body` → `form-data`:

| Key | Type | Value |
|---|---|---|
| `profile` | Text | `{"firstName":"Maya Updated","lastName":"Shah Updated","description":"Updated through Postman"}` |
| `profileImage` | File (optional) | choose a valid JPG/PNG/JPEG no larger than 1 MiB |

For the `profile` text field, set its part content type to `application/json` if Postman offers that setting. Do not manually set the overall multipart boundary header.

**Expected result:** `200 OK`; response is `UserDTO` with updated first/last names and description. If an image was sent, `profileAvatar` contains a Cloudinary secure URL.

**Database checks:** `user_info` first_name, last_name, and description match request. With image upload, profile_avatar and avatar_public_id should be populated. Cloudinary needs valid configuration for image case.

### 15. Reject invalid profile image — `PUT /api/v1/auth/update-profile`

Send valid `profile` part but attach a `.txt` file or a file over 1 MiB as `profileImage`.

**Expected result:** `400 Bad Request`, with an `ApiErrorResponse`; invalid extension reports `Unsupported File Extension`, oversize reports `File size must not exceed 1 MB.` No profile changes should be committed for the rejected request.

### 16. Refresh tokens — `POST /api/v1/auth/refresh`

Use a valid refresh cookie from case 11. Request has no body. Send `Cookie: refreshToken=<refresh-token-value>` if Postman does not attach it automatically.

**Expected result:** `200 OK`; user profile body and new `Set-Cookie` headers for both tokens. The replacement tokens should differ from the prior values.

**Database checks:** no user or OTP columns change. Refresh token state is not persisted in the database.

### 17. Reject refresh with missing/invalid cookie — `POST /api/v1/auth/refresh`

Run once without a refresh cookie and once with a malformed/expired token.

**Expected result:** `400 Bad Request`; respectively `Refresh token is required.` and `Invalid or expired refresh token.`; standard error body. Database unchanged.

### 18. Reset password with OTP — `PUT /api/v1/auth/update-password`

First request a new OTP for the account and retrieve it from email. This endpoint does not require an access token in current security configuration.

**Request body:**

```json
{
  "otp": "123456",
  "newPassword": "NewSkill1!",
  "userNameOrEmail": "maya@example.com"
}
```

Replace sample OTP with the email value.

**Expected result:** `200 OK`, plain text `Password updated successfully.`

**Database checks:** password_hash changes and is BCrypt encoded; matching `email_verification_code` row is deleted. Login with the new password should succeed if the account is verified; old password should fail.

### 19. Reject password reset with wrong/expired/missing OTP — `PUT /api/v1/auth/update-password`

Example wrong-code request:

```json
{
  "otp": "000000",
  "newPassword": "NewSkill1!",
  "userNameOrEmail": "maya@example.com"
}
```

**Expected result:** `400 Bad Request`; `errorMessage: "Incorrect OTP Found!"`. Missing row reports `OTP not found!`; expired row reports `OTP Expired.`. Password hash remains unchanged and OTP row remains. The reset path does not increment or enforce OTP `no_of_attempts`.

### 20. Logout — `GET /api/v1/auth/logout`

Send a valid `accessToken` cookie. No body.

**Expected result:** `200 OK`, plain text `User Logged Out successfully`; response sends expired `accessToken` and `refreshToken` cookies (Max-Age zero).

**Database checks:** none; no database rows change. The server does not revoke a copied token, so verify the client clears both cookies.

### 21. Reject logout without authentication — `GET /api/v1/auth/logout`

Clear cookies and call logout.

**Expected result:** `401 Unauthorized` or the configured Spring Security unauthenticated response. No database changes.

## Postman test script examples

Add these in a request's **Tests** tab as appropriate:

```javascript
pm.test("Expected HTTP status", function () {
  pm.response.to.have.status(200); // change to 201, 400, or 403 for the case
});

pm.test("Response is JSON", function () {
  pm.response.to.be.json;
});

const body = pm.response.json();
pm.test("Profile contains an id", function () {
  pm.expect(body.id).to.be.a("number");
});
```

For register use status 201 and inspect `body.userDTO.id`; for unverified login expect 403; for plain-text responses such as logout or password update do not call `pm.response.json()`.

## Test execution order and cleanup

Run cases in this order for the shared account: register → generate/resend OTP → verify OTP → unverified login → set verification flag directly for verified-login/profile/refresh cases → profile update → password reset → logout. Cases that consume OTP attempts should use a fresh OTP when needed. Use unique test usernames/emails or remove test rows after the run. Avoid deleting database rows in production or shared environments.

The current implementation's OTP verification does not set the email verification flag, so a full “register → verify → login verified” journey will fail at login without a separate database update. Record this as an implementation defect when reporting the test run.
