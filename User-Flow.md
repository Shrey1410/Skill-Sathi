<h1 style="text-align: center">Functional Requirements</h1>

***This document describes all possible user flows in our project.***

## ***Section1 : Authentication Flow of User:-***

*Either the use registring themselves through the Normal Flow or Social Login Flow they must be associated with the same Account.*

### Normal Flow of Registration:-
- User will be providing all necessary details on the Registration Page and Click on Registration button.
- User will be recieving the OTP in its provided email.
- OTP verification will happen.
- Registration will be completed.
- User will automatically gets Logged In.

### Social-Login Flow of Registration:-
- User will be choosing the Social Login Account currently we will supporting only the Google as Social Login Provider through Firebase.
- Redirected to the Social Login Page enters Detail there.
- If the user is Logging in for First Time then:-
  - Redirect that user to the registration Page Where email will be automatically filled and remaining details user will fill.
  - User will be automatically get Logged In.
- Else
  - User will be automatically Logged In.

### Login Flow:-
- User will be entering Email/UserName and Password.
- User will be automatically Logged In.

---

## ***Section2 : Skill Management:-***

- Once the user Registered properly with the Platform either using the Social Login or Normal Flow the next step is the Skill Management.
- The user will be adding Skills to its Skill Card. 
- The user will be adding Skills to its Skills WishList.
- Also If User Want to suggest some New Skill which is not available then that user can do this using suggest feature in Platform and This thing will be approved by ADMIN only.

## ***Section3 : Educator Discovery:-***

- Once the user has created its Skill Card and WishList the Next step User will be doing Is the Educator Discovery for the skills in wish List.
- User will open an item from wish list and then system starts suggesting the top rated and experencied Educators of Platform.
- User can Filter the Educators on the Basis of Ratings, Reviews/FeedBacks and Experience and Proficiency Level.

## ***Section4 : Learning Request Management:-***

- Once the user has decided the Educator then that user can send Request for Learning but Suppose If there are n no of Educators showing then it can send only 3 requests at a time For a particular skill in his wishlist.
- Educator can accepts or rejects the Request from the Learner.
- Learner can choose one Educator and confirm that Educator and then Remaining Request will automatically gets closed.
- Scheduling the sessions.
