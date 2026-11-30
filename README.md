# Sports Predictor

A Java-based NBA game prediction program that uses real team statistics and recent performance to predict the winner of a selected matchup.

## Problem

Predicting the winner of a basketball game can often rely on personal opinions or assumptions. I wanted to build a program that uses actual team statistics to make predictions in a more consistent and data-driven way.

Sports Predictor retrieves NBA data from ESPN, analyzes team performance, and calculates a prediction score for each team in a selected matchup.

## How It Works

The program retrieves NBA game and team information using the ESPN API. Users can select a matchup from the available games, and the program analyzes several statistics for both teams.

The prediction is based on three main factors:

- **Overall Record (60%)**: Considers each team's overall win percentage.
- **Home/Away Record (25%)**: Considers how the home team performs at home and how the away team performs on the road.
- **Recent Performance (15%)**: Considers each team's record over its last five completed games.

The program also adds a five-percentage-point advantage to the home team's prediction score.

After calculating both scores, the program compares them and displays its predicted winner. These scores are model scores, not guaranteed probabilities of winning.

### System Diagram

![Sports Predictor System Diagram](docs/SystemDiagram.drawio.png)

## Tech Stack

- **Java**: Main programming language
- **ESPN API**: Retrieves NBA games, team records, and schedules
- **Java HTTP Client**: Sends requests to the ESPN API
- **Gson**: Parses JSON responses
- **Terminal**: Compiling and running the program
- **Git and GitHub**: Version control and project management

## Project Structure

```text
sports-predictor/
├── src/
│   ├── Main.java
│   ├── ESPNClient.java
│   └── Predictor.java
├── lib/
│   └── gson.jar
├── docs/
│   ├── SystemDiagram.drawio.png
│   └── CS193 Eisenhower Matrix.pdf
├── .gitignore
└── README.md
```

## Setup and Installation

### Requirements

- Java 11 or newer
- Git

### 1. Clone the repository

```bash
git clone https://github.com/SohamPilli/sports-predictor.git
```

### 2. Navigate into the project folder

```bash
cd sports-predictor
```

### 3. Compile the program

```bash
javac -cp "lib/gson.jar:src" src/*.java
```

### 4. Run the program

```bash
java -cp "lib/gson.jar:src" Main
```

The program will retrieve available NBA matchups and allow you to select a game to analyze.

## Example Run

The following is an example from a test run. Actual games and statistics will vary depending on the data currently available from ESPN.

```text
SPORTS PREDICTOR

NBA Games

Select a game number: 4

Team Statistics
Utah Jazz overall: 4-17
Phoenix Suns overall: 9-10

Home and Away Records
Utah Jazz home: 2-10
Phoenix Suns road: 4-5

Recent Performance
Utah Jazz last five games: 1-4
Phoenix Suns last five games: 2-3

Prediction Scores
Utah Jazz: 23.6%
Phoenix Suns: 45.5%

Predicted Winner: Phoenix Suns
```

## Roadmap

### Completed

- [x] Retrieve NBA matchups from ESPN
- [x] Allow users to select a game
- [x] Retrieve overall team records
- [x] Calculate prediction scores using weighted statistics
- [x] Include a home-court advantage
- [x] Retrieve home and away records
- [x] Add input validation and error handling
- [x] Include recent performance using each team's last five completed games

### Future Improvements

- [ ] Add individual player performance predictions
- [ ] Expand support to other sports
- [ ] Add interactive graphs and data visualizations

## Project Planning

[View the CS193 Eisenhower Matrix](docs/CS193%20Eisenhower%20Matrix.pdf)

## Video Demonstration

https://drive.google.com/file/d/1dnkjtuROW9xfuB8IVM-5RgozbkFvbcrA/view

## Author

**Soham Pilli**
