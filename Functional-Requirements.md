<h1 style="text-align: center">Functional Requirements</h1>

***This document describes all functional requirements that are needed for implementing this Project(Skill-Sathi). Document is divided into multiple sections each section covering one complete requirement with all its description.***

---

## ***Section1 : User Account and Authentication:-***

*This Sections describes the User Authentication related functionalities Like Registration, Login/Logout etc.*

1. User can register them on the Platform by giving necessary details(Username, Email, and Password etc). In this registration flow this Email Id needs to be verified using OTP based verification mechanism. Also this email and username would be unique to that Particular user only.

2. User should be able to Login using email/username or password.

3. User should be able to Login/Register through Social Login Flow This Social Login Flow we will be implementing through the Firebase.

4. All user can act as a Educator or Learner in the Platform as we are exchanging skills between them.

5. User should be able to Update his/her Profile details except Email and username these details should be Fixed and cannot be changed.

6. We should integrate the Password Updation flow this Again we will be implementing through the OPT based verification.

7. User would be able to see his/her Profile details completely.

---

## ***Section2 : Skill Management:-***

*This section describes how the system allows user to manage their skills existing skills and the skills user wants to learn.*

1. We need a centralized place to manage the skills. Skills can be added to this centralized place and can be removed from this centralized place. And Only Adminstrator is allowed to add the skills in this centralized place. User can suggest skills if they want to add some new one.

2. We will be having Skill Card. This card will represent all skills user is having. User can add Skills to its card. For Now we will be allowing on adding skills and not removing them.

3. We will be having Skill WishList. This List will be representing what all skills user want to Learn. User can add Skills to its wish List.

---

## ***Section3 : Educator Discovery:-***

*This section describes how the system allows user to find the educator based .*

1. Based on the Skills In the WishList of the user should be able to discover the Educator who are having thoes skills in their skill card. So The Functionality will be Like once user open a Particular skill in Wish List it starts showing up the multiple users who could be the potential Educators based on ratings, proficiency Level etc.

2. User should be able to filter eductors based on proficiency, ratings, availablity and other relevant criteria.

3. For Each particular educators profiles user must be able to see these details there Like experiences, ratings, reviews and completed teaching sessions.

## ***Section3 : Credits Management:-***

*This section describes credit management in the Platform When a user joins the Platform for First time it's will be created and initial credit Points will be added in that wallet then a user can spend these credits on Learning. Also can increase these credits by Educating.*

1. Each user will be having wallet and intial credit in that wallet.

2. If the Educator completed the Learning Sessions then some credit Point must be credited in that users credit wallet. Credits shall only be awarded after the session is marked as completed and verified.

3. Accepting a Learning request shall not generate credits.

4. For a 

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