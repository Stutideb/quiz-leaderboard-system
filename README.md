# Quiz Leaderboard System

## Objective
This project polls quiz data from an API, removes duplicate entries, calculates participant scores, and generates a leaderboard.

## Approach
- Polled API 10 times with delay
- Deduplicated using (roundId + participant)
- Aggregated scores per participant
- Sorted leaderboard in descending order
- Submitted final result via POST API

## Tech Stack
- Java
- HttpClient
- Gson

## How to Run

1. Compile:
javac -cp ".;gson-2.13.2.jar" Main.java

2. Run:
java -cp ".;gson-2.13.2.jar" Main

## Note
Multiple submissions were made during testing which affected API validation response.
However, the logic correctly handles deduplication and leaderboard generation.