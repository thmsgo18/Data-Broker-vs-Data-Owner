# Broken-vs-Owner

![Multi-Agent System](https://img.shields.io/badge/Multi--Agent%20System-JADE-blue)
![Java](https://img.shields.io/badge/Java-11-orange)
![Build](https://img.shields.io/badge/Build-Maven-red)
![Reasoning](https://img.shields.io/badge/Reasoning-rAIson-purple)
![License](https://img.shields.io/badge/License-Academic-lightgrey)

A multi-agent system simulating an automated dataset marketplace negotiation between a **Data Owner** and a **Data Broker**. Each agent reasons autonomously using the **rAIson** argumentation platform to make decisions throughout a structured negotiation protocol.

---

## Overview

This project implements a multi-agent negotiation system built on the **JADE** (Java Agent DEvelopment Framework) platform. A Data Owner holds a dataset and proposes an offer to a Data Broker. Both agents use the rAIson API — a Prolog-based argumentation engine — to reason about offers and make decisions independently, without any hardcoded negotiation logic.

The system models a realistic data marketplace scenario where:
- The Data Owner wants to sell at the highest price with the longest contract possible.
- The Data Broker wants to acquire high-quality data at the lowest cost, with a duration adapted to its needs.

---

## Architecture

```
Broken-vs-Owner/
├── src/main/java/com/brokenvsowner/
│   ├── MainContainer.java           # JADE platform launcher
│   ├── config/
│   │   └── NegotiationConfig.java   # Negotiation parameters
│   ├── agents/
│   │   ├── DataOwnerAgent.java      # Data Owner agent
│   │   └── DataBrokerAgent.java     # Data Broker agent
│   ├── behaviours/
│   │   ├── DataOwnerBehaviour.java  # Owner negotiation state machine
│   │   └── DataBrokerBehaviour.java # Broker negotiation state machine
│   ├── model/
│   │   ├── Dataset.java             # Dataset with quality scoring
│   │   └── DataOffer.java           # Offer with negotiation state
│   ├── database/
│   │   └── DatasetDatabase.java     # Predefined dataset catalog
│   └── api/
│       ├── RaisonApiClient.java     # rAIson REST API client
│       └── model/                   # API response models
├── lib/
│   └── jade.jar                     # JADE framework
├── config.properties                # API key (not committed)
├── config.properties.example        # API key template
└── pom.xml
```

---

## Negotiation Protocol

The negotiation follows a structured multi-round protocol:

**1. Offer Initiation**
The Data Owner selects a dataset from the catalog (randomly or by index) and sends an initial offer containing the price, quality score, and duration to the Data Broker.

**2. Broker Reasoning (rAIson)**
The Data Broker receives the offer and calls its rAIson project to reason about it. Based on price, quality, duration, and its maximum negotiation price, rAIson returns one of four decisions:
- `accept` — the offer is acceptable as-is.
- `reject` — the offer is unacceptable and not worth negotiating.
- `negotiate_price` — the price is too high; the broker requests a reduction.
- `negotiate_duration` — the duration is unsuitable; the broker requests a change.

**3. Owner Reasoning (rAIson)**
If the broker requests a negotiation, the Data Owner calls its own rAIson project with the broker's decision and its current offer constraints (floor price, minimum duration). rAIson returns:
- `lower_price` — the price can be reduced by one step.
- `change_duration` — the duration can be reduced by one tier.
- `reject_negotiation` — no concession is possible (floor or minimum reached).

**4. Counter-offer or Termination**
Based on the rAIson decision, the Data Owner either sends a modified offer back to the broker or terminates the negotiation. The loop continues until a deal is reached, both sides reject, or the maximum number of rounds is exhausted.

```
DataOwner                          DataBroker
    |--- REQUEST (offer) ------------>|
    |                                 |-- rAIson reasoning
    |<-- INFORM (decision) -----------|
    |-- rAIson reasoning              |
    |--- REQUEST (counter-offer) ---->|
    |         ... (up to MAX_ROUNDS)  |
    |--- REFUSE (if rejected) ------->|
```

---

## Quality Scoring

Dataset quality is computed from four metrics, weighted as follows:

| Metric      | Weight | Scoring |
|-------------|--------|---------|
| Freshness   | 40%    | < 3 months = 10, 3-6 = 8, 6-12 = 6, 12-24 = 4, > 24 = 2 |
| Origin      | 25%    | Primary = 10, Aggregated = 6, Derived = 3 |
| Volume      | 20%    | > 1M = 10, 100K-1M = 8, 10K-100K = 6, 1K-10K = 4, < 1K = 2 |
| Granularity | 15%    | Individual = 10, Segment = 6, Aggregate = 3 |

**Quality classes:** High >= 7 / Medium [4, 7) / Low < 4

---

## Technologies

| Technology | Role |
|------------|------|
| [JADE 4.6](https://jade.tilab.com/) | Multi-agent platform — agent lifecycle, DF registry, ACL messaging |
| [rAIson](https://ai-raison.com/) | Argumentation-based reasoning engine (Prolog) for agent decision-making |
| [OkHttp 4.12](https://square.github.io/okhttp/) | HTTP client for rAIson REST API calls |
| [Gson 2.10](https://github.com/google/gson) | JSON serialization/deserialization |
| Java 11 | Core language |
| Maven | Build and dependency management |

---

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- A valid rAIson account with two configured projects (Data Owner and Data Broker)
- `jade.jar` placed in the `lib/` directory (download from [jade.tilab.com](https://jade.tilab.com/download/jade/))

---

## Configuration

**1. Copy the configuration template:**
```bash
cp config.properties.example config.properties
```

**2. Add your rAIson API key to `config.properties`:**
```properties
raison.api.key=YOUR_API_KEY_HERE
```

**3. Set your rAIson project IDs in the agent classes:**
- `DataOwnerAgent.java` — `new RaisonApiClient("PRJ_OWNER_ID")`
- `DataBrokerAgent.java` — `new RaisonApiClient("PRJ_BROKER_ID")`

**4. Adjust negotiation parameters in `MainContainer.java`:**
```java
NegotiationConfig.MAX_ROUNDS                    = 5;      // max negotiation rounds
NegotiationConfig.PRICE_REDUCTION_STEP_PERCENT  = 0.10;   // 10% price reduction per round
NegotiationConfig.DEFAULT_MAX_NEGOTIATION_PRICE = 1500.0; // broker budget ceiling
NegotiationConfig.STARTUP_DELAY_MS              = 10_000; // delay before negotiation starts (ms)
```

---

## Running the Project

```bash
mvn compile exec:java
```

The JADE GUI will open. Use **Tools > Start Sniffer** and sniff both agents to visualize ACL message exchanges before the negotiation starts (a 10-second delay is built in by default).

To force a specific dataset instead of random selection, edit `MainContainer.java`:
```java
// Replace new Object[]{} with new Object[]{INDEX}
new Object[]{0}  // forces dataset at index 0
```

---

## Dataset Catalog

| # | Dataset | Quality | Price | Floor | Duration |
|---|---------|---------|-------|-------|----------|
| 0 | Customer Behavior 2025 | 9.6 | 2000 EUR | 1100 EUR | unlimited |
| 1 | Financial Analytics Premium | 10.0 | 1700 EUR | 800 EUR | 24 months |
| 2 | Healthcare Records Premium | 8.8 | 3500 EUR | 2500 EUR | unlimited |
| 3 | Social Media Intelligence | 8.4 | 1600 EUR | 700 EUR | unlimited |
| 4 | Market Research Q3 2025 | 6.0 | 1700 EUR | 700 EUR | 12 months |
| 5 | E-commerce Product Catalog | 6.8 | 900 EUR | 400 EUR | unlimited |
| 6 | Aggregated Web Analytics | 4.8 | 450 EUR | 200 EUR | 6 months |
| 7 | Historical Census Archive | 2.8 | 350 EUR | 150 EUR | 3 months |

---

## Academic Context

This project was developed as part of the **Intelligent Agents** course (Master IAD, Semester 2). It demonstrates the integration of a standard multi-agent framework (JADE) with an external argumentation-based reasoning engine (rAIson), enabling agents to make explainable, rule-based decisions without hardcoded logic.
