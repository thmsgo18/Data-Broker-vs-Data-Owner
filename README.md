<div align="center">

# Data Broker vs Data Owner

![Multi-Agent System](https://img.shields.io/badge/Type-Multi--Agent%20System-blue?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-11-orange?style=for-the-badge&logo=openjdk)
![JADE](https://img.shields.io/badge/JADE-4.6-blue?style=for-the-badge)
![rAIson](https://img.shields.io/badge/Reasoning-rAIson-purple?style=for-the-badge)
![Maven](https://img.shields.io/badge/Build-Maven-red?style=for-the-badge&logo=apachemaven)
![License](https://img.shields.io/badge/License-Academic-lightgrey?style=for-the-badge)

**A multi-agent system for automated dataset marketplace negotiation.**

*Two autonomous agents a Data Owner and a Data Broker negotiate the sale of a dataset through a structured argumentation-based protocol, each powered by an independent reasoning engine.*

[Version francaise](README.fr.md)

</div>

---

## What is this project?

Broken-vs-Owner is a **multi-agent system** built on the [JADE](https://jade.tilab.com/) platform. It simulates a realistic data marketplace where two intelligent agents negotiate autonomously over the price, quality, and duration of a dataset access contract.

Neither agent follows hardcoded negotiation rules. Instead, each one calls its own [rAIson](https://ai-raison.com/) project (a Prolog-based argumentation engine) to reason about the current situation and decide what to do next. This makes the system fully explainable: every decision comes with a justification produced by the reasoning engine.

| Agent | Goal |
|-------|------|
| **Data Owner** | Sell at the highest price with the longest contract duration |
| **Data Broker** | Acquire high-quality data at the lowest cost, within its maximum budget |

---

## Architecture

```
Broken-vs-Owner/
├── src/
│   ├── main/java/com/brokervsowner/
│   │   ├── MainContainer.java           # JADE platform launcher
│   │   ├── config/
│   │   │   └── NegotiationConfig.java   # Negotiation parameters (rounds, step, delay)
│   │   ├── agents/
│   │   │   ├── DataOwnerAgent.java      # Data Owner agent
│   │   │   └── DataBrokerAgent.java     # Data Broker agent
│   │   ├── behaviours/
│   │   │   ├── DataOwnerBehaviour.java  # Owner negotiation state machine
│   │   │   └── DataBrokerBehaviour.java # Broker negotiation state machine
│   │   ├── model/
│   │   │   ├── Dataset.java             # Dataset definition and quality scoring
│   │   │   └── DataOffer.java           # Offer with mutable negotiation state
│   │   ├── database/
│   │   │   └── DatasetDatabase.java     # Predefined dataset catalog
│   │   └── api/
│   │       ├── RaisonApiClient.java     # rAIson REST API client
│   │       └── model/                   # API request and response models
│   └── test/java/com/brokervsowner/
│       ├── model/
│       │   ├── DatasetTest.java         # Quality score boundary tests (34 tests)
│       │   └── DataOfferTest.java       # Price/duration negotiation tests (20 tests)
│       ├── database/
│       │   └── DatasetDatabaseTest.java # Catalog access and index tests (10 tests)
│       └── api/model/
│           └── RaisonElementTest.java   # API model tests (7 tests)
├── lib/
│   └── jade.jar                         # JADE framework (not committed, see setup)
├── config.properties                    # API key + project IDs (not committed, in .gitignore)
├── config.properties.example            # Credentials template
└── pom.xml
```

---

## Negotiation Protocol

The negotiation runs as a multi-round loop driven by ACL messages exchanged over the JADE platform.

```
DataOwner                                DataBroker
    |                                        |
    |------ REQUEST (initial offer) -------->|
    |                                        |-- rAIson reasoning (price, quality, duration)
    |<------ INFORM (decision) --------------|
    |                                        |
    |-- rAIson reasoning (broker decision)   |
    |                                        |
    |------ REQUEST (counter-offer) -------->|
    |            ... up to MAX_ROUNDS ...    |
    |                                        |
    |------ REFUSE (no deal) --------------->|
```

**Step 1 Offer initiation**
The Data Owner picks a dataset from the catalog (randomly or by index) and sends an initial offer to the Data Broker: price, quality score, and duration.

**Step 2 Broker reasoning**
The Data Broker calls its rAIson project with the offer parameters. Based on price tiers, quality class, duration, and its budget ceiling, rAIson outputs one of:

| Decision | Meaning |
|----------|---------|
| `accept` | The offer is acceptable. Deal closed. |
| `reject` | The offer is unacceptable. Negotiation ends. |
| `negotiate_price` | The price is too high. Broker requests a reduction. |
| `negotiate_duration` | The duration is unsuitable. Broker requests a change. |

**Step 3 Owner reasoning**
When the broker negotiates, the Data Owner calls its own rAIson project with the current offer parameters. rAIson outputs:

| Decision | Meaning |
|----------|---------|
| `lower_price` | A price reduction is possible. Owner sends a new offer. |
| `change_duration` | A duration reduction is possible. Owner sends a new offer. |
| `reject_negotiation` | No concession is possible. Negotiation ends. |

**Step 4 Loop or terminate**
The loop repeats until a deal is reached, both sides reject, or the round limit is hit.

---

## Quality Scoring

Each dataset's quality score is computed from four weighted metrics:

| Metric | Weight | Scale |
|--------|--------|-------|
| Freshness | 40% | < 3 months = 10 / 3-6 = 8 / 6-12 = 6 / 12-24 = 4 / > 24 = 2 |
| Origin | 25% | Primary = 10 / Aggregated = 6 / Derived = 3 |
| Volume | 20% | > 1M = 10 / 100K-1M = 8 / 10K-100K = 6 / 1K-10K = 4 / < 1K = 2 |
| Granularity | 15% | Individual = 10 / Segment = 6 / Aggregate = 3 |

**score = (freshness x 0.40) + (origin x 0.25) + (volume x 0.20) + (granularity x 0.15)**

Quality classes: **High** >= 7 / **Medium** [4, 7) / **Low** < 4

---

## Dataset Catalog

| # | Name | Quality | Initial Price | Duration | Expected outcome |
|---|------|---------|--------------|----------|-----------------|
| 0 | Web Analytics Aggregated | 6.4 | 1,200 EUR | 6 months | Direct accept |
| 1 | Customer Behavior 2025 | 9.6 | 2,300 EUR | 9 months | Deal at round 3 |
| 2 | Financial Analytics Premium | 10.0 | 2,400 EUR | 6 months | Deal at round 3 |
| 3 | Market Research Q3 2025 | 6.0 | 2,500 EUR | 6 months | Deal at round 3 |
| 4 | Healthcare Synthetic Records | 8.8 | 2,600 EUR | 9 months | Deal at round 4 |
| 5 | Social Media Intelligence | 8.4 | 2,700 EUR | 12 months | Deal at round 4 |
| 6 | E-commerce Product Catalog | 6.8 | 2,800 EUR | 6 months | Deal at round 4 |
| 7 | Healthcare Records Premium | 8.8 | 4,000 EUR | unlimited | High initial price |

---

## Technologies

| Technology | Version | Role |
|------------|---------|------|
| [JADE](https://jade.tilab.com/) | 4.6 | Multi-agent platform agent lifecycle, DF yellow pages, ACL messaging |
| [rAIson](https://ai-raison.com/) | latest | Prolog-based argumentation engine for explainable agent reasoning |
| [OkHttp](https://square.github.io/okhttp/) | 4.12 | HTTP client for rAIson REST API calls |
| [Gson](https://github.com/google/gson) | 2.10 | JSON serialization and deserialization |
| [JUnit Jupiter](https://junit.org/junit5/) | 5.10 | Unit test framework |
| Java | 11 | Core language |
| Maven | 3.6+ | Build system and dependency management |

---

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- A rAIson account with two configured reasoning projects (one per agent)
- `jade.jar` placed manually in `lib/` download **jadeBin** from [jade.tilab.com](https://jade.tilab.com/download/jade/) and extract `jade.jar` into the `lib/` directory

---

## Setup

**1. Clone the repository**
```bash
git clone https://github.com/thmsgo18/Data-Broker-vs-Data-Owner.git
cd Data-Broker-vs-Data-Owner
```

**2. Place jade.jar in lib/**
Download jadeBin from [jade.tilab.com](https://jade.tilab.com/download/jade/), extract it, and copy `jade.jar` into the `lib/` directory.

**3. Configure your API key**
```bash
cp config.properties.example config.properties
```
Then edit `config.properties`:
```properties
raison.api.key=YOUR_API_KEY_HERE
```

**4. Set your rAIson project IDs**

In `config.properties`:
```properties
raison.owner.project.id=YOUR_OWNER_PROJECT_ID
raison.broker.project.id=YOUR_BROKER_PROJECT_ID
```

**5. Adjust negotiation parameters** in `MainContainer.java`:
```java
NegotiationConfig.MAX_ROUNDS                   = 5;    // maximum number of rounds
NegotiationConfig.PRICE_REDUCTION_STEP_PERCENT = 0.10; // 10% price reduction per round
```

---

## Tests

The project includes a JUnit 5 test suite covering the core business logic (71 tests, 0 failures). The JADE behaviours and the rAIson HTTP client are not unit-tested as they require a live JADE runtime and a network connection.

| Test class | Tests | What is covered |
|------------|-------|-----------------|
| `DatasetTest` | 34 | All boundary values of `calculateQualityScore()` for each metric (freshness, origin, volume, granularity), and every dataset in the catalog |
| `DataOfferTest` | 20 | `lowerPrice()` (step, multiple reductions), `reduceDuration()` (full tier sequence), Raison mappings, labels |
| `DatasetDatabaseTest` | 10 | Valid and invalid index access, expected names/prices, `getRandomOffer()` |
| `RaisonElementTest` | 7 | Construction, `addParameter()` (list creation, multiple additions, string values) |

```bash
mvn test
```

---

## Running the Project

```bash
mvn compile exec:java
```

**Step 1 — JADE starts, negotiation is paused**

The JADE GUI opens and the dataset catalog is printed in the terminal. The program then prints:

```
JADE started. Go to Tools > Start Sniffer, then sniff both agents.
Press Enter when ready to start the negotiation...
```

The negotiation has not started yet. Take the time you need to set up the Sniffer:
1. In the JADE GUI, go to **Tools > Start Sniffer**
2. Right-click on **DataOwner** → *Sniff this agent*
3. Right-click on **DataBroker** → *Sniff this agent*

**Step 2 — Start the negotiation**

Press **Enter** in the terminal. The negotiation begins immediately and the exchange of ACL messages appears in the Sniffer.

**Step 3 — Read the results, then quit**

When the negotiation ends (deal or failure), the terminal prints the final result and waits:

```
Press Enter to quit.
```

The JADE GUI and Sniffer stay open. Take as long as you need to inspect the messages. Press **Enter** to shut everything down.

---

**To force a specific dataset** instead of random selection, pass its index as an argument in `MainContainer.java`:
```java
new Object[]{0}  // dataset index 0 Web Analytics Aggregated
```

---

## Academic Context

This project was developed as part of the **Intelligent Agents** course, Master IAD, Semester 2. It demonstrates the design of a multi-agent system integrating JADE with an external argumentation-based reasoning engine, enabling fully autonomous and explainable agent decisions without any hardcoded negotiation logic.

---

## Report

For more information, the full project report is available in this repository: [Project_Report_Broker_vs_Owner_Agents_Intelligents.pdf](Project_Report_Broker_vs_Owner_Agents_Intelligents.pdf)

---

## Author

[Thomas Gourmelen](https://github.com/thmsgo18)
