# AI-Powered Resume Screener: Complete Beginner Documentation

## 1. Project Overview
**What this project does:**
Imagine you are a hiring manager who receives hundreds of resumes for a single job opening. It would take days to read all of them! This project is an automated tool that reads resumes (text files) and compares them against a job description. It gives each resume a score out of 100 based on how well it matches what the company wants.

**Main purpose:**
To save time for recruiters by automatically shortlisting the best candidates using a smart scoring system.

**Who can use it:**
* HR Departments and Recruiters.
* Small business owners hiring new staff.
* Anyone who needs to filter a large list of text documents based on specific criteria.

---

## 2. Tech Stack Used
* **Language (Backend & Frontend):** Java (Core Java)
  * *Why?* Java is a powerful, reliable language that is great for building structured applications. This project is built to demonstrate "Object-Oriented Programming" (OOP) concepts, which Java is famous for. Everything happens in the text console, so there is no separate web frontend.
* **Database:** None (File System)
  * *Why?* To keep things simple! Instead of a complex database, this project uses plain text files (`.txt`) to store all resumes and job descriptions.
* **Libraries / APIs:** Standard Java Libraries
  * *Why?* This is a pure-Java application. It uses standard built-in Java tools (like working with files, lists, and math) so you don't have to install any complicated extra software.

---

## 3. Project Folder Structure

```text
ResumeScreener - Copy/
├── data/
│   ├── resumes/        (Contains sample .txt resumes)
│   └── jobs/           (Contains sample .txt job descriptions)
├── src/main/java/com/resumescreener/
│   ├── Main.java       (The starting point of the app)
│   ├── model/          (Blueprint files for candidates, jobs, etc.)
│   ├── parser/         (Tools to read and understand text files)
│   ├── scoring/        (The math/logic that gives a score out of 100)
│   ├── observer/       (Tools that send updates, like progress bars)
│   ├── service/        (The central manager that coordinates everything)
│   └── exception/      (Custom error handlers)
├── output/             (Where the final reports get saved)
├── compile.bat         (Click this to prepare the code for Windows)
└── run.bat             (Click this to start the app on Windows)
```

**Let's explore the important folders and files:**

* **`Main.java`**: This is the front door of the application. When you run the project, this file starts the interactive menu you see in the black screen (terminal).
* **`model/` folder**: This folder holds the "templates".
  * `Candidate.java` & `Person.java`: Blueprints containing details for a person applying for a job, like their name and email.
  * `JobDescription.java`: Blueprint for what the company wants (e.g., job title, required skills).
* **`parser/` folder**: "Parser" is just a fancy word for "reader".
  * `TextResumeParser.java`: It opens a text file resume and extracts the skills, education, and years of experience so the computer can understand them instead of just seeing a wall of text.
* **`scoring/` folder**: This is the brain of the operation.
  * It has files like `KeywordMatchingStrategy.java` (checks if you have the right skills), `ExperienceWeightStrategy.java` (checks your years worked), and `EducationScoreStrategy.java` (checks your degree). These files do the math to assign points.
* **`service/ScreeningEngine.java`**: Think of this as the Orchestra Conductor. It grabs the parser to read the files, grabs the scoring brain to calculate the score, and puts everything together.

---

## 4. Complete Flow of the Project

Let's tell the story of what happens when you press "Run":

1. **You Start the App**: You run the application, and `Main.java` shows a nice menu on your screen.
2. **You Choose "Run Screening"**: You type `1` on your keyboard to begin.
3. **Reading the Target**: The app first opens the text file containing the job description (e.g., "We need a Java developer with 2 years of experience.")
4. **Reading the Resumes**: The app (specifically `ScreeningEngine.java`) goes into the `data/resumes/` folder, picks up the first candidate's text file, and reads it using the `TextResumeParser.java`. 
5. **Scoring**: 
   * It checks their skills (Are they missing any? Minus points. Do they have them all? Max points!).
   * It checks their experience length.
   * It checks their highest degree.
