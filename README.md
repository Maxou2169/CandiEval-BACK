# CandiEval — BACK

Backend de l’application **CandiEval** (projet interne universitaire) : gestion des **sessions d’évaluation**, **candidatures**, **utilisateurs** et **workflow d’évaluation**.

> Important  
> - La branche **`dev`** contient la version **fonctionnelle** et à jour.  
> - La branche **`main`** est volontairement **vide / non déployée** : aucune mise en production publique (usage interne à la fac).

---

## Aperçu de l'application

> Interface Angular — [CandiEval-FRONT](https://github.com/Maxou2169/CandiEval-FRONT)

| Connexion | Mes sessions |
|:---------:|:------------:|
| ![Login](screenshots/login.png) | ![Sessions](screenshots/sessions.png) |

| Tableau de bord | Liste des candidatures |
|:--------------:|:---------------------:|
| ![Dashboard](screenshots/dashboard.png) | ![Candidatures](screenshots/candidatures.png) |

| Import ZIP (Excel + PDFs) |
|:-------------------------:|
| ![Import](screenshots/import.png) |

---

## Stack technique

- **Java 21**
- **Spring Boot 3.3.4**
- Spring Web (REST)
- Spring Data JPA
- Spring Security
- JWT (Resource Server)
- Swagger/OpenAPI via **springdoc-openapi**
- Base de données :
  - **PostgreSQL** (runtime)
  - **H2** (runtime, selon config)

---

## Démarrage rapide

### Prérequis

- Java **21**
- Maven (ou le wrapper `./mvnw`)
- Une base **PostgreSQL** (recommandé) ou H2 selon votre configuration locale

### Lancer l’application

Depuis la branche `dev` :

```bash
git checkout dev
./mvnw spring-boot:run
```

Par défaut, l’API est accessible sur :
- `http://localhost:8080`

---

## Documentation API (Swagger / OpenAPI)

Le projet embarque SpringDoc.

Selon la configuration, l’UI Swagger est généralement disponible ici :
- `http://localhost:8080/swagger-ui/index.html`

(Si ce n’est pas accessible, vérifier la configuration Spring/Security et les routes exposées.)

---

## Authentification

L’API utilise une authentification **JWT**.

Endpoints principaux (d’après la collection Postman) :
- `POST /api/auth/login` : connexion (retourne un token JWT)
- `GET /api/auth/me` : infos utilisateur courant (token requis)

Le token doit ensuite être envoyé dans l’en-tête :
```
Authorization: Bearer <token>
```

---

## Rôles (fonctionnel)

Deux rôles principaux sont utilisés par l’application :

- **RESPONSABLE** : accès complet (sessions, motifs, décisions finales, utilisateurs…)
- **EVALUATEUR** : accès restreint (candidatures assignées, annotations, etc.)

---

## Tester l’API avec Postman (recommandé)

Une collection Postman est disponible dans le dépôt :

- Collection : `postman/Candieval-API.postman_collection.json`
- Environment : `postman/Candieval-Local.postman_environment.json`

La collection est configurée avec :
- `baseUrl` = `http://localhost:8080`
- `token` (renseigné automatiquement après login via les scripts Postman)

### Exemples de parcours

1) **Login responsable/admin**
- `POST /api/auth/login`
- Exemple (dans Postman) : `admin@lyon1.fr` / `admin123`

2) **Lister les sessions**
- `GET /api/session-evaluation`

3) **Lister les candidatures d’une session**
- `GET /api/candidatures/session/{sessionId}?page=0&size=10`

---

## Principales routes exposées (aperçu)

D’après la collection Postman fournie :

### Auth
- `POST /api/auth/login`
- `GET /api/auth/me`

### Sessions d’évaluation
- `GET /api/session-evaluation`
- `GET /api/session-evaluation/{id}`
- `POST /api/session-evaluation/createSession`
- `POST /api/session-evaluation/addEvaluateur`

### Motifs
- `GET /api/motifs`
- `POST /api/motifs`
- `DELETE /api/motifs/{id}`

### Utilisateurs
- `GET /api/utilisateurs`

### Dashboard
- `GET /api/dashboard/session/{id}`
- `GET /api/dashboard/session/{id}/evaluateurs`

### Candidatures
- `GET /api/candidatures/session/{sessionId}` (avec filtres `etat`, `categorie`, `evaluateurId`, `search`, pagination…)
- `GET /api/candidatures/session/{sessionId}/my` (évaluateur)
- `GET /api/candidatures/{id}?sessionId={sessionId}`
- `PUT /api/candidatures/{id}/annotations`
- `PUT /api/candidatures/{id}/categorize`
- `PUT /api/candidatures/bulk-categorize`
- `PUT /api/candidatures/{id}/transfer`
- `PUT /api/candidatures/{id}/decision`

---

## Notes internes / projet universitaire

- Projet **interne** (pas de déploiement public).
- La branche `main` est maintenue vide tant qu’il n’y a pas de mise en production officielle.

---

## Identifiants de test

⚠️ À n’utiliser qu’en interne / environnement local.

Responsable de formation :
- Identifiant : `jean.dupont@lyon1.fr`
- Mot de passe : `motdepasse123`

Évaluateur :
- Identifiant : `test@gmail.com`
- Mot de passe : `test123`

> D’autres comptes existent aussi dans la collection Postman (ex: `admin@lyon1.fr` / `admin123`, `evaluateur@lyon1.fr` / `eval123`, etc.)
