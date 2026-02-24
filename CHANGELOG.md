## Ce qui a été ajouté

---

## Deux rôles, deux expériences différentes

L'application distingue deux types d'utilisateurs :

- **Responsable** : voit tout, gère tout (sessions, motifs, utilisateurs, décisions finales)
- **Evaluateur** : voit uniquement ce qui lui est assigné (ses sessions, ses candidatures)

---

## 1. Page d'accueil — Liste des sessions

Avant, l'application redirigeait directement vers le dashboard. Maintenant il y a un point d'entrée proper :

**`GET /api/session-evaluation`**

- Le **responsable** voit toutes les sessions.
- L'**évaluateur** voit uniquement les sessions auxquelles il a été ajouté.

C'est cette liste qui sert de page d'accueil après la connexion.

---

## 2. Motifs de refus — Paramétrage global

Un écran de paramétrage permet de gérer les motifs de refus disponibles dans l'application. Les motifs sont **globaux** : ils ne sont pas liés à une session particulière. Tous les évaluateurs voient la même liste de motifs, quelle que soit la session.

### Ce que peut faire le responsable :

| Action | Endpoint |
|---|---|
| Voir tous les motifs disponibles | `GET /api/motifs` |
| Créer un nouveau motif | `POST /api/motifs` |
| Supprimer un motif | `DELETE /api/motifs/{id}` |

---

## 3. Candidatures — Filtrage par rôle

L'endpoint de liste des candidatures respecte maintenant les rôles :

**`GET /api/candidatures/session/{sessionId}`**

- Le **responsable** voit toutes les candidatures de la session, avec possibilité de filtrer par évaluateur.
- L'**évaluateur** ne voit que ses candidatures assignées, automatiquement.

Rien à changer côté front pour ce comportement — il est géré côté serveur selon le token de connexion.

---

## 4. Liste des utilisateurs

Le responsable peut récupérer la liste de tous les utilisateurs de l'application pour les ajouter à une session.

**`GET /api/utilisateurs`** *(Responsable uniquement)*

Retourne : identifiant, prénom, nom, email, rôle(s).

---

## 5. Catégorisation en masse

Il est maintenant possible de catégoriser plusieurs candidatures d'un coup en une seule action.

**`PUT /api/candidatures/bulk-categorize`**

```json
{
    "candidatureIds": [1, 2, 3, 4, 5],
    "categorie": "OUI"
}
```

Retourne le nombre de candidatures mises à jour et celles ignorées (les candidatures déjà en décision finale ne sont pas modifiées).

------

## Récapitulatif des nouveaux endpoints

| Méthode | URL | Qui | Description |
|---|---|---|---|
| `GET` | `/api/session-evaluation` | Tous | Liste des sessions (filtrée par rôle) |
| `GET` | `/api/session-evaluation/{id}` | Tous | Détail d'une session |
| `GET` | `/api/motifs` | Tous | Liste de tous les motifs |
| `POST` | `/api/motifs` | Responsable | Créer un motif |
| `DELETE` | `/api/motifs/{id}` | Responsable | Supprimer un motif |
| `GET` | `/api/utilisateurs` | Responsable | Liste des utilisateurs |
| `PUT` | `/api/candidatures/bulk-categorize` | Tous | Catégoriser plusieurs candidatures |
