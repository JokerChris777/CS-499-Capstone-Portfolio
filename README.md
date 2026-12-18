CS-499 Computer Science Capstone ePortfolio

Christopher Passerini | Bachelor of Science in Computer Science | Southern New Hampshire University

---

## Navigation
* [Professional Self-Assessment](#professional-self-assessment)
* [Code Review Video (Milestone One)](#code-review-video-milestone-one)
* [Enhancement One: Software Design & Engineering](#enhancement-one-software-design-and-engineering)
* [Enhancement Two: Algorithms & Data Structures](#enhancement-two-algorithms-and-data-structures)
* [Enhancement Three: Databases](#enhancement-three-databases)
* [Source Code Repository](#source-code-repository)

---

### Professional Self-Assessment

Program Journey & Career Positioning

Completing the Bachelor of Science in Computer Science program at Southern New Hampshire University and developing this capstone ePortfolio have transformed my engineering approach from solving isolated programming exercises to architecting resilient, scalable, and secure software systems. Across my coursework, I cultivated a disciplined software development lifecycle mindset—evaluating architectural trade-offs, enforcing defensive programming boundaries, and communicating technical decisions clearly to both engineering peers and non-technical stakeholders. Positioning myself for a career in backend software engineering and application security, I use this ePortfolio to demonstrate my ability to modernize legacy codebases, optimize algorithmic performance, and design persistent, secure data architectures.

Core Competencies Across the Computer Science Program
* Collaborating in a Team Environment: Throughout courses such as CS-250 (Software Development Lifecycle) and CS-320 (Software Testing, Automation, and Quality Assurance), I practiced Agile sprint planning, peer code reviews, and automated JUnit test verification. Structuring codebases with clear modular boundaries and thorough documentation ensures that teammates can review, extend, and maintain shared repositories without introducing regressions.
* Communicating with Stakeholders: Through system design documentation in IT-315 (Object-Oriented Analysis and Design) and architectural walkthroughs in CS-499, I developed the ability to translate low-level implementation details—such as concurrency controls, asymptotic complexity, and relational schemas—into clear, actionable rationales tailored to project managers, clients, and technical reviewers.
* Data Structures and Algorithms: Building on foundations from CS-260 (Data Structures and Algorithms), I analyze problems through time and space complexity trade-offs rather than relying on brute-force collection scans. Selecting appropriate structures—such as hash tables for O(1) average lookups, trees for hierarchical organization, and divide-and-conquer sorting and searching algorithms—ensures predictable system responsiveness as data volumes grow.
* Software Engineering and Databases: Courses including CS-230 (Operating Platforms), DAD-220 (Introduction to SQL), and CS-340 (Advanced Programming Concepts) shaped my ability to design normalized relational schemas, enforce ACID transaction integrity, and apply object-oriented design patterns such as Singleton, Data Access Object (DAO), and separation of concerns between business logic and persistence layers.
* Security Mindset: Informed by secure coding principles from CS-405 (Secure Coding) and IT-380 (Cybersecurity and Information Assurance), I treat security as an architectural requirement rather than an afterthought. Defensive input validation, strict domain invariants, immutability, thread synchronization, database-level constraints, and parameterized SQL queries mitigate common attack vectors, including SQL injection, race conditions, and unauthorized state corruption.

How These Artifacts Fit Together
The three enhancements presented in this ePortfolio follow a cohesive engineering progression on a single flagship application, The Gaming Room:
1. Software Design & Engineering (Milestone Two) establishes a thread-safe, defensively encapsulated Java domain model and interactive console interface.
2. Algorithms & Data Structures (Milestone Three) eliminates O(n) linear lookup bottlenecks by introducing dual ConcurrentHashMap indexes alongside custom Merge Sort, Quick Sort, and Binary Search implementations.
3. Databases (Milestone Four) integrates persistent SQLite 3 relational storage via a modular JDBC DAO layer, ensuring that game sessions, teams, and player scores persist securely across application lifecycles.

Together, these artifacts demonstrate end-to-end ownership of an application's architecture, runtime efficiency, data persistence, and security posture.

### Code Review Video (Milestone One)

Before implementing code modifications, I conducted a structured code review of The Gaming Room baseline codebase to evaluate existing functionality, expose concurrency and security flaws, and outline the enhancement roadmap across all five course outcomes:

* **[Watch the CS-499 Milestone One Code Review Video on YouTube](https://www.youtube.com/watch?v=n9wogzfiR7k)**

### Enhancement One: Software Design and Engineering

Artifact Description

For Category One (Software Design and Engineering), I selected The Gaming Room, a multiplayer game management application in Java originally created in CS-230: Operating Platforms. The baseline codebase demonstrated basic object-oriented inheritance (`Entity`, `Game`, `Team`, and `Player`) and a lazy-initialized Singleton service (GameService) tested via hard-coded statements in ProgramDriver, but lacked thread safety, defensive encapsulation, input validation, domain invariants, and an interactive user interface.

### Justification of Enhancements and Skills Demonstrated
* Thread-Safe Singleton & Lock-Free ID Generation (GameService.java): Refactored `GameService` to use double-checked locking with a volatile instance reference and replaced primitive counters with java.util.concurrent.atomic.AtomicLong (nextGameId, nextTeamId, nextPlayerId), eliminating race conditions and ConcurrentModificationException risks under concurrent access.
* Defensive Encapsulation & Immutability (Entity.java, Game.java, Team.java): Declared id and name as private final within `Entity` and wrapped internal collection getters in Collections.unmodifiableList(), preventing external callers from mutating internal state or bypassing domain validation.
* Input Validation, Normalization & Domain Invariants (Entity.java, Game.java, Team.java, Player.java): Enforced positive IDs, non-null/non-blank strings normalized via .trim(), case-insensitive duplicate prevention (equalsIgnoreCase), and score invariants (addScore(int points)) that throw an IllegalArgumentException if a score update would yield a negative balance.
* Interactive CLI & Graceful Error Recovery (ProgramDriver.java): Replaced the hard-coded test driver with a menu-driven console interface using Scanner and structured try/catch error boundaries to handle invalid input and missing records without application crashes.

Reflection on the Enhancement Process

Transforming an academic prototype into resilient software reinforced the importance of defensive programming at architectural boundaries. Synchronizing state updates while returning unmodifiable collection snapshots resolved concurrency and encapsulation vulnerabilities without complicating the public API. Building an interactive CLI also required anticipating edge cases—such as blank strings, case-insensitive naming collisions, and orphaned records—and strengthened validation discipline between the UI and domain layers.

### Course Outcomes Addressed
* Outcome 3: Evaluated concurrency overhead versus thread safety using double-checked locking (volatile) and AtomicLong.
* Outcome 4: Applied industry-standard Java practices including immutability (private final), defensive copying, and structured exception boundaries.
* Outcome 5: Mitigated state corruption, race conditions, and malformed input exploits through strict validation and domain invariants.

### Enhancement Two: Algorithms and Data Structures

### Artifact Description
For Category Two (Algorithms and Data Structures), I refactored *The Gaming Room* (`GameService`, `Game`, and `Team`) to eliminate linear performance bottlenecks in entity storage, retrieval, and leaderboard ranking. In the CS-230 baseline and Milestone Two version, entities were stored in standard `ArrayList` collections, requiring O(n) linear scans for every lookup or duplicate check.

### Justification of Enhancements and Skills Demonstrated
* Constant-Time Lookups via Dual Hash Maps: Replaced ArrayList collections with paired hash map indexes (ConcurrentHashMap<Long, Game> and ConcurrentHashMap<String, Game> in GameService, with corresponding HashMap pairs in Game and Team). Normalizing string keys to lowercase on insertion reduces duplicate checks and lookups by ID or name from O(n) to O(1) average time complexity.
* Recursive Merge Sort for Game and Team Standings: Implemented custom recursive Merge Sort methods in GameService (getGamesSortedByName()) and Game (getTeamsSortedByTotalScore()), guaranteeing O(n log n) time complexity in best, average, and worst cases without mutating underlying maps.
* In-Place Quick Sort for `Player` Leaderboards: Implemented a custom Quick Sort algorithm in Team (getPlayersSortedByScore()) that ranks players from highest to lowest score with alphabetical tie-breaking in O(n log n) average time and O(log n) recursive stack space.
* Iterative Binary Search for Sorted Queries: Implemented binarySearchGameByName() in GameService on sorted game snapshots to locate targets in O(log n) time.
* Space-Time Trade-Off Analysis: Maintaining dual hash map indexes doubles pointer memory overhead relative to a single list, and Merge Sort uses O(n) auxiliary memory for temporary sublists. This deliberate memory investment eliminates O(n) lookup bottlenecks and delivers predictable sorting performance as active sessions scale.

### Reflection on the Enhancement Process
Refactoring GameService demonstrated how data structure selection governs application scalability. Maintaining strict synchronization between the numeric ID map and normalized name map required atomic validation and dual insertion within synchronized creation methods, while preserving the original trimmed capitalization inside each immutable Entity. Writing Merge Sort and Quick Sort from scratch deepened my mastery of recursion depth, base-case termination, and multi-criteria tie-breaking.

### Course Outcomes Addressed
* Outcome 3: Reduced lookup complexity from O(n) to O(1) and implemented O(n log n) sorting and O(log n) searching algorithms with explicit space-time trade-off analysis.
* Outcome 4: Combined ConcurrentHashMap and AtomicLong utilities with unmodifiable snapshot returns to guarantee thread-safe algorithmic operations.
* Outcome 5: Validated null/blank inputs prior to key hashing and enforced score invariants to prevent data corruption.

### Enhancement Three: Databases

Artifact Description
For Category Three (Databases), I extended The Gaming Room with persistent relational database storage so active game sessions, teams, and player profiles persist across application restarts. In the original CS-230 prototype, all entities lived strictly in volatile memory lists, resulting in complete state loss when the program terminated.

### Justification of Enhancements and Skills Demonstrated
* Persistent 3NF Relational Schema (DatabaseHelper.java, schema.sql): Designed and integrated an embedded SQLite 3 relational database organizing games, teams, and players into Third Normal Form (3NF) tables with AUTOINCREMENT primary keys, ON DELETE CASCADE foreign key constraints (PRAGMA foreign_keys = ON), CHECK constraints enforcing non-negative player scores, and composite UNIQUE constraints to guarantee referential integrity.
* Data Access Object (DAO) Architecture (GameDAO.java, TeamDAO.java, PlayerDAO.java): Decoupled database persistence from core domain logic using the Java Database Connectivity (JDBC) API (sqlite-jdbc-3.55.0.0.jar), implementing full CRUD operations across all entities while hydrating the GameService Singleton's in-memory cache on startup.
* Query Security, Indexing & Automated Verification (DatabaseTest.java): Replaced dynamically string-concatenated SQL with parameterized PreparedStatement queries (? placeholders) to eliminate SQL injection vulnerabilities. Added B-tree indexes across frequently queried lookup and foreign key columns (idx_games_name, idx_teams_game_id, idx_teams_name, idx_players_team_id, and idx_players_score) to accelerate queries and leaderboard sorting, and built DatabaseTest.java alongside ProgramDriver.java to verify Create, Read, Update, Cascade Delete, and cross-session persistence.

Reflection on the Enhancement Process
Integrating a relational database into The Gaming Room reinforced clean architectural separation between object-oriented domain models and persistence layers. Coordinating uniqueness constraints and error handling across both the Java service layer and the SQLite engine required catching SQLException errors gracefully without crashing the service layer, enforcing safe resource cleanup via try-with-resources, and verifying edge cases through automated persistence tests.

### Course Outcomes Addressed
* Outcome 4: Implemented a normalized 3NF SQLite relational schema, modular JDBC DAO layer, database indexing, and automated CRUD persistence verification tests.
* Outcome 5: Eliminated SQL injection and adversarial data corruption risks using parameterized PreparedStatement queries, database-level UNIQUE and CHECK constraints, and try-with-resources connection management.

### Source Code Repository
* **[Original Baseline Code (`Artifacts`)](./Artifacts)** — Unmodified CS-230 Java files prior to capstone enhancements.
* **[Enhanced Capstone Code (`Enhanced`)](./Enhanced)** — Refactored Java and SQLite codebase incorporating all three milestone enhancements.
