<div align="center">

# Data Broker vs Data Owner

![Systeme Multi-Agent](https://img.shields.io/badge/Type-Syst%C3%A8me%20Multi--Agent-blue?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-11-orange?style=for-the-badge&logo=openjdk)
![JADE](https://img.shields.io/badge/JADE-4.6-blue?style=for-the-badge)
![rAIson](https://img.shields.io/badge/Raisonnement-rAIson-purple?style=for-the-badge)
![Maven](https://img.shields.io/badge/Build-Maven-red?style=for-the-badge&logo=apachemaven)
![License](https://img.shields.io/badge/Licence-Academique-lightgrey?style=for-the-badge)

**Un systeme multi-agent pour la negociation automatisee sur un marche de datasets.**

*Deux agents autonomes un Data Owner et un Data Broker negocient la vente d'un dataset via un protocole d'argumentation structure, chacun pilote par un moteur de raisonnement independant.*

[English version](README.md)

</div>

---

## Presentation

Broken-vs-Owner est un **systeme multi-agent** construit sur la plateforme [JADE](https://jade.tilab.com/). Il simule un marche de donnees realiste dans lequel deux agents intelligents negocient de facon autonome le prix, la qualite et la duree d'un contrat d'acces a un dataset.

Aucun agent ne suit de regles de negociation codees en dur. Chacun appelle son propre projet [rAIson](https://ai-raison.com/) (un moteur d'argumentation base sur Prolog) pour raisonner sur la situation courante et decider de la prochaine action. Le systeme est entierement explicable : chaque decision est accompagnee d'une justification produite par le moteur de raisonnement.

| Agent | Objectif |
|-------|----------|
| **Data Owner** | Vendre au prix le plus eleve avec le contrat le plus long possible, sans descendre sous son prix plancher |
| **Data Broker** | Acquerir des donnees de haute qualite au cout le plus bas, dans la limite de son budget maximum |

---

## Architecture

```
Broken-vs-Owner/
├── src/
│   ├── main/java/com/brokenvsowner/
│   │   ├── MainContainer.java           # Lanceur de la plateforme JADE
│   │   ├── config/
│   │   │   └── NegotiationConfig.java   # Parametres de negociation (rounds, palier, budget)
│   │   ├── agents/
│   │   │   ├── DataOwnerAgent.java      # Agent Data Owner
│   │   │   └── DataBrokerAgent.java     # Agent Data Broker
│   │   ├── behaviours/
│   │   │   ├── DataOwnerBehaviour.java  # Machine a etats du Data Owner
│   │   │   └── DataBrokerBehaviour.java # Machine a etats du Data Broker
│   │   ├── model/
│   │   │   ├── Dataset.java             # Definition d'un dataset et calcul du score qualite
│   │   │   └── DataOffer.java           # Offre avec etat mutable pendant la negociation
│   │   ├── database/
│   │   │   └── DatasetDatabase.java     # Catalogue de datasets predefinis
│   │   └── api/
│   │       ├── RaisonApiClient.java     # Client REST pour l'API rAIson
│   │       └── model/                   # Modeles de requetes et reponses API
│   └── test/java/com/brokenvsowner/
│       ├── model/
│       │   ├── DatasetTest.java         # Tests du score de qualite (34 tests)
│       │   └── DataOfferTest.java       # Tests de negociation prix/duree (29 tests)
│       ├── database/
│       │   └── DatasetDatabaseTest.java # Tests du catalogue (10 tests)
│       └── api/model/
│           └── RaisonElementTest.java   # Tests des modeles API (7 tests)
├── lib/
│   └── jade.jar                         # Framework JADE (non commite, voir installation)
├── config.properties                    # Cle API (non commitee, dans .gitignore)
├── config.properties.example            # Modele de configuration
└── pom.xml
```

---

## Protocole de negociation

La negociation se deroule en plusieurs rounds via des messages ACL echanges sur la plateforme JADE.

```
DataOwner                                DataBroker
    |                                        |
    |------ REQUEST (offre initiale) ------->|
    |                                        |-- Raisonnement rAIson (prix, qualite, duree)
    |<------ INFORM (decision) --------------|
    |                                        |
    |-- Raisonnement rAIson (decision broker)|
    |                                        |
    |------ REQUEST (contre-offre) --------->|
    |         ... jusqu'a MAX_ROUNDS ...     |
    |                                        |
    |------ REFUSE (fin sans accord) ------->|
```

**Etape 1 Envoi de l'offre**
Le Data Owner selectionne un dataset du catalogue (aleatoirement ou par index) et envoie une offre initiale au Data Broker : prix, score de qualite et duree.

**Etape 2 Raisonnement du Broker**
Le Data Broker appelle son projet rAIson avec les parametres de l'offre. En fonction des paliers de prix, de la classe de qualite, de la duree et de son budget maximum, rAIson retourne l'une des decisions suivantes :

| Decision | Signification |
|----------|--------------|
| `accept` | L'offre est acceptable. Accord conclu. |
| `reject` | L'offre est inacceptable. Negociation terminee. |
| `negotiate_price` | Le prix est trop eleve. Le Broker demande une reduction. |
| `negotiate_duration` | La duree ne convient pas. Le Broker demande une modification. |

**Etape 3 Raisonnement du Owner**
Lorsque le Broker souhaite negocier, le Data Owner appelle son propre projet rAIson avec ses contraintes (prix plancher, duree minimale). rAIson retourne :

| Decision | Signification |
|----------|--------------|
| `lower_price` | Une reduction de prix est possible. Le Owner envoie une nouvelle offre. |
| `change_duration` | Une reduction de duree est possible. Le Owner envoie une nouvelle offre. |
| `reject_negotiation` | Aucune concession n'est possible. Negociation terminee. |

**Etape 4 Boucle ou fin**
La boucle se repete jusqu'a la conclusion d'un accord, un refus des deux cotes, ou l'atteinte de la limite de rounds.

---

## Calcul du score de qualite

Le score de qualite de chaque dataset est calcule a partir de quatre metriques ponderees :

| Metrique | Poids | Echelle |
|----------|-------|---------|
| Fraicheur | 40% | < 3 mois = 10 / 3-6 = 8 / 6-12 = 6 / 12-24 = 4 / > 24 = 2 |
| Origine | 25% | Primaire = 10 / Agregee = 6 / Derivee = 3 |
| Volume | 20% | > 1M = 10 / 100K-1M = 8 / 10K-100K = 6 / 1K-10K = 4 / < 1K = 2 |
| Granularite | 15% | Individuel = 10 / Segment = 6 / Agregat = 3 |

**score = (fraicheur x 0,40) + (origine x 0,25) + (volume x 0,20) + (granularite x 0,15)**

Classes de qualite : **Haute** >= 7 / **Moyenne** [4, 7) / **Basse** < 4

---

## Catalogue de datasets

| # | Nom | Qualite | Prix initial | Prix plancher | Duree | Resultat attendu |
|---|-----|---------|-------------|---------------|-------|-----------------|
| 0 | Web Analytics Aggregated | 6,4 | 700 EUR | 300 EUR | 6 mois | Accepte directement |
| 1 | Financial Analytics Premium | 10,0 | 1 750 EUR | 800 EUR | 9 mois | Accord au round 3 |
| 2 | Customer Behavior 2025 | 9,6 | 1 800 EUR | 900 EUR | 6 mois | Accord au round 3 |
| 3 | Market Research Q3 2025 | 6,0 | 1 700 EUR | 700 EUR | 6 mois | Accord au round 3 |
| 4 | Healthcare Synthetic Records | 8,8 | 2 000 EUR | 1 000 EUR | 9 mois | Accord au round 4 |
| 5 | Social Media Intelligence | 8,4 | 1 950 EUR | 900 EUR | 12 mois | Accord au round 4 |
| 6 | E-commerce Product Catalog | 6,8 | 1 900 EUR | 800 EUR | 6 mois | Accord au round 4 |
| 7 | Healthcare Records Premium | 8,8 | 3 500 EUR | 2 500 EUR | illimitee | Pas d'accord (plancher > MaxNeg) |

---

## Technologies

| Technologie | Version | Role |
|-------------|---------|------|
| [JADE](https://jade.tilab.com/) | 4.6 | Plateforme multi-agent cycle de vie des agents, annuaire DF, messagerie ACL |
| [rAIson](https://ai-raison.com/) | latest | Moteur d'argumentation base sur Prolog pour le raisonnement explicable |
| [OkHttp](https://square.github.io/okhttp/) | 4.12 | Client HTTP pour les appels a l'API REST rAIson |
| [Gson](https://github.com/google/gson) | 2.10 | Serialisation et deserialisation JSON |
| [JUnit Jupiter](https://junit.org/junit5/) | 5.10 | Framework de tests unitaires |
| Java | 11 | Langage principal |
| Maven | 3.6+ | Gestion du build et des dependances |

---

## Prerequis

- Java 11 ou superieur
- Maven 3.6+
- Un compte rAIson avec deux projets de raisonnement configures (un par agent)
- `jade.jar` place manuellement dans `lib/` telecharger **jadeBin** depuis [jade.tilab.com](https://jade.tilab.com/download/jade/) et extraire `jade.jar` dans le dossier `lib/`

---

## Installation

**1. Cloner le depot**
```bash
git clone https://github.com/thmsgo18/Data-Broker-vs-Data-Owner.git
cd Data-Broker-vs-Data-Owner
```

**2. Placer jade.jar dans lib/**
Telecharger jadeBin depuis [jade.tilab.com](https://jade.tilab.com/download/jade/), l'extraire et copier `jade.jar` dans le dossier `lib/`.

**3. Configurer la cle API**
```bash
cp config.properties.example config.properties
```
Puis modifier `config.properties` :
```properties
raison.api.key=VOTRE_CLE_API
```

**4. Renseigner les identifiants de projets rAIson**

Dans `DataOwnerAgent.java` :
```java
raisonClient = new RaisonApiClient("PRJ_ID_OWNER");
```
Dans `DataBrokerAgent.java` :
```java
raisonClient = new RaisonApiClient("PRJ_ID_BROKER");
```

**5. Ajuster les parametres de negociation** dans `MainContainer.java` :
```java
NegotiationConfig.MAX_ROUNDS                    = 5;      // nombre maximum de rounds
NegotiationConfig.PRICE_REDUCTION_STEP_PERCENT  = 0.10;   // reduction de prix par round (10%)
NegotiationConfig.DEFAULT_MAX_NEGOTIATION_PRICE = 1500.0; // budget maximum du Broker (EUR)
NegotiationConfig.STARTUP_DELAY_MS              = 10_000; // delai avant le debut (ms)
```

---

## Tests

Le projet inclut une suite de tests JUnit 5 couvrant la logique metier principale (80 tests, 0 echec). Les behaviours JADE et le client HTTP rAIson ne sont pas testes en unitaire car ils necessitent un runtime JADE actif et une connexion reseau.

| Classe de test | Tests | Ce qui est couvert |
|----------------|-------|-------------------|
| `DatasetTest` | 34 | Toutes les valeurs limites de `calculateQualityScore()` pour chaque metrique (fraicheur, origine, volume, granularite), et chaque dataset du catalogue |
| `DataOfferTest` | 29 | `lowerPrice()` (pas, clamping au plancher), `reduceDuration()` (sequence complete des tiers, contrainte de duree minimale), mappings Raison, libelles |
| `DatasetDatabaseTest` | 10 | Acces par index valide et invalide, noms/prix attendus, `getRandomOffer()` |
| `RaisonElementTest` | 7 | Construction, `addParameter()` (creation de liste, ajouts multiples, valeur string) |

```bash
mvn test
```

---

## Lancement

```bash
mvn compile exec:java
```

La GUI JADE s'ouvre automatiquement. Pour visualiser les echanges de messages entre agents, aller dans **Tools > Start Sniffer**, puis faire un clic droit sur chaque agent et selectionner **Sniff this agent**. Un delai de 10 secondes au demarrage laisse le temps de configurer le Sniffer avant le debut de la negociation.

Pour forcer un dataset specifique plutot qu'une selection aleatoire, passer son index en argument dans `MainContainer.java` :
```java
new Object[]{0}  // dataset index 0 Customer Behavior 2025
```

---

## Contexte academique

Ce projet a ete realise dans le cadre du cours **Agents Intelligents**, Master IAD, Semestre 2. Il illustre la conception d'un systeme multi-agent integrant JADE avec un moteur de raisonnement par argumentation externe (rAIson), permettant a des agents de prendre des decisions entierement autonomes et explicables sans aucune logique de negociation codee en dur.

---

## Rapport

Pour plus d'informations, le rapport complet du projet est disponible dans ce depot : [Project_Report_Broker_vs_Owner_Agents_Intelligents.pdf](Project_Report_Broker_vs_Owner_Agents_Intelligents.pdf)

---

## Auteur

[Thomas Gourmelen](https://github.com/thmsgo18)
