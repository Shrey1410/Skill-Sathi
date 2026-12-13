<h1 style="text-align: center">Functional Requirements</h1>

***This document describes all possible user flows for our application.***

## ***Section1 : Authentication Flow of User:-***

*User can either register themselves using the Normal Registration Flow or Social Login Flow.*

### Normal Flow of Registration:-
1. User will register using all required Details.
2. Next step will be Email Verification Using OTP.
3. User will Enter OTP.
4. Registration will be completed.
5. User will automatically get logged In to Application.

### Login Flow:-
- User will be entering Email/UserName and Password.
- If the user has earlier used the Social-Login Flow then password in DB must be null In this case user can set password Using Forgot Password Option(only).
- User will choose Forgot Password option will recieve OTP on email Id.
- Then this OTP is verified and User can set New Password.(This will save Password In Database).
- Then User will be Logged In.

### Social-Login Flow of Registration/Login:-
- For Social-Login we currently supports only Google as Social Login Provider.
- User will click on Sign-with-Google.
- Once this Third Party Authentication Step is verified.
- Then It will be directed on a Page where user can enter necessary details username.(Only For First Time).
- Then User will be Logged In.

---

## ***Section2 : Skill Management:-***

- Once the User Successfully Logged In to the Platform either using Social Login or Normal Login Flow next step will be skill management.
- The users can add Skills to their Skill Card(This tells what skills user have). 
- The users can add Skills to their Skill WishList(This tell what skills user want to Learn).
- User can only choose thoes skills which are already their In Platform or saved In skill_set DB.
- Also If User can suggest some New Skill which is not available their that user can do this using skill suggest feature in Platform and this thing will be approved by ADMIN only.
- Admin Can add skills to the Platform Skill Set.

---

## ***Section3 : Educator Discovery:-***

- User can only Learn those things which are their in its wish List.
- User will open an item from wish list and then system starts suggesting the top Educators based on proficiency_level, experience_year and rating other factor can also be considered.
- User can filter out the Educators based on Ratings, Experience and Proficiency Level.
- User can also see their reviews and can get the AI generated summary of thoes reviews.

---

## ***Section4 : Credit Management:-***

-