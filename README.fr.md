<div align="center">

# Data Broker vs Data Owner

![Système Multi-Agent](https://img.shields.io/badge/Type-Syst%C3%A8me%20Multi--Agent-blue?style=for-the-badge)
![Java](https://img.shields.io/badge/Java-11-orange?style=for-the-badge&logo=openjdk)
![JADE](https://img.shields.io/badge/JADE-4.6-blue?style=for-the-badge)
![rAIson](https://img.shields.io/badge/Raisonnement-rAIson-purple?style=for-the-badge)
![Maven](https://img.shields.io/badge/Build-Maven-red?style=for-the-badge&logo=apachemaven)
![Licence](https://img.shields.io/badge/Licence-Académique-lightgrey?style=for-the-badge)

**Un système multi-agent pour la négociation automatisée sur un marché de datasets.**

*Deux agents autonomes — un Data Owner et un Data Broker — négocient la vente d'un dataset via un protocole d'argumentation structuré, chacun piloté par un moteur de raisonnement indépendant.*

[English version](README.md)

</div>

---

## Présentation

Broker-vs-Owner est un **système multi-agent** construit sur la plateforme [JADE](https://jade.tilab.com/). Il simule un marché de données réaliste dans lequel deux agents intelligents négocient de façon autonome le prix, la qualité et la durée d'un contrat d'accès à un dataset.

Aucun agent ne suit de règles de négociation codées en dur. Chacun appelle son propre projet [rAIson](https://ai-raison.com/) (un moteur d'argumentation basé sur Prolog) pour raisonner sur la situation courante et décider de la prochaine action. Le système est entièrement explicable : chaque décision est accompagnée d'une justification produite par le moteur de raisonnement.

| Agent | Objectif |
|-------|----------|
| **Data Owner** | Vendre au prix le plus élevé avec la durée de contrat la plus longue possible |
| **Data Broker** | Acquérir des données de haute qualité au coût le plus bas, dans la limite de son budget maximum |

---

## Architecture

```
Broker-vs-Owner/
├── src/
│   ├── main/java/com/brokervsowner/
│   │   ├── MainContainer.java           # Lanceur de la plateforme JADE
│   │   ├── config/
│   │   │   └── NegotiationConfig.java   # Paramètres de négociation (rounds, palier, délai)
│   │   ├── agents/
│   │   │   ├── DataOwnerAgent.java      # Agent Data Owner
│   │   │   └── DataBrokerAgent.java     # Agent Data Broker
│   │   ├── behaviours/
│   │   │   ├── DataOwnerBehaviour.java  # Machine à états du Data Owner
│   │   │   └── DataBrokerBehaviour.java # Machine à états du Data Broker
│   │   ├── model/
│   │   │   ├── Dataset.java             # Définition d'un dataset et calcul du score qualité
│   │   │   └── DataOffer.java           # Offre avec état mutable pendant la négociation
│   │   ├── database/
│   │   │   └── DatasetDatabase.java     # Catalogue de datasets prédéfinis
│   │   └── api/
│   │       ├── RaisonApiClient.java     # Client REST pour l'API rAIson
│   │       └── model/                   # Modèles de requêtes et réponses API
│   └── test/java/com/brokervsowner/
│       ├── model/
│       │   ├── DatasetTest.java         # Tests du score de qualité (34 tests)
│       │   └── DataOfferTest.java       # Tests de négociation prix/durée (20 tests)
│       ├── database/
│       │   └── DatasetDatabaseTest.java # Tests du catalogue (10 tests)
│       └── api/model/
│           └── RaisonElementTest.java   # Tests des modèles API (7 tests)
├── lib/
│   └── jade.jar                         # Framework JADE (non commité, voir installation)
├── config.properties                    # Clé API et IDs projets (non commitée, dans .gitignore)
├── config.properties.example            # Modèle de configuration
└── pom.xml
```

---

## Protocole de négociation

La négociation se déroule en plusieurs rounds via des messages ACL échangés sur la plateforme JADE.

```
DataOwner                                DataBroker
    |                                        |
    |------ REQUEST (offre initiale) ------->|
    |                                        |-- Raisonnement rAIson (prix, qualité, durée)
    |<------ INFORM (décision) --------------|
    |                                        |
    |-- Raisonnement rAIson (décision broker)|
    |                                        |
    |------ REQUEST (contre-offre) --------->|
    |         ... jusqu'à MAX_ROUNDS ...     |
    |                                        |
    |------ REFUSE (fin sans accord) ------->|
```

**Étape 1 — Envoi de l'offre**
Le Data Owner sélectionne un dataset du catalogue (aléatoirement ou par index) et envoie une offre initiale au Data Broker : prix, score de qualité et durée.

**Étape 2 — Raisonnement du Broker**
Le Data Broker appelle son projet rAIson avec les paramètres de l'offre. En fonction des paliers de prix, de la classe de qualité, de la durée et de son budget maximum, rAIson retourne l'une des décisions suivantes :

| Décision | Signification |
|----------|--------------|
| `accept` | L'offre est acceptable. Accord conclu. |
| `reject` | L'offre est inacceptable. Négociation terminée. |
| `negotiate_price` | Le prix est trop élevé. Le Broker demande une réduction. |
| `negotiate_duration` | La durée ne convient pas. Le Broker demande une modification. |

**Étape 3 — Raisonnement du Owner**
Lorsque le Broker souhaite négocier, le Data Owner appelle son propre projet rAIson avec les paramètres de l'offre courante. rAIson retourne :

| Décision | Signification |
|----------|--------------|
| `lower_price` | Une réduction de prix est possible. Le Owner envoie une nouvelle offre. |
| `change_duration` | Une réduction de durée est possible. Le Owner envoie une nouvelle offre. |
| `reject_negotiation` | Aucune concession n'est possible. Négociation terminée. |

**Étape 4 — Boucle ou fin**
La boucle se répète jusqu'à la conclusion d'un accord, un refus des deux côtés, ou l'atteinte de la limite de rounds.

---

## Calcul du score de qualité

Le score de qualité de chaque dataset est calculé à partir de quatre métriques pondérées :

| Métrique | Poids | Échelle |
|----------|-------|---------|
| Fraîcheur | 40% | < 3 mois = 10 / 3-6 = 8 / 6-12 = 6 / 12-24 = 4 / > 24 = 2 |
| Origine | 25% | Primaire = 10 / Agrégée = 6 / Dérivée = 3 |
| Volume | 20% | > 1M = 10 / 100K-1M = 8 / 10K-100K = 6 / 1K-10K = 4 / < 1K = 2 |
| Granularité | 15% | Individuel = 10 / Segment = 6 / Agrégat = 3 |

**score = (fraîcheur × 0,40) + (origine × 0,25) + (volume × 0,20) + (granularité × 0,15)**

Classes de qualité : **Haute** >= 7 / **Moyenne** [4, 7) / **Basse** < 4

---

## Catalogue de datasets

| # | Nom | Qualité | Prix initial | Durée | Résultat attendu |
|---|-----|---------|-------------|-------|-----------------|
| 0 | Web Analytics Aggregated | 6,4 | 1 200 EUR | 6 mois | Accepté directement |
| 1 | Customer Behavior 2025 | 9,6 | 2 300 EUR | 9 mois | Accord au round 3 |
| 2 | Financial Analytics Premium | 10,0 | 2 400 EUR | 6 mois | Accord au round 3 |
| 3 | Market Research Q3 2025 | 6,0 | 2 500 EUR | 6 mois | Accord au round 3 |
| 4 | Healthcare Synthetic Records | 8,8 | 2 600 EUR | 9 mois | Accord au round 4 |
| 5 | Social Media Intelligence | 8,4 | 2 700 EUR | 12 mois | Accord au round 4 |
| 6 | E-commerce Product Catalog | 6,8 | 2 800 EUR | 6 mois | Accord au round 4 |
| 7 | Healthcare Records Premium | 8,8 | 4 000 EUR | illimitée | Prix initial élevé |

---

## Technologies

| Technologie | Version | Rôle |
|-------------|---------|------|
| [JADE](https://jade.tilab.com/) | 4.6 | Plateforme multi-agent — cycle de vie des agents, annuaire DF, messagerie ACL |
| [rAIson](https://ai-raison.com/) | latest | Moteur d'argumentation basé sur Prolog pour le raisonnement explicable |
| [OkHttp](https://square.github.io/okhttp/) | 4.12 | Client HTTP pour les appels à l'API REST rAIson |
| [Gson](https://github.com/google/gson) | 2.10 | Sérialisation et désérialisation JSON |
| [JUnit Jupiter](https://junit.org/junit5/) | 5.10 | Framework de tests unitaires |
| Java | 11 | Langage principal |
| Maven | 3.6+ | Gestion du build et des dépendances |

---

## Prérequis

- Java 11 ou supérieur
- Maven 3.6+
- Un compte rAIson avec deux projets de raisonnement configurés (un par agent)
- `jade.jar` placé manuellement dans `lib/` — télécharger **jadeBin** depuis [jade.tilab.com](https://jade.tilab.com/download/jade/) et extraire `jade.jar` dans le dossier `lib/`

---

## Installation

**1. Cloner le dépôt**
```bash
git clone https://github.com/thmsgo18/Data-Broker-vs-Data-Owner.git
cd Data-Broker-vs-Data-Owner
```

**2. Placer jade.jar dans lib/**
Télécharger jadeBin depuis [jade.tilab.com](https://jade.tilab.com/download/jade/), l'extraire et copier `jade.jar` dans le dossier `lib/`.

**3. Configurer la clé API**
```bash
cp config.properties.example config.properties
```
Puis modifier `config.properties` :
```properties
raison.api.key=VOTRE_CLÉ_API
```

**4. Renseigner les identifiants de projets rAIson**

Dans `config.properties` :
```properties
raison.owner.project.id=VOTRE_ID_PROJET_OWNER
raison.broker.project.id=VOTRE_ID_PROJET_BROKER
```

**5. Ajuster les paramètres de négociation** dans `MainContainer.java` :
```java
NegotiationConfig.MAX_ROUNDS                   = 5;    // nombre maximum de rounds
NegotiationConfig.PRICE_REDUCTION_STEP_PERCENT = 0.10; // réduction de prix par round (10%)
```

---

## Tests

Le projet inclut une suite de tests JUnit 5 couvrant la logique métier principale (71 tests, 0 échec). Les behaviours JADE et le client HTTP rAIson ne sont pas testés en unitaire car ils nécessitent un runtime JADE actif et une connexion réseau.

| Classe de test | Tests | Ce qui est couvert |
|----------------|-------|-------------------|
| `DatasetTest` | 34 | Toutes les valeurs limites de `calculateQualityScore()` pour chaque métrique (fraîcheur, origine, volume, granularité), et chaque dataset du catalogue |
| `DataOfferTest` | 20 | `lowerPrice()` (pas, réductions successives), `reduceDuration()` (séquence complète des tiers), mappings Raison, libellés |
| `DatasetDatabaseTest` | 10 | Accès par index valide et invalide, noms/prix attendus, `getRandomOffer()` |
| `RaisonElementTest` | 7 | Construction, `addParameter()` (création de liste, ajouts multiples, valeur string) |

```bash
mvn test
```

---

## Lancement

```bash
mvn compile exec:java
```

**Étape 1 — JADE démarre, la négociation est en pause**

La GUI JADE s'ouvre et le catalogue de datasets s'affiche dans le terminal. Le programme affiche ensuite :

```
JADE started. Go to Tools > Start Sniffer, then sniff both agents.
Press Enter when ready to start the negotiation...
```

La négociation n'a pas encore démarré. Prends le temps de configurer le Sniffer :
1. Dans la GUI JADE, aller dans **Tools > Start Sniffer**
2. Clic droit sur **DataOwner** → *Sniff this agent*
3. Clic droit sur **DataBroker** → *Sniff this agent*

**Étape 2 — Lancer la négociation**

Appuie sur **Entrée** dans le terminal. La négociation démarre immédiatement et les échanges de messages ACL apparaissent dans le Sniffer.

**Étape 3 — Lire les résultats, puis quitter**

Quand la négociation se termine (accord ou échec), le terminal affiche le résultat final et attend :

```
Press Enter to quit.
```

La GUI JADE et le Sniffer restent ouverts. Prends le temps d'inspecter les messages. Appuie sur **Entrée** pour tout fermer.

---

**Pour forcer un dataset spécifique** plutôt qu'une sélection aléatoire, passer son index en argument dans `MainContainer.java` :
```java
new Object[]{0}  // dataset index 0 Web Analytics Aggregated
```

---

## Contexte académique

Ce projet a été réalisé dans le cadre du cours **Agents Intelligents**, Master IAD, Semestre 2. Il illustre la conception d'un système multi-agent intégrant JADE avec un moteur de raisonnement par argumentation externe (rAIson), permettant à des agents de prendre des décisions entièrement autonomes et explicables sans aucune logique de négociation codée en dur.

---

## Rapport

Pour plus d'informations, le rapport complet du projet est disponible dans ce dépôt : [Project_Report_Broker_vs_Owner_Agents_Intelligents.pdf](Project_Report_Broker_vs_Owner_Agents_Intelligents.pdf)

---

## Auteur

[Thomas Gourmelen](https://github.com/thmsgo18)
