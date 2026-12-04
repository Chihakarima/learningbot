# LearningBot – Assistant IA pour une plateforme de formation

LearningBot est un **agent IA conversationnel** branché sur une API de gestion de formations.
On lui parle en français (« Quels cours parlent de Docker ? », « Inscris Alice au cours Spring Boot »)
et il **agit réellement sur la base de données** grâce au *tool calling* : le LLM choisit
lui-même les outils Java à appeler, avec les bons paramètres.

Les mêmes outils sont aussi exposés via un **serveur MCP** (Model Context Protocol), utilisable
depuis n'importe quel client MCP (Claude Desktop, MCP Inspector…).

<!-- Ajoutez ici une capture ou un GIF de démo : ![Démo](docs/demo.gif) -->

## Fonctionnalités

- **Agent IA avec outils** : 13 outils métier (lister, rechercher, créer des cours, catégories,
  utilisateurs, inscrire un apprenant, mettre à jour sa progression…). Aucun outil de suppression
  n'est exposé à l'IA, volontairement.
- **Mémoire de conversation** : l'agent se souvient des 20 derniers messages de chaque conversation
  (« inscris-la au deuxième cours » fonctionne).
- **Réponses en streaming** : le texte s'affiche au fur et à mesure de sa génération.
- **Serveur MCP** (transport SSE) exposant les outils à des clients externes.
- **API REST CRUD** documentée (Swagger), avec validation des entrées et erreurs au format
  RFC 7807 (`ProblemDetail`) : 400, 404, 409.
- **Règles métier** : pas de double inscription, email unique, catégorie non supprimable si elle
  contient des cours, suppression en cascade des inscriptions.
- **Interface Angular 21** : composants standalone, signaux, rendu Markdown des réponses, SSR.

## Architecture

```mermaid
flowchart LR
    U[Utilisateur] --> F["Angular 21<br/>interface de chat"]
    F -- "POST /api/chat/stream" --> C[ChatController]
    C --> A["LearningAgent<br/>Spring AI ChatClient"]
    A <--> M[("Mémoire de<br/>conversation")]
    A <--> L["LLM GPT-OSS 120B<br/>API Groq"]
    A -- "tool calling" --> T["LearningTools<br/>13 outils"]
    X["Client MCP<br/>Claude Desktop, Inspector"] -- "SSE /sse" --> T
    R["API REST CRUD"] --> S[Services métier]
    T --> S
    S --> DB[(MySQL)]
```

Les outils de l'agent passent par la **même couche service** que l'API REST : validation et règles
métier sont donc identiques, quel que soit le point d'entrée.

```
APICHATBOT/src/main/java/serviceformations/apichatbot
├── ai/            AiConfig (ChatClient, mémoire, MCP), LearningAgent, LearningTools
├── config/        CORS
├── controller/    API REST + chat
├── dto/           Requêtes / réponses (records Java) avec Bean Validation
├── entities/      Entités JPA
├── exception/     Exceptions métier + gestionnaire global (ProblemDetail)
├── repository/    Spring Data JPA (EntityGraph contre le problème N+1)
└── services/      Logique métier transactionnelle
frontend/          Application Angular 21
```

## Stack technique

| Couche | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 3.5, Spring Data JPA / Hibernate, Bean Validation, Lombok |
| IA | Spring AI 1.0 (ChatClient, tool calling, chat memory, MCP server), LLM open-weight GPT-OSS 120B via Groq (configurable) |
| Base de données | MySQL 8 (H2 en mémoire pour les tests) |
| Frontend | Angular 21 (standalone, signaux, SSR), SCSS, marked, Bootstrap Icons |
| Tests | JUnit 5, Mockito, MockMvc, AssertJ, Vitest |
| Outils | Maven, npm, Docker Compose, GitHub Actions, Swagger / OpenAPI |

## Démarrage rapide

### Prérequis

- Java 21
- Node.js 20.19+ ou 22.12+
- MySQL 8 (ou Docker)
- Une clé API Groq gratuite : <https://console.groq.com/keys>

### 1. Base de données

Si MySQL n'est pas installé, lancez-le avec Docker :

```bash
docker compose up -d
```

### 2. Variables d'environnement

La clé API n'est **jamais** écrite dans le code. Définissez-la dans votre terminal :

```powershell
# PowerShell
$env:GROQ_API_KEY = "votre_cle_groq"
```

```bash
# bash
export GROQ_API_KEY="votre_cle_groq"
```

