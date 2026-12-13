# 🎄 Advent of Code Kotlin Solver & CLI

[![Advent of Code](https://img.shields.io/badge/Advent%20of%20Code-2026-009900?style=flat-square)](https://adventofcode.com) 
[![Advent of Code](https://img.shields.io/badge/Advent%20of%20Code-2025-FFFF66?style=flat-square)](https://adventofcode.com) 

[![Language: Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org) 
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg?style=flat-square)](LICENSE) 
[![GitHub stars](https://img.shields.io/github/stars/konokol/advent-of-code?style=flat-square)](https://github.com/konokol/advent-of-code/stargazers) 
[![GitHub last commit](https://img.shields.io/github/last-commit/konokol/advent-of-code?style=flat-square)](https://github.com/konokol/advent-of-code)
[![Tests](https://img.shields.io/github/actions/workflow/status/konokol/advent-of-code/ci.yml)](https://github.com/konokol/advent-of-code)

A Kotlin runner for [Advent of Code](https://adventofcode.com/) puzzles with an interactive terminal CLI, automatic input downloader, local caching, and automatic solution discovery.

## 📅 2026 Progress & Benchmarks

| Day | Puzzle                                                        | Part 1 | Part 2 | Solution                                                               |  Runtime  |
|:---:|:--------------------------------------------------------------|:------:|:------:|:-----------------------------------------------------------------------|:---------:|
| 01  | [Dusty Shed](https://adventofcode.com/2026/day/1)             |   ⭐   |   ⭐   | [Day01.kt](src/main/kotlin/com/pancoku/adventofcode/year2026/Day01.kt) |  `~5ms`   |
| 02  | [Fulminating Farmland](https://adventofcode.com/2026/day/2)   |   ⭐   |   ⭐   | [Day02.kt](src/main/kotlin/com/pancoku/adventofcode/year2026/Day02.kt) |  `~1ms`   |
| 03  | [Foggy Forest](https://adventofcode.com/2026/day/3)           |   ⭐   |   ⭐   | [Day03.kt](src/main/kotlin/com/pancoku/adventofcode/year2026/Day03.kt) |  `~80ms`  |
| 04  | [Perilous Pier](https://adventofcode.com/2026/day/4)          |   ⭐   |   ⭐   | [Day04.kt](src/main/kotlin/com/pancoku/adventofcode/year2026/Day04.kt) |  `~30ms`  |
| 05  | [Rhythmic Factory](https://adventofcode.com/2026/day/5)       |   ⭐   |   ⭐   | [Day05.kt](src/main/kotlin/com/pancoku/adventofcode/year2026/Day05.kt) |  `~30ms`  |
| 06  | [Obscured Airfield](https://adventofcode.com/2026/day/6)      |   ⭐   |   ⭐   | [Day06.kt](src/main/kotlin/com/pancoku/adventofcode/year2026/Day06.kt) |  `~30ms`  |
| 07  | [Lava Flows](https://adventofcode.com/2026/day/7)             |   ⭐   |   ⭐   | [Day07.kt](src/main/kotlin/com/pancoku/adventofcode/year2026/Day07.kt) |  `~2ms`   |
| 08  | [Word Pass](https://adventofcode.com/2026/day/8)              |   ⭐   |   ⭐   | [Day08.kt](src/main/kotlin/com/pancoku/adventofcode/year2026/Day08.kt) |  `~1ms`   |
| 09  | [Peaceful Parlor](https://adventofcode.com/2026/day/9)        |   ⭐   |   ⭐   | [Day09.kt](src/main/kotlin/com/pancoku/adventofcode/year2026/Day09.kt) |  `~50ms`  |
| 10  | [Icy Expanse](https://adventofcode.com/2026/day/10)           |   ⭐   |   ⭐   | [Day10.kt](src/main/kotlin/com/pancoku/adventofcode/year2026/Day10.kt) | `~1500ms` |
| 11  | [Sprawling Warehouse](https://adventofcode.com/2026/day/11)   |   ⭐   |   ⭐   | [Day11.kt](src/main/kotlin/com/pancoku/adventofcode/year2026/Day11.kt) | `~100ms`  |
| 12  | [Unfathomable Workshop](https://adventofcode.com/2026/day/12) |   ⭐   |   ⏳   | [Day12.kt](src/main/kotlin/com/pancoku/adventofcode/year2026/Day12.kt) |  `~50ms`   |
---

## ✨ Features

- **🕹️ Interactive CLI:** Manage active year, download inputs, and execute daily puzzle solutions directly from the terminal.
- **📥 Automatic Input Downloader:** Fetches puzzle inputs over the network and caches them locally in `.inputs/` to prevent redundant server requests.
- **🔌 Automatic Solution Discovery:** Automatically discovers new daily solutions using ServiceLoader and annotation processing.
- **⚡ On-Demand Execution:** Solvers are loaded lazily when requested by commands.

---

## 🚀 Getting Started

### 1. Configure Input Data

You can provide puzzle inputs in two ways:

#### Option A: Manual Input Placement (Recommended 🌟)
Since session cookies and AWS WAF tokens can expire quickly, you can save puzzle inputs directly to local cache without any authentication issues:
1. Open `https://adventofcode.com/<year>/day/<day>/input` in your web browser.
2. Save/paste the raw input text to the root project folder:
   ```text
   .inputs/<year>/day<XX>.txt
   ```
   *(e.g., `.inputs/2026/day01.txt` or `.inputs/2025/day02.txt`)*

Once cached locally, inputs are stored permanently and loaded instantly without making network requests or encountering cookie expiration.

#### Option B: Automated Network Fetching
Create a `session.txt` file in the root project folder containing your full Advent of Code cookie header copied from browser DevTools (Network tab $\rightarrow$ Request Headers $\rightarrow$ Cookie):

```text
session=your_session_cookie_here; aws-waf-token=...
```

*(Note: `session.txt` and `.inputs/` are excluded in `.gitignore` to keep credentials and inputs private).*

### 2. Run the Application

```bash
./gradlew :adventofcode:run --console=plain
```

![outputs](https://github.com/user-attachments/assets/d6d44802-7b5d-4cf9-9a50-27eb9136c6d3)

---

## 🕹️ CLI Commands

| Command              | Description                                          | Example     |
|:---------------------|:-----------------------------------------------------|:------------|
| `year`               | Displays the currently active year                   | `year`      |
| `year <YYYY>`        | Changes the active year                              | `year 2026` |
| `input <day>`        | Fetches or loads cached input for specified day      | `input 1`   |
| `solve <day> [part]` | Solves the problem for day (Part 1, Part 2, or both) | `solve 1 2` |
| `help`               | Displays the help menu                               | `help`      |
| `exit`               | Exits the application                                | `exit`      |

---

## 🧪 Running Unit Tests

```bash
./gradlew test
```

---

## 📄 License

This project is licensed under the MIT License.
