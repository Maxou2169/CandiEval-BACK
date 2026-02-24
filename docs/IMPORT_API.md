# 📦 API Import Candidatures — Documentation Frontend

## Vue d'ensemble

L'import permet d'uploader un fichier **ZIP** contenant :
- Un fichier **Excel (.xlsx)** avec la liste des candidats
- Des fichiers **PDF** (bordereaux) nommés par identifiant EEF

Le système crée automatiquement les candidats et candidatures, puis associe chaque PDF au candidat correspondant.

---

## 🔐 Authentification

Tous les endpoints nécessitent un **token JWT** (rôle `ROLE_RESPONSABLE` pour l'import).

```
Authorization: Bearer <token>
```

---

## 1. Importer un ZIP

### `POST /api/import/{sessionId}`

| Paramètre   | Type   | Description                           |
|-------------|--------|---------------------------------------|
| `sessionId` | Path   | ID de la session d'évaluation cible   |
| `file`      | Form   | Fichier ZIP (multipart/form-data)     |

### Format du ZIP attendu

```
import.zip
├── liste_candidats.xlsx       ← n'importe quel nom, seul fichier .xlsx
├── AB12-34567-C89-001.pdf     ← nommé par identifiant EEF
├── XY98-76543-D21-002.pdf
└── ...
```

### Format de l'Excel (.xlsx)

Le système cherche automatiquement la ligne d'en-tête (dans les 20 premières lignes) contenant ces colonnes :

| Colonne obligatoire       | Mots-clés reconnus                          |
|--------------------------|---------------------------------------------|
| **Identifiant EEF**      | `identifiant`, `eef`, `id_eef`              |
| **NOM**                  | `nom`                                       |
| **Prénoms**              | `prénom`, `prenom`, `prénom(s)`              |
| **Adresse courriel**     | `courriel`, `mail`, `email`                 |

> Les noms de colonnes sont détectés par mots-clés, l'ordre n'a pas d'importance.

### Exemple Angular

```typescript
import { HttpClient } from '@angular/common/http';

// Dans votre service
importCandidatures(sessionId: number, zipFile: File) {
  const formData = new FormData();
  formData.append('file', zipFile);

  return this.http.post<ImportResult>(
    `/api/import/${sessionId}`,
    formData,
    {
      headers: {
        'Authorization': `Bearer ${this.authService.getToken()}`
      }
      // NE PAS mettre Content-Type, Angular le gère automatiquement avec FormData
    }
  );
}
```

### Réponse — `200 OK`

```json
{
  "totalLignesExcel": 25,
  "candidaturesCrees": 23,
  "pdfsAssocies": 20,
  "pdfManquants": 3,
  "doublonsIgnores": 2,
  "identifiantsSansPdf": ["AB12-99999-X00-001", "CD34-88888-Y00-002", "EF56-77777-Z00-003"],
  "identifiantsDoublons": ["XY12-34567-C89-001", "MN45-67890-A12-004"],
  "warnings": [
    "Ligne 5 : email manquant pour identifiant AB12-11111-B00-005",
    "PDF orphelin ignoré : fichier_inconnu.pdf"
  ]
}
```

### Interface TypeScript

```typescript
export interface ImportResult {
  totalLignesExcel: number;       // Nombre total de lignes dans l'Excel
  candidaturesCrees: number;      // Candidatures effectivement créées
  pdfsAssocies: number;           // PDFs associés avec succès
  pdfManquants: number;           // Candidats sans PDF correspondant
  doublonsIgnores: number;        // Lignes ignorées (même EEF déjà dans la session)
  identifiantsSansPdf: string[];  // Liste des identifiants EEF sans PDF
  identifiantsDoublons: string[]; // Liste des identifiants EEF en doublon
  warnings: string[];             // Messages d'avertissement détaillés
}
```

### Codes d'erreur

| Code | Description                                       |
|------|---------------------------------------------------|
| 200  | Import réussi (voir détails dans la réponse)      |
| 400  | Fichier non ZIP, ZIP vide, ou pas de fichier Excel |
| 403  | Rôle insuffisant (il faut `ROLE_RESPONSABLE`)      |
| 404  | Session introuvable                                |

---

## 2. Télécharger un PDF

### `GET /api/documents/{documentId}/pdf`

| Paramètre     | Type | Description        |
|---------------|------|--------------------|
| `documentId`  | Path | ID du document     |

### Réponse

- **200** : Le fichier PDF (`Content-Type: application/pdf`)
- **404** : Document introuvable ou fichier manquant

### Exemple Angular

```typescript
// Ouvrir le PDF dans un nouvel onglet
ouvrirPdf(documentId: number) {
  const token = this.authService.getToken();
  
  this.http.get(`/api/documents/${documentId}/pdf`, {
    responseType: 'blob',
    headers: { 'Authorization': `Bearer ${token}` }
  }).subscribe(blob => {
    const url = URL.createObjectURL(blob);
    window.open(url, '_blank');
  });
}
```

---

## 3. Récupérer les documents d'une candidature

Les documents sont inclus dans le détail d'une candidature via l'endpoint existant :

### `GET /api/candidatures/{candidatureId}`

Le champ `documents` dans la réponse contient la liste des documents associés (avec leur `id` et `cheminFichier`).

---

## ⚙️ Limites techniques

| Paramètre                  | Valeur   |
|---------------------------|----------|
| Taille max du fichier      | **200 MB** |
| Taille max de la requête   | **200 MB** |
| Formats PDF acceptés       | `.pdf`   |
| Format Excel accepté       | `.xlsx`  |

---

## 🔗 Swagger UI

Documentation interactive disponible sur : `http://localhost:8080/swagger-ui.html`

Le endpoint import se trouve dans la section **Import**.
