<h1 style="text-align: center">Functional Requirements</h1>

***This document describes all functional requirements for implementing Skill-Sathi application.***

---

## ***Section1 : User Account and Authentication:-***

*This Sections describes the User Authentication related functionalities Like Registration, Login/Logout etc.*

1. User can register them on the Platform by giving necessary details(Username, Email, and Password etc). In this registration flow this Email Id needs to be verified using OTP based verification mechanism. Also this email and username would be unique to that Particular user.

2. User should be able to Login using email/username or password.

3. User should be able to Login/Register through Social Login Flow. This Flow we will be implementing through the Firebase.

4. All user can act as a Educator or Learner in the Platform as we are exchanging skills between them.

5. User should be able to Update his/her Profile details except Email and username these details should be Fixed and cannot be changed.

6. We should integrate the Password Updation flow this again we will be implementing through the OPT based verification.

7. User should able to see his/her Profile details completely.

---

## ***Section2 : Skill Management:-***

*This section describes skill Management related Functionalities.*

1. We should have a central store for storing all skills which currently our Platform offers these skills will be stored in skill_set table in Database.

2. We should have Skill Card. This card will represent all skills user is having. User can add Skills to this card. For Now only addition of skills is allowed in this card and does not support any kind of removal from this.

3. We should have Skill WishList. This List will represent what all skills user want to Learn. User can add Skills to their wish List. Removal is also not supported from wish List.

---

## ***Section3 : Educator Discovery:-***

*This section describes how the system allows user to find the educators for skill in wishlist.*

1. Based on the Skills In the WishList of the user should be able to discover the Educator who are having thoes skills in their skill card. So The Functionality will be Like once user open a Particular skill in Wish List it starts showing up the multiple users who could be the potential Educators based on ratings, proficiency Level and experience.

2. User should able to filter eductors based on proficiency, ratings and experience.

3. For Each particular educators profile user must be able to see these details there Like experience, ratings, reviews and AI generated summary of reviews and completed teaching sessions and other necessary informations.

## ***Section4 : Credits Management:-***

*This section describes the Credit Management Functionality In Platform.*

1. For simplicity we will keep the concept Like initial credits everyone will get in their wallet when they register for first time.(30 credit points).

2. User should be able to Earn credits this can be done if Educator completes session.

3. For Learner when It starts some Learning session then some credit points must Go in reserved state and From this reserved state

## ***Section4 : Learning Request Management:-***

*This section describes the request from Learner to Educator *

1. Learner should be able to send the Requests to educators. For a particular skill in wish ;list It will be able to send maximum of 3 requests only.

2. Educator shall be able to accept or reject Learning requests from the user.

3. Suppose multiple educators has accepted the request the User must confirm which one that user wants remaining automatically gets canceled state.

4. User will be able to enroll in two parallel Learning Paths.

## ***Section5 : Learning Session Management:-***

*This section describes the request from Learner to Educator *

1. The system shall create a Learning session after a Learning request is accepted and scheduling is agreed upon.

2. Every session shall have an educator, learner, skill, scheduled date, start time and duration.

3. The system shall allow user to reschedule the sessions.

4. The system shall allow user to cancel scheduled sessions.

5. The system shall maintain the status of sessions such as: Requested, Accepted, Scheduled, In Progress, 

6. The system shall allow learners to access the meeting links from the session details.

7. The system shall provides the session history to both the participants.

## ***Section6 : Communication and Interaction Management:-***

*This section describes the request from Learner to Educator *

1. Users shall be able to communicate through platform based one to one chat.

2. Users shall be able to exchange text messages.

3. Users shall be able to share relevant Learning resources.

4. The system shall maintain conversation history.


## ***Section6 : Credit Management System:-***

*This section describes the request from Learner to Educator *

1. Users shall be able to communicate through platform based one to one chat.

2. Users shall be able to exchange text messages.

3. Users shall be able to share relevant Learning resources.

4. The system shall maintain conversation history.


## ***Section6 : Reviews and Reputation Management:-***

*This section describes the request from Learner to Educator *

1. Users shall be able to communicate through platform based one to one chat.

2. Users shall be able to exchange text messages.

3. Users shall be able to share relevant Learning resources.

4. The system shall maintain conversation history.


## ***Section6 : Fraud Detection and Credit Protection:-***

*This section describes the request from Learner to Educator *

1. Users shall be able to communicate through platform based one to one chat.

2. Users shall be able to exchange text messages.

3. Users shall be able to share relevant Learning resources.

4. The system shall maintain conversation history.


## ***Section6 : Admin Management:-***

*This section describes the request from Learner to Educator *

1. Users shall be able to communicate through platform based one to one chat.

2. Users shall be able to exchange text messages.

3. Users shall be able to share relevant Learning resources.

4. The system shall maintain conversation history.