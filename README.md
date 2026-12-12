# Attendance-Tracker
A simple Attendance Tracker app (for now) which will refine my UI/UX skills along with Kotlin.

The app will be a blend of ui.theme (Jetpack Compose) components and layout xml. Java maybe used throughout the app.

Also, since I admire AnkiDroid (also a part-time contributor there) and am fond of their AI Policy, I will be not using any form of LLMs to code generically throughout the entire app (and if anyone wishes to contribute they must strictly follow this too). However, AI/LLMs may be used for research/debugging and whenever used will be explicitly mentioned.

External Libraries/Dependencies used:

Room-Used for all the Database storing done inside a SQLite DB, learning experience for me since I usually work with NoSQL based databases. 

The revised db structure is:
attendance: contains id, subjectId, date, isPresent, lectureCount (FOR per day attendance)
subjects: id, name, target, startAttended, startTotal, colorIndex

the subjectId inside 'attendance' has a foreignKey relation with id of the 'subjects' table

Kizitonwose CalendarView: Used instead of the native CalendarView, comes with a few predefined methods, scrolling across months is easier.

Mikhael Lopez's CircularProgressBar: Easy to set up alternative for Android's material CircularProgressIndicator, may remove later to reduce apk size.
