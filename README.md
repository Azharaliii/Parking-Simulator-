# 🚗 Parking Simulator — DSA Project

> A fully-featured **Parking Management System** built in **Java**, demonstrating real-world applications of **8 core Data Structures & Algorithms** with a **MySQL** persistent backend and a rich **Java Swing GUI**.

![Parking Simulator Dashboard](DSA~$.png)

---

## 📌 Table of Contents

- [Overview](#-overview)
- [Features](#-features)
- [Data Structures Used](#-data-structures-used)
- [Project Architecture](#-project-architecture)
- [Project Structure](#-project-structure)
- [Database Schema](#-database-schema)
- [Prerequisites](#-prerequisites)
- [Setup & Run](#-setup--run)
- [How to Use](#-how-to-use)
- [Running Tests](#-running-tests)
- [Technologies](#-technologies)
- [Authors](#-authors)

---

## 🧠 Overview

This project simulates a real parking lot system where cars queue up, get assigned to slots, and can be removed — all tracked in a MySQL database. It is built as a **Data Structures & Algorithms (DSA)** university project to demonstrate how classical DSA concepts solve real engineering problems.

There are **two versions** of the project:

| Version | Entry Point | Description |
|---|---|---|
| **Simple** | `ParkingSimulator.java` | Single-file version, basic GUI |
| **Advanced** | `src/Main.java` | Full layered architecture with all DSA implementations |

---

## ✨ Features

- 🚘 **Add cars** to a waiting queue (with duplicate detection)
- 🅿️ **Park cars** from the queue into the nearest available slot
- ❌ **Remove cars** by slot number or car plate number
- ↩️ **Undo** the last park or remove action
- ⭐ **VIP priority** — VIP cars jump to the front of the queue
- 🔒 **Reserve** specific parking slots in advance
- 📊 **Statistics** — occupancy rate, hourly bar chart, history log
- 💳 **Billing** — calculate parking fees based on duration
- 🗂️ **History** — full log of all entry/exit events, sortable by time or slot
- 💾 **Persistent storage** — all state survives app restarts via MySQL
- 🎨 **Modern GUI** — dark-themed Swing interface with animated slot cards

---

## 🏗️ Data Structures Used

Every DSA choice is deliberate and documented in the source code with Big-O analysis.

| # | Data Structure | Class | Purpose | Complexity |
|---|---|---|---|---|
| 1 | **Min-Heap** | `FreeSlotHeap` | Always assigns the lowest-ID (nearest-entrance) free slot | `O(log n)` assign/free |
| 2 | **Priority Queue** | `PriorityCarQueue` | VIP cars served before regular cars | `O(log n)` enqueue/dequeue |
| 3 | **HashMap** | `CarHashMap` | O(1) duplicate check and car lookup by plate number | `O(1)` average |
| 4 | **Stack** | `UndoStack` | Undo the last park or remove action | `O(1)` push/pop |
| 5 | **Red-Black BST** | `SlotTreeMap` | Ordered slot storage, range queries by occupancy time | `O(log n)` |
| 6 | **Weighted Graph** | `ZoneGraph` | Models physical connections between zones/slots | — |
| 7 | **Dijkstra's Algorithm** | `ZoneGraph` | Finds the nearest free slot from the entrance | `O((V+E) log V)` |
| 8 | **Merge Sort** | `MergeSortHistory` | Sorts parking history for analytics display | `O(n log n)` |
| 9 | **Linked List Queue** | `LinkedQueue` | Custom generic linked-node queue (ADT) | `O(1)` enqueue/dequeue |

### Why not just use Java's built-ins?

Each custom implementation replaces a naive baseline:

- `FreeSlotHeap` → replaces `O(n)` linear scan for free slot with `O(log n)` heap
- `CarHashMap` → replaces `O(n)` duplicate scan with `O(1)` hash lookup
- `MergeSortHistory` → replaces `Collections.sort()` to demonstrate manual merge sort
- `UndoStack` → replaces no-undo baseline with `O(1)` action reversal

---

## 🏛️ Project Architecture

```
┌─────────────────────────────────────────┐
│              GUI Layer                  │
│  MainFrame, ControlPanel, SlotGridPanel │
│  HistoryChartPanel, OccupancyRingPanel  │
│  Dialogs: AddCarDialog, BillingDialog   │
└───────────────┬─────────────────────────┘
                │  calls
┌───────────────▼─────────────────────────┐
│           Service Layer                 │
│           ParkingService                │
│  (coordinates all DSA + DB operations)  │
└──────┬────────────────────┬─────────────┘
       │ uses               │ calls
┌──────▼──────┐    ┌────────▼────────────┐
│  DS Layer   │    │    Database Layer   │
│  src/ds/    │    │  DatabaseManager   │
│  CarHashMap │    │  MySQL / JDBC      │
│  FreeSlotH. │    └─────────────────────┘
│  ZoneGraph  │
│  UndoStack  │
│  etc.       │
└─────────────┘
```

**Layering rules (strictly enforced):**
- GUI calls `ParkingService` only — no SQL in GUI classes
- `ParkingService` calls both DS layer and `DatabaseManager`
- `DatabaseManager` contains all SQL — no Swing/business logic

---

## 📁 Project Structure

```
DSA Project/
│
├── ParkingSimulator.java        ← Simple single-file version (entry point)
├── setup_database.sql           ← SQL script to manually create DB & tables
├── compile.bat                  ← One-click compile script (Windows)
├── run.bat                      ← One-click run script (Windows)
├── README.md                    ← You are here
│
├── lib/
│   └── mysql-connector-j-*.jar  ← MySQL JDBC driver (required)
│
└── src/
    ├── Main.java                ← Advanced version entry point
    │
    ├── model/
    │   ├── Car.java             ← Car entity (plate, color, VIP flag, entry time)
    │   ├── Node.java            ← Generic linked-list node
    │   └── ParkingBox.java      ← Parking slot entity (id, availability, reservation)
    │
    ├── ds/                      ← All custom Data Structure implementations
    │   ├── QueueADT.java        ← Queue interface (ADT definition)
    │   ├── LinkedQueue.java     ← Linked-list queue (implements QueueADT)
    │   ├── PriorityCarQueue.java← Min-heap priority queue for cars (VIP first)
    │   ├── FreeSlotHeap.java    ← Min-heap of free slot IDs
    │   ├── CarHashMap.java      ← Open-addressing HashMap for car lookup
    │   ├── UndoStack.java       ← ArrayDeque-backed stack for undo
    │   ├── SlotTreeMap.java     ← TreeMap-backed BST for slot range queries
    │   ├── ZoneGraph.java       ← Adjacency-list graph + Dijkstra's algorithm
    │   └── MergeSortHistory.java← Manual merge sort for history records
    │
    ├── service/
    │   ├── ParkingService.java  ← Business logic (coordinates DS + DB)
    │   └── Action.java          ← Undo action record (PARK / REMOVE)
    │
    ├── db/
    │   ├── DatabaseManager.java ← All JDBC/SQL operations
    │   └── HistoryRecord.java   ← DTO for car history entries
    │
    ├── exceptions/
    │   ├── DuplicateCarException.java
    │   ├── EmptyQueueException.java
    │   ├── QueueFullException.java
    │   └── SlotUnavailableException.java
    │
    └── gui/
        ├── MainFrame.java           ← Main application window
        ├── ControlPanel.java        ← Left sidebar buttons
        ├── SlotGridPanel.java       ← Parking slot grid display
        ├── SlotCard.java            ← Individual slot card (animated)
        ├── LogTablePanel.java       ← History log table
        ├── HistoryChartPanel.java   ← Hourly bar chart
        ├── OccupancyRingPanel.java  ← Ring/donut occupancy chart
        ├── theme/
        │   └── Theme.java           ← Color palette and fonts
        └── dialogs/
            ├── AddCarDialog.java    ← Add car dialog
            └── BillingDialog.java   ← Billing/fee calculator dialog

test/
└── ds/
    ├── CarHashMapTest.java
    ├── FreeSlotHeapTest.java
    ├── LinkedQueueTest.java
    └── PriorityCarQueueTest.java
```

---

## 🗄️ Database Schema

Database name: **`parking_system`**

### `parking_slots`
| Column | Type | Description |
|---|---|---|
| `slot_id` | INT (PK) | Slot number (1–10) |
| `is_available` | BOOLEAN | True if empty |
| `car_number` | VARCHAR(64) | Plate number of parked car |
| `car_color` | VARCHAR(64) | Car color |
| `is_vip` | BOOLEAN | VIP flag |
| `reserved_until` | DATETIME | Reservation expiry |

### `cars_queue`
| Column | Type | Description |
|---|---|---|
| `id` | INT AUTO_INCREMENT | Row ID |
| `car_number` | VARCHAR(64) | Plate number |
| `car_color` | VARCHAR(64) | Car color |
| `is_vip` | BOOLEAN | VIP priority |
| `position` | INT | Queue position |

### `car_history`
| Column | Type | Description |
|---|---|---|
| `log_id` | INT AUTO_INCREMENT | Log entry ID |
| `car_number` | VARCHAR(64) | Plate number |
| `car_color` | VARCHAR(64) | Car color |
| `parked_in_slot` | INT | Which slot |
| `is_vip` | BOOLEAN | VIP flag |
| `entry_time` | TIMESTAMP | When parked |
| `exit_time` | TIMESTAMP | When removed (NULL if still parked) |

### `reservations`
| Column | Type | Description |
|---|---|---|
| `id` | INT AUTO_INCREMENT | Reservation ID |
| `slot_id` | INT | Reserved slot |
| `car_number` | VARCHAR(64) | Reserving car |
| `reserved_from` | DATETIME | Start time |
| `reserved_until` | DATETIME | End time |

---

## ✅ Prerequisites

| Requirement | Version | Notes |
|---|---|---|
| **Java JDK** | 11 or higher | [Download](https://www.oracle.com/java/technologies/downloads/) |
| **MySQL Server** | 8.x | Must be running on `localhost:3306` |
| **MySQL Connector/J** | Any 8.x or 9.x | Place JAR in `lib\` folder |

---

## 🚀 Setup & Run

### Step 1 — Clone / Download the project
```
git clone https://github.com/your-username/parking-simulator.git
cd parking-simulator
```

### Step 2 — Set up the database

**Option A:** Run the provided SQL script in MySQL Workbench:
```sql
-- Open setup_database.sql in MySQL Workbench and click Execute (⚡)
```

**Option B:** Run from command line:
```bash
mysql -u root -p < setup_database.sql
```

> ℹ️ The app also auto-creates the database on first launch if you skip this step.

### Step 3 — Add MySQL Connector JAR

Download **MySQL Connector/J** from https://dev.mysql.com/downloads/connector/j/

Place the `.jar` file in a `lib\` folder inside the project root:
```
DSA Project/
└── lib/
    └── mysql-connector-j-9.3.0.jar
```

### Step 4 — Update your MySQL password

Open `ParkingSimulator.java` (line ~535) and update:
```java
private static final String DB_PASS = "your_password_here";
```

For the advanced version, also update `src/db/DatabaseManager.java` (line ~31).

### Step 5 — Compile & Run

**Windows (Easy way):**
```
Double-click compile.bat   ← compiles the project
Double-click run.bat       ← launches the app
```

**Windows (Command line):**
```powershell
# Simple version
javac -cp "lib\*" ParkingSimulator.java
java -cp "lib\*;." ParkingSimulator

# Advanced version
javac -cp "lib\*" -d out src\Main.java src\model\*.java src\ds\*.java src\service\*.java src\db\*.java src\exceptions\*.java src\gui\*.java src\gui\dialogs\*.java src\gui\theme\*.java
java -cp "lib\*;out" Main
```

**Linux/macOS:**
```bash
# Simple version
javac -cp "lib/*" ParkingSimulator.java
java -cp "lib/*:." ParkingSimulator
```

---

## 🎮 How to Use

| Action | What happens |
|---|---|
| **Add Car to Queue** | Enter plate + color. Car joins the waiting queue |
| **Park Car from Queue** | Highest-priority car gets assigned to the nearest free slot |
| **Remove Car** | Remove by slot number or plate number. Triggers billing |
| **Undo** | Reverses the last park or remove action |
| **View Queue** | Shows all cars currently waiting |
| **View Parking Lot** | Shows all slot states |
| **Statistics** | Occupancy count, ring chart, hourly bar chart |
| **History / Billing** | Full log of entries and exits with fee calculation |
| **Reserve Slot** | Lock a slot for a specific car until a future time |

### Supported Car Colors
`red` · `blue` · `green` · `black` · `yellow` · `grey` · `gray` · `orange` · `purple` · `pink` · `brown` · `silver` · `white`

---

## 🧪 Running Tests

Unit tests are in `test/ds/` and cover the core data structures:

```powershell
# Compile tests
javac -cp "lib\*;src" -d out test\ds\*.java src\ds\*.java src\model\*.java src\exceptions\*.java

# Run individual test
java -cp "lib\*;out" CarHashMapTest
java -cp "lib\*;out" FreeSlotHeapTest
java -cp "lib\*;out" LinkedQueueTest
java -cp "lib\*;out" PriorityCarQueueTest
```

| Test File | What it tests |
|---|---|
| `CarHashMapTest` | Insert, lookup, duplicate detection, remove |
| `FreeSlotHeapTest` | Mark free, next free slot, heap order |
| `LinkedQueueTest` | Enqueue, dequeue, isEmpty, overflow |
| `PriorityCarQueueTest` | VIP ordering, capacity limits |

---

## 🛠️ Technologies

| Technology | Purpose |
|---|---|
| **Java 21** | Core language |
| **Java Swing** | Desktop GUI framework |
| **MySQL 8.x** | Persistent storage |
| **JDBC** | Java ↔ MySQL connection |
| **JUnit-style manual tests** | Unit testing the DS layer |

---

## 👨‍💻 Authors

| Field | Details |
|---|---|
| **Name** | Azhar Ali |
| **GitHub** | [@Azharaliii](https://github.com/Azharaliii) |
| **Student ID** | 023-24-0521 |
| **University** | Sukkur IBA University |
| **Course** | Data Structures & Algorithms |

> 🎓 Built as a **DSA course project** at **Sukkur IBA University**.

---

## 📄 License

This project is for **educational purposes only**.
