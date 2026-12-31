<h1 style="text-align: center">Database Design</h1>

***This Document Explains the overall Design of Database specifies all tables(entities) in our Database system***

---

## ***User Account Related Tables:-***

### - ```user_info``` Table (This tables stores all the information related to a user.)

### Schema of Table:-
```
1. id - PRIMARY KEY
2. user_name - NOT NULL and UNIQUE Username of user
3. email_id - NOT NULL and UNIQUE Email Address of user
4. password_hash - NOT NULL Hashed Value of Password
5. first_name - NOT NULL First Name of User
6. last_name - NOT NULL Last Name of User
7. profile_avatar - URL of Profile Image
8. created_at - Account Creation Timestamp
9. updated_at - Account Last Update Timestamp
10. description - Users Introduction
```

### - ```email_verification_code``` Table (This stores the verification code associated to an email account.)

### Schema of Table:-
Here we have not associated email_verification_code table with user_info because this OTP can be generated before account created in Database.

```
1. id - PRIMARY KEY
2. email_id - Code Associated with this Email Address
3. expires_at - Expiry Time stamp for the OTP
4. updated_at - Last Time when new OTP is generated
5. otp_hash - Hashed value OTP
```

### - ```user_auth_provider``` Table (What Authentication mechanism does user used to Login with Application.)

Each row stores one method: EMAIL_PASSWORD (01) or GOOGLE (10). An account using both methods has one row for each method (combined value 11).

### Schema of Table:-

```
1. id - PRIMARY KEY
2. user_id - FOREIGN_KEY(Refrence to Primary Key in user_info table)
3. provider - This will tell which login method is used in application. Enum(GOOGLE_PROVIDER, EMAIL_PASSWORD_PROVIDER)
4. provider_id - Firebase UID-derived ID for Google; user ID for email/password
5. updated_at - Last Time when new OTP is generated.
6. created_at - Account Creation Time.
```

---

## ***Skill Management Related Tables:-***

### - ```skill_set``` Table (This tables will be acting as a central store of skills all this skills which will be added by admin resides in this Table.)

### Schema of Table:-
```
1. id - PRIMARY KEY
2. skill_name - NOT_NULL and UNIQUE
3. category  - NOT_NULL
4. description - NOT_NULL
```

### - ```user_skills``` Table (This table will contain all the Entries of Skills associated to a particular user_id).

Here in this Database Table we will introduce some more columns to handle the FR-03

### Schema of Table:-
```
1. id - PRIMARY KEY
2. user_id - FOREIGN_KEY (Refrence to primary Key in user_info table.)
2. skill_id - FOREIGN_KEY (Refrence to the primary Key in the skill_set table.)
3. proficiency_level  - NOT_NULL (This we will be defining as the Enum Types.)
4. experience_year - NOT_NULL
5. rating - By Default 0
6. no_of_users_rated - By Default 0
7. completed_teaching_sessions - By Default 0
8. created_at - Creation Timestamp
9. updated_at - Updation Timestamp
```

### - ```user_skill_reviews``` Table (This table contains all the review corresponding to a particular user_skill_id).

### Schema of Table:-
```
1. id - PRIMARY KEY
2. user_skill_id - FOREIGN_KEY (Refrence to primary Key in user_info table.)
3. review_comment - This describes Review of that skill for particular user.
4. created_by - FOREIGN_KEY refrence to the user_info table Primary Key
5. created_at - Creation Timestamp
```

### - ```user_skill_wishlist``` Table (This table will contains all the Entries of Skills associated to a particular user_id).

### Schema of Table:-
```
1. id - PRIMARY KEY
2. user_id - FOREIGN_KEY (Refrence to primary Key in user_info table.)
2. skill_id - FOREIGN_KEY (Refrence to the primary Key in the skill_set table.)
3. target_proficiency_level  - NOT_NULL (This we will be defining as the Enum Types.)
5. created_at - Creation Timestamp
6. updated_at - Updation Timestamp
```