6. **Storing the Result**: It saves that final total score (e.g., 85/100) in its temporary memory.
7. **Repeat**: It repeats steps 4, 5, and 6 for every single resume found in the folder.
8. **Showing You**: It shows you a neat list of everyone who scored high enough to be "Shortlisted", right there on your screen!

---

## 5. Authentication Flow
*Note: This specific project is a local command-line tool, so it does not have a login or sign-up system.*
Since it runs directly on your personal computer, there are no security tokens or passwords required. Anyone who has the files on their computer can run it safely. 

---

## 6. API Flow
*Note: This project does not use internet APIs (like connecting to Google or a remote server).*
Instead, it uses **Internal Functions** to communicate:
* **Request**: The Main menu asks the `ScreeningEngine` -> *"Please screen all candidates."*
* **Process**: The Engine talks to the `Parser` -> *"Read these text files and give me structured candidate data."*
* **Response**: The Engine sends the final list of scored candidates back to the Main Menu to display on the screen.

---

## 7. Database Structure
*Note: To keep this project easy for beginners, it uses folders and `.txt` files instead of a complex database like MySQL.*

Here is how the data is structured:
* **Resumes (The "Users Table")**: Found in `data/resumes/`. Every `.txt` file is one candidate. Inside the text file, it holds rows of information like Name, Email, Skills, Education, and Experience.
* **Jobs (The "Jobs Table")**: Found in `data/jobs/`. It holds rows like Job Title, Required Skills, and Minimum Experience.

---

## 8. Important Features

* **Automated Keyword Matching**: 
  * *How it works internally:* It splits the job's required skills into a list of words. Then it checks the candidate's skills. If the job requires 5 skills and the candidate only has 3, they get a proportional score (e.g., 3/5 of the maximum 60 points available for skills).
* **Adjustable Threshold**:
  * *How it works internally:* You can decide what the passing grade is. If you set it to `80`, anyone scoring `79.9` or below is hidden from the shortlist. It's just a simple "if/else" logic check before printing the list.
* **Report Generation**:
  * *How it works internally:* When you choose to export, the system takes the list of shortlisted winners, formats the text nicely with their scores and contact info, and saves it as a brand new `.txt` file in the `output/` folder using Java's built-in file writing tools.

---

## 9. How Everything Connects Together

Imagine a factory assembly line:
1. The raw materials (text files) enter the factory. 
2. The **Parsers** act as sorting machines that unpack the raw materials and arrange them neatly into boxes (Candidate templates). 
3. The boxes move down the conveyor belt to the **Scoring** station, where robotic arms (Strategies) inspect the contents and slap a grade sticker (Score) on the box. 
4. Finally, the box reaches the end of the line, where the **Service Engine** tallies up all the stickers and hands a clipboard (the final report) to you, the factory manager (Main Menu).

---

## 10. How to Run This Project

**If you are on Windows:**
1. Open the folder `ResumeScreener - Copy`.
2. Double-click the file named `compile.bat` (this translates the human-readable code into computer code).
3. Double-click the file named `run.bat` (this opens the black terminal window and starts the interactive menu).
4. Follow the on-screen instructions (e.g., type `1` and hit Enter).

**If you are on Mac or Linux:**
1. Open your Terminal application.
2. Navigate to the `ResumeScreener - Copy` project folder using the `cd` command.
3. Type `./compile.sh` and press Enter.
4. Type `./run.sh` and press Enter.

---

## 11. Common Problems and Fixes

* **Problem**: I get an error saying `'javac' is not recognized` or `'java' is not recognized`.
  * **Fix**: Your computer does not have Java installed, or it's not set up correctly. Download and install JDK 11 or higher from the Oracle website.
* **Problem**: The app crashes when trying to read a resume.
  * **Fix**: Check the `data/resumes/` folder. Make sure the text files follow the exact format required (Name on line 1, email on line 2, etc.). If a blank line is missing, the parser gets confused.
* **Problem**: The terminal shows `/bin/bash is not recognized` on Windows.
  * **Fix**: You accidentally tried to run the `.sh` file on a Windows computer. Make sure you are using `run.bat` instead.
