CS-499 Computer Science Capstone ePortfolio

Christopher Passerini | Bachelor of Science in Computer Science | Southern New Hampshire University

## Navigation
* [Professional Self-Assessment](#professional-self-assessment)
* [Code Review Video (Milestone One)](#code-review-video-milestone-one)
* [Enhancement One: Software Design & Engineering](#enhancement-one-software-design-and-engineering)
* [Enhancement Two: Algorithms & Data Structures](#enhancement-two-algorithms-and-data-structures)
* [Enhancement Three: Databases](#enhancement-three-databases)
* [Source Code Repository](#source-code-repository)

Professional Self-Assessment

Program Journey & Career Positioning

Completing the Bachelor of Science in Computer Science program at Southern New Hampshire University and developing this capstone ePortfolio have transformed my engineering approach from solving isolated programming exercises to architecting resilient, scalable, and secure software systems. Across my coursework, I cultivated a disciplined software development lifecycle mindset—evaluating architectural trade-offs, enforcing defensive programming boundaries, and communicating technical decisions clearly to both engineering peers and non-technical stakeholders. Positioning myself for a career in backend software engineering and application security, this ePortfolio demonstrates my ability to modernize legacy codebases, optimize algorithmic performance, and design persistent, secure data architectures.

Core Competencies Across the Computer Science Program
* Collaborating in a Team Environment: Throughout courses such as CS-250 (Software Development Lifecycle) and CS-320 (Software Testing, Automation, and Quality Assurance), I practiced Agile sprint planning, peer code reviews, and automated JUnit test verification. Structuring codebases with clear modular boundaries and thorough documentation ensures that teammates can review, extend, and maintain shared repositories without introducing regressions.
* Communicating with Stakeholders: Through system design documentation in IT-315 (Object-Oriented Analysis and Design) and architectural walkthroughs in CS-499, I developed the ability to translate low-level implementation details—such as concurrency controls, asymptotic complexity, and relational schemas—into clear, actionable rationales tailored to project managers, clients, and technical reviewers.
* Data Structures and Algorithms: Building on foundations from CS-260 (Data Structures and Algorithms), I analyze problems through time and space complexity trade-offs rather than relying on brute-force collection scans. Selecting appropriate structures—such as hash tables for O(1) average lookups, trees for hierarchical organization, and divide-and-conquer sorting and searching algorithms—ensures predictable system responsiveness as data volumes grow.
* Software Engineering and Databases: Courses including CS-230 (Operating Platforms), DAD-220 (Introduction to SQL), and CS-340 (Advanced Programming Concepts) shaped my ability to design normalized relational schemas, enforce ACID transaction integrity, and apply object-oriented design patterns such as Singleton, Data Access Object (DAO), and separation of concerns between business logic and persistence layers.
* Security Mindset: Informed by secure coding principles from CS-405 (Secure Coding) How These Artifacts Fit Togetherand IT-380 (Cybersecurity and Information Assurance), I treat security as an architectural requirement rather than an afterthought. Defensive input validation, strict domain invariants, immutability, thread synchronization, database-level constraints, and parameterized SQL queries mitigate common attack vectors, including SQL injection, race conditions, and unauthorized state corruption.

How These Artifacts Fit Together
The three enhancements presented in this ePortfolio follow a cohesive engineering progression on a single flagship application, The Gaming Room:
1. Software Design & Engineering (Milestone Two) establishes a thread-safe, defensively encapsulated Java domain model and interactive console interface.
2. Algorithms & Data Structures (Milestone Three) eliminates O(n) linear lookup bottlenecks by introducing dual ConcurrentHashMap indexes alongside custom Merge Sort, Quick Sort, and Binary Search implementations.
3. Databases (Milestone Four) integrates persistent SQLite 3 relational storage via a modular JDBC DAO layer, ensuring that game sessions, teams, and player scores persist securely across application lifecycles.

Together, these artifacts demonstrate end-to-end ownership of an application's architecture, runtime efficiency, data persistence, and security posture.

Code Review Video (Milestone One)

Before implementing code modifications, I conducted a structured code review of The Gaming Room baseline codebase to evaluate existing functionality, expose concurrency and security flaws, and outline the enhancement roadmap across all five course outcomes:

([Watch the CS-499 Milestone One Code Review Video on YouTube](https://www.youtube.com/watch?v=n9wogzfiR7k))

