# Kafka-Wrap

> **A transparent Apache Kafka web UI that wraps real CLI scripts and shows every command executed.**

![Java 21](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?logo=springboot&logoColor=white)
![Angular 21](https://img.shields.io/badge/Angular-21-DD0031?logo=angular&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?logo=docker&logoColor=white)
![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-3.9.0-231F20?logo=apachekafka&logoColor=white)

**KafkaWrap** est une interface web locale et conteneurisée pour administrer un cluster **Apache Kafka** sans mémoriser les lignes de commande — tout en apprenant réellement à les maîtriser.

Contrairement aux UI classiques qui fonctionnent comme des boîtes noires, chaque action dans **KafkaWrap** exécute le véritable script CLI `.sh` d'Apache Kafka (`kafka-topics.sh`, `kafka-console-producer.sh`, etc.) et **affiche en direct la commande exacte exécutée ainsi que sa sortie brute** dans une console dédiée.

---

## ✨ Fonctionnalités (MVP)

- **🔐 Authentification intégrée** — Page de login et protection des endpoints `/api/**` via intercepteur HTTP Angular.
- **📋 Topics (CRUD complet)** — Lister, créer, inspecter (`--describe`), modifier le nombre de partitions (`--alter`) et supprimer des topics.
- **📨 Messages (Produce & Consume)** — Envoyer des messages texte/JSON et lire les derniers messages d'un topic (`--from-beginning`, `--max-messages`).
- **👥 Consumer Groups** — Visualiser les groupes actifs, leurs offsets et leur lag.
- **🖥️ Brokers** — Consulter les informations du broker/cluster connecté.
- **🎓 Console Pédagogique** — Encart terminal bleu nuit affichant systématiquement la commande `.sh` exécutée, avec bouton *Copier* et affichage/masquage du `rawOutput`.
- **🌗 Thème Dark (Bleu nuit) / Light** — Interface pensée pour le confort visuel avec persistance dans `localStorage`.

---

## 🛠️ Stack Technique

| Couche | Technologies |
|---|---|
| **Backend** | Java 21, Spring Boot 3.x, Maven, `ProcessBuilder` sécurisé |
| **Frontend** | Angular 21 (Standalone Components, Signals), SCSS, Zod |
| **Kafka CLI** | Scripts natifs `/opt/kafka/bin/*.sh` embarqués dans le conteneur Linux |
| **Infra** | Docker (1 seul `Dockerfile` multi-stage), Docker Compose (KRaft + Volume persistant) |

---

## 🚀 Démarrage rapide (Docker)

### Prérequis
- [Docker](https://www.docker.com/) et Docker Compose installés (Windows, macOS ou Linux).

### Installation & lancement
```bash
git clone [https://github.com/](https://github.com/)<ton-username>/kafkawrap.git
cd kafkawrap
docker compose up --build
```

Une fois les conteneurs démarrés, ouvre ton navigateur sur :
👉 **`http://localhost:8080`**

### Identifiants par défaut
- **Email :** `kafka@admin.team`
- **Mot de passe :** `password`

> **Persistance :** Les topics et messages créés sont sauvegardés dans le volume Docker `kafka_data`. Ils restent disponibles après un `docker compose down` suivi d'un `docker compose up` (évite d'ajouter `-v`).

---

## 🏗️ Architecture du projet

```text
kafkawrap/
├── backend/              # API REST Spring Boot (Java 21) + exécution CLI Kafka
│   └── src/main/java/com/okara/kafkawrap/
│       ├── config/       # Sécurité, CORS, configuration Kafka, gestion d'erreurs
│       ├── shared/       # KafkaCliExecutor (ProcessBuilder), CliResult, ApiResponse
│       ├── auth/         # Login & tokens
│       ├── topic/        # Gestion des topics
│       ├── broker/       # Infos brokers
│       ├── message/      # Produce / Consume
│       └── consumergroup/# Consumer groups & lag
├── frontend/             # SPA Angular 21 (feature-based architecture)
│   └── src/app/
│       ├── core/         # Auth, guard, intercepteur HTTP, thème
│       ├── shared/       # CommandConsoleComponent (encart terminal bleu nuit)
│       └── features/     # auth, topics, brokers, messages, consumer-groups
├── Dockerfile            # Multi-stage : Angular → Spring Boot → JRE 21 + Kafka CLI
└── docker-compose.yml    # Broker Kafka (KRaft) + KafkaWrap
```

### Conventions frontend
Chaque feature (`topics/`, `messages/`, etc.) suit un découpage strict :
- `*.model.ts` — Schémas **Zod** et types TypeScript inférés.
- `*.actions.ts` — Actions métier.
- `*.store.ts` — État réactif avec Angular Signals (`lastCommand`, `lastOutput`).
- `*.service.ts` — Appels HTTP et validation des réponses.
- Composants découpés en 3 fichiers : `.component.ts`, `.component.html`, `.component.scss`.

---

## 🔒 Sécurité
- Exécution des scripts `.sh` via `ProcessBuilder` avec une `List<String>` d'arguments (jamais de concaténation shell `sh -c`) pour prévenir toute injection de commande.
- Timeout configurable (15 s par défaut) avec arrêt forcé du processus en cas de blocage.

---

## 📄 Licence
Distribué sous licence MIT.