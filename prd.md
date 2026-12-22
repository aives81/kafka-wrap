# PRD — `kafka-wrap` (Interface Pédagogique & Pratique Apache Kafka)

## 1. Vision & Objectif du produit
Développer **`kafka-wrap`**, une interface web locale et conteneurisée (Docker) permettant de gérer un cluster Apache Kafka (topics, partitions, brokers, consumer groups, messages) sans maîtriser les lignes de commande.

**Dimension pédagogique clé :** Chaque action effectuée depuis l'interface graphique exécute en arrière-plan le véritable script CLI `.sh` d'Apache Kafka (embarqué dans le conteneur Docker Linux) et **affiche la commande exacte exécutée ainsi que sa sortie brute** dans un encart dédié de style terminal (fond bleu nuit) visible dans la section concernée.

L'application fonctionne de manière identique sur Windows, macOS et Linux grâce à un unique `Dockerfile` multi-stage et un `docker-compose.yml` avec persistance des données Kafka via un volume Docker.

---

## 2. Stack Technique & Contraintes

| Couche | Technologie | Notes |
|---|---|---|
| **Backend** | Java 21 / Spring Boot 3.x (Maven) | Embarque les binaires Kafka (`/opt/kafka/bin/*.sh`) dans l'image finale. Exécution via `ProcessBuilder`. |
| **Frontend** | Angular 21 (standalone components, signals) | SCSS, validation de modèles avec **Zod**. |
| **Authentification** | Formulaire de login + Intercepteur HTTP Angular | Identifiants par défaut : `kafka@admin.team` / `password` (configurable via variables d'env). |
| **Conteneurisation** | 1 `Dockerfile` multi-stage + 1 `docker-compose.yml` | Service `kafka` (mode KRaft) avec volume persistant + service `kafka-wrap` (port 8080). |

---

## 3. Architecture Frontend (Angular 21)

### 3.1 Architecture Feature-Based
Chaque concept Kafka correspond à un dossier métier isolé sous `frontend/src/app/features/` :

```text
frontend/src/app/
├── core/
│   ├── auth/                  # Service d'auth, guard de route, intercepteur HTTP
│   ├── theme/                 # Service de gestion du thème (dark bleu nuit / light)
│   └── config/                # Configuration globale (API URL, constantes)
├── shared/
│   └── components/
│       └── command-console/   # Composant réutilisable : encart bleu nuit affichant la commande .sh exécutée & sa sortie
├── features/
│   ├── auth/                  # Page de login
│   ├── topics/                # Gestion des topics (list, create, read/describe, update, delete)
│   ├── brokers/               # Visualisation des brokers et de leur configuration
│   ├── messages/              # Produce (envoi) et Consume (lecture) de messages
│   └── consumer-groups/       # Liste, détails et lag des consumer groups
├── app.routes.ts
└── app.config.ts
```

### 3.2 Conventions strictes par Feature
À l'intérieur de chaque feature (exemple pour `topics/`) :
* `topics.model.ts` — Schémas **Zod** pour valider les entrées/sorties API et types TypeScript inférés (`z.infer<typeof ...>`).
* `topics.actions.ts` — Définition des actions/intentions métier (load, create, update, delete, describe).
* `topics.store.ts` — Gestion d'état réactive (Angular Signals), appels vers le service et stockage de la **dernière commande exécutée** (`lastCommand`, `lastOutput`).
* `topics.service.ts` — Appels HTTP vers l'API Spring Boot, parsing/validation des réponses avec Zod.
* **Composants** — Aucun HTML ni CSS inline. Chaque composant possède obligatoirement 3 fichiers séparés :
  * `*.component.ts` (logique uniquement, utilisant `templateUrl` et `styleUrl`)
  * `*.component.html`
  * `*.component.scss`

### 3.3 Intercepteur HTTP
* Un intercepteur fonctionnel (`authInterceptor`) dans `core/auth/` vérifie la présence du token/session sur chaque requête sortante vers `/api/**`.
* Il attache l'en-tête d'authentification (`Authorization: Bearer <token>`) et redirige automatiquement vers `/login` en cas de réponse `401 Unauthorized` ou `403 Forbidden`.

---

## 4. Architecture Backend (Java 21 / Spring Boot)

Architecture en couches simple et lisible, sans sur-ingénierie. Chaque concept métier est encapsulé dans ses propres classes (Controller, Service, Modèle/DTO).

```text
backend/src/main/java/com/okara/kafkaui/
├── config/
│   ├── SecurityConfig.java        # Auth simple, CORS, gestion du login/token
│   ├── KafkaConfig.java           # Lecture de KAFKA_BOOTSTRAP_SERVERS
│   └── GlobalExceptionHandler.java # Gestion centralisée des erreurs API
├── shared/
│   ├── cli/
│   │   ├── KafkaCliExecutor.java  # Classe réutilisable encapsulant ProcessBuilder (timeout, tableau d'arguments sécurisé, fusion stdout/stderr)
│   │   └── CliResult.java         # Record Java : (String command, String output, int exitCode)
│   └── dto/
│       └── ApiResponse.java       # Réponse standardisée incluant data + executedCommand + rawOutput
├── auth/
│   └── AuthController.java        # POST /api/auth/login (vérifie kkafka@admin.team / password)
├── topic/
│   ├── Topic.java                 # Modèle + logique métier/validation du concept Topic
│   ├── TopicService.java          # Opérations CRUD via KafkaCliExecutor (kafka-topics.sh)
│   └── TopicController.java       # REST API /api/topics
├── broker/
│   ├── Broker.java
│   ├── BrokerService.java
│   └── BrokerController.java
├── message/
│   ├── KafkaMessage.java
│   ├── MessageService.java        # Produce & Consume via kafka-console-producer.sh / consumer.sh
│   └── MessageController.java
└── consumergroup/
    ├── ConsumerGroup.java
    ├── ConsumerGroupService.java  # Via kafka-consumer-groups.sh
    └── ConsumerGroupController.java
```

### 4.1 Règles de sécurité & réutilisabilité Backend
1. **Zéro injection de commande** : `KafkaCliExecutor` doit toujours passer les arguments à `ProcessBuilder` sous forme de `List<String>`, jamais par concaténation de chaîne envoyée à un shell (`sh -c`).
2. **Externalisation** : Tout code réutilisable (exécution CLI, parsing de sortie texte, formatage de la commande affichée à l'utilisateur, validation de noms de topics) doit vivre dans `shared/`.
3. **Traçabilité pédagogique** : Chaque endpoint API renvoie systématiquement un objet `ApiResponse<T>` contenant :
   * `data` : les données structurées pour l'interface.
   * `executedCommand` : la commande `.sh` exacte exécutée (ex: `kafka-topics.sh --bootstrap-server kafka:9092 --create --topic orders --partitions 3 --replication-factor 1`).
   * `rawOutput` : la sortie brute du terminal.
4. **Timeout** : Toute commande CLI doit avoir un timeout configurable (15 secondes par défaut) avec `process.destroyForcibly()` en cas de dépassement.

---

## 5. Design System & UX

### 5.1 Thème Dark (Bleu Nuit) & Light
Un bouton de bascule (toggle) dans le header permet de passer instantanément du mode **Dark** (par défaut) au mode **Light**. Le choix est persisté dans `localStorage`.

* **Mode Dark (Bleu nuit — PAS de noir pur `#000000`)** :
  * Fond principal : `#0B132B`
  * Fond des cartes / sidebar / encarts : `#1C2541`
  * Bordures & séparateurs : `#2D3B5E`
  * Texte principal : `#E8EDF5`
  * Texte secondaire : `#9AA8C7`
  * Accent principal : `#3A86FF`
* **Mode Light** :
  * Fond principal : `#F4F7FB`
  * Fond des cartes / sidebar : `#FFFFFF`
  * Bordures : `#D9E2EC`
  * Texte principal : `#0B132B`
* **Encart Pédagogique de Commande (`CommandConsoleComponent`)** :
  * **Toujours en fond bleu nuit profond (`#080E20`)**, même en mode Light, avec une police monospace, un bouton **"Copier la commande"** et un toggle pour afficher/masquer la sortie brute (`rawOutput`).

---

## 6. Périmètre Fonctionnel (MVP)

1. **Authentification**
   * Écran de login demandant email et mot de passe (`kkafka@admin.team` / `password`).
   * Stockage du token côté client, protection des routes via Guard, ajout automatique via Intercepteur.
2. **Topics (`features/topics/`)**
   * **List** : Tableau des topics (`kafka-topics.sh --list` + `--describe`).
   * **Create** : Formulaire avec nom, nombre de partitions, facteur de réplication (`kafka-topics.sh --create`).
   * **Read** : Détails des partitions, leader, réplicas, ISR (`kafka-topics.sh --describe --topic <name>`).
   * **Update** : Modification du nombre de partitions (`kafka-topics.sh --alter --topic <name> --partitions <n>`).
   * **Delete** : Suppression avec modale de confirmation (`kafka-topics.sh --delete --topic <name>`).
3. **Messages (`features/messages/`)**
   * **Produce** : Envoyer un message texte/JSON dans un topic choisi.
   * **Consume** : Lire les derniers messages d'un topic (avec choix `--from-beginning` et limite de messages `--max-messages`).
4. **Consumer Groups (`features/consumer-groups/`)**
   * Lister les consumer groups et inspecter les offsets / lag.
5. **Brokers (`features/brokers/`)**
   * Afficher les informations du broker/cluster connecté (`kafka-broker-api-versions.sh` / `kafka-metadata-quorum.sh`).

---

## 7. Spécifications Docker

* **1 seul `Dockerfile` multi-stage** à la racine du projet :
  1. Stage `frontend-build` (`node:22-alpine`) : `npm ci` + `npm run build`.
  2. Stage `backend-build` (`maven:3.9-eclipse-temurin-21`) : copie du build Angular dans `src/main/resources/static/` + `mvn clean package -DskipTests`.
  3. Stage final (`eclipse-temurin:21-jre-jammy`) : téléchargement et extraction d'Apache Kafka dans `/opt/kafka`, ajout de `/opt/kafka/bin` au `PATH`, copie du `.jar`.
* **1 fichier `docker-compose.yml`** à la racine :
  * Service `kafka` (`apache/kafka:3.9.0`, mode KRaft) avec un volume nommé `kafka_data:/var/lib/kafka/data` pour conserver les topics et messages après arrêt/redémarrage.
  * Service `kafka-wrap` (build `.`), port `8080:8080`, variable `KAFKA_BOOTSTRAP_SERVERS=kafka:9092`.

---

## 8. Critères d'acceptation
- [ ] `docker compose up --build` démarre Kafka et `kafka-wrap` sans erreur sur port `8080`.
- [ ] Les données (topics créés, messages envoyés) persistent après `docker compose down` puis `docker compose up`.
- [ ] Le login fonctionne avec `kkafka@admin.team` / `password` et bloque les appels `/api/**` sans session valide.
- [ ] Chaque feature frontend respecte strictement le découpage `.model.ts` (Zod), `.actions.ts`, `.store.ts`, `.service.ts` et 3 fichiers séparés par composant (`.ts`, `.html`, `.scss`).
- [ ] Le mode dark (bleu nuit `#0B132B`) et le mode light fonctionnent avec persistance.
- [ ] Chaque action réussie ou échouée affiche la commande `.sh` exacte exécutée dans l'encart terminal bleu nuit.