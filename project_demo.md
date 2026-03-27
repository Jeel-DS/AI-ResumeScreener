# AI-Powered Resume Screener: Demo Guide

This document walks you through exactly how the application works, step by step, using the sample data provided in the project.

## 1. Starting the Application
First, make sure you compile the code. We have already done this step, so you just need to start the application. 

Open your terminal in the `ResumeScreener - Copy` directory and run:
[.\run.bat](file:///d:/Nirma/Sem-4/Java%20Programming/Assigenment/ResumeScreener/ResumeScreener%20-%20Copy/run.bat)

## 2. The Main Menu
Upon starting, you will see the interactive console menu:
```text
  ╔══════════════════════════════════════════════════╗
  ║       AI-POWERED RESUME SCREENER  v1.0           ║
  ╚══════════════════════════════════════════════════╝

  [System details and strategies loaded...]

  ┌─────────────────────────────────────┐
  │           MAIN MENU                 │
  ├─────────────────────────────────────┤
  │  1. Run Screening                   │
  │  2. View All Results                │
  │  3. View Shortlisted Only           │
  │  4. View Top N Candidates           │
  │  5. View Candidate Detail           │
  │  6. Set Shortlist Threshold         │
  │  7. Generate / Export Report        │
  │  8. Help & File Format Guide        │
  │  0. Exit                            │
  └─────────────────────────────────────┘
  Choice: 
```

## 3. Run the Screening Process
**Enter `1`** to run the screening process. 
The system will automatically load the resume files from `data/resumes/` and compare them against the job description in `data/jobs/`. 

It will show a progress bar simulating the resume processing:
```text
[Progress Bar showing files being scanned based on strategies...]
Screening completed! Screened 8 candidates.
```

## 4. View All Results
**Enter `2`** to view the scores for everyone.
This will display a list of all candidates that were processed, their total score (out of 100), and whether they were "SHORTLISTED" or "not listed" based on the default threshold of 50.

Example:
```text
  [██████████] 100% | Sneha Desai              | Score:  92.5 | ✓ SHORTLISTED
  [██████████] 100% | Arjun Sharma             | Score:  84.0 | ✓ SHORTLISTED
  [████████░░]  80% | Priya Patel              | Score:  61.3 | ✓ SHORTLISTED
  [████░░░░░░]  40% | Ananya Reddy             | Score:  48.2 |   not listed
  ...
```

## 5. View Candidate Details
If you want to understand *why* a candidate got a specific score, **enter `5`**.
It will ask for a Candidate ID (usually their name or email). Let's say you enter **"Sneha Desai"**. 

It will break down the 92.5 score:
- **Keyword Match Score (out of 60):** How many required skills they hold.
- **Experience Score (out of 25):** If they meet or exceed the required years.
- **Education Score (out of 15):** Based on their degree level (e.g., Master's vs Bachelor's).

## 6. Adjust the Threshold
Let's say you only want the absolute best candidates and want to raise the bar.
**Enter `6`** to change the shortlist threshold.
The system will prompt you for a new number. Enter `80`.

Now, if you press **`3` (View Shortlisted Only)**, it will only show candidates who scored above 80 (e.g., Sneha and Arjun). Priya (who scored 61.3) will no longer be on this list.

## 7. Export the Results
Once you are happy with the list, **enter `7`** to generate a report.
The system will create a text file inside the `output/` folder containing the detailed breakdown of the selected candidates so you can share it with HR or the hiring manager.

## 8. Exit
**Enter `0`** when you are done to close the application.