| Variable | Rôle | Valeur par défaut |
|---|---|---|
| `GROQ_API_KEY` | Clé de l'API Groq | **obligatoire** |
| `DB_URL` | URL JDBC MySQL | `jdbc:mysql://localhost:3306/apichatbot?createDatabaseIfNotExist=true` |
| `DB_USERNAME` / `DB_PASSWORD` | Identifiants MySQL | `root` / `root` (développement local uniquement) |
| `LLM_MODEL` | Modèle Groq utilisé ([liste](https://console.groq.com/docs/models)) | `openai/gpt-oss-120b` |
| `CORS_ALLOWED_ORIGINS` | Origines autorisées | `http://localhost:4200` |

> **Sous Windows**, une fois `GROQ_API_KEY` définie, double-cliquez sur `demarrer.bat` : il ouvre le backend
> et le frontend dans deux fenêtres, puis le navigateur. Sinon, suivez les étapes 3 et 4.

### 3. Backend (port 8080)

```bash
cd APICHATBOT
./mvnw spring-boot:run        # Windows : .\mvnw.cmd spring-boot:run
```

- Swagger UI : <http://localhost:8080/swagger-ui.html>
- Serveur MCP (SSE) : <http://localhost:8080/sse>

### 4. Frontend (port 4200)

```bash
cd frontend
npm install
npm start
```

Ouvrez <http://localhost:4200>.

## Exemples de questions

- « Quels cours sont disponibles ? »
- « Crée une catégorie DevOps, puis un cours *Docker pour débutants* dedans. »
- « Crée l'utilisatrice Alice Martin, alice@example.com, et inscris-la au cours Docker. »
- « Où en est Alice dans ses cours ? » puis « Passe sa progression à 60 %. »

## API REST

| Méthode | URL | Description |
|---|---|---|
| `POST` | `/api/chat` | Message à l'agent, réponse complète (`{ message, conversationId }`) |
| `POST` | `/api/chat/stream` | Idem, réponse en streaming texte |
| `GET` | `/api/courses?search=` | Liste ou recherche de cours |
| `GET` `PUT` `DELETE` | `/api/courses/{id}` | Détail, modification, suppression d'un cours |
| `POST` | `/api/courses` | Création d'un cours |
| `GET` `POST` | `/api/categories` | Liste, création de catégories |
| `GET` | `/api/categories/{id}/courses` | Cours d'une catégorie |
| `GET` `POST` | `/api/users?search=` | Liste ou recherche (nom, email), création d'utilisateurs |
| `GET` | `/api/users/{id}/enrollments` | Inscriptions d'un utilisateur |
| `GET` `POST` | `/api/enrollments` | Liste, création d'inscriptions |
| `PATCH` | `/api/enrollments/{id}/progress` | Mise à jour de la progression (0 à 100) |

La documentation complète est disponible dans Swagger UI.

## Utiliser le serveur MCP

Avec **MCP Inspector** :

```bash
npx @modelcontextprotocol/inspector
```

Choisissez le transport **SSE** et l'URL `http://localhost:8080/sse` : les 13 outils apparaissent
et peuvent être appelés directement.

Avec **Claude Desktop** (fichier `claude_desktop_config.json`) :

```json
{
  "mcpServers": {
    "learningbot": {
      "command": "npx",
      "args": ["-y", "mcp-remote", "http://localhost:8080/sse"]
    }
  }
}
```

## Tests

```bash
cd APICHATBOT && ./mvnw test     # 13 tests : unitaires (Mockito), web (MockMvc), intégration (H2)
cd frontend && npm test          # 11 tests : composant de chat, service HTTP, application (Vitest)
```

Les tests backend n'appellent jamais le vrai LLM : ils tournent sur une base H2 en mémoire avec une
fausse clé. La CI GitHub Actions (`.github/workflows/ci.yml`) lance les deux suites et le build à chaque push.

## Limites connues et pistes d'amélioration

- **Quota de l'offre gratuite Groq** (8 000 tokens par minute) : un message avec appels d'outils
  consomme plusieurs milliers de tokens. En cas de dépassement (HTTP 429), l'API relance
  automatiquement avec un délai croissant (3 s, 6 s, 12 s), puis affiche un message d'attente.

- **Pas d'authentification** : à ajouter avec Spring Security + JWT, pour que l'agent sache qui
  parle (« mes inscriptions ») et pour protéger l'API et le serveur MCP.
- **Mémoire en RAM** : elle est perdue au redémarrage. Spring AI propose un dépôt JDBC pour la persister.
- **Schéma géré par `ddl-auto=update`** : à remplacer par des migrations Flyway en production.
- **Déploiement** : conteneuriser le backend et le frontend dans le `docker-compose`.
