# ScoutScore 🏕️

**ScoutScore** est une application Android de gestion et de classement de compétitions entre troupes scoutes. Elle permet aux troupes de soumettre leurs activités avec des justificatifs (photos, documents) et à la commission régionale de les évaluer, de les noter et de publier un classement final.

L'application est **bilingue (français / arabe)**, avec prise en charge de l'affichage de droite à gauche (RTL) et du mode sombre.

---

## ✨ Fonctionnalités

### 👥 Espace Troupe
- Tableau de bord avec l'état de la compétition en cours
- Consultation des activités obligatoires et bonus
- Création de soumissions (brouillon, envoi) avec photos et documents justificatifs
- Suivi du statut des soumissions et gestion des corrections demandées
- Consultation du classement et du profil de la troupe
- Notifications

### 🛡️ Espace Commission
- Tableau de bord avec statistiques
- Création et configuration des compétitions (activités, critères, barèmes)
- Catalogue d'activités réutilisables
- Gestion des troupes inscrites
- Examen et évaluation des soumissions : validation, demande de correction ou rejet
- Évaluation par critère (niveaux *Bien / Moyen / Médiocre* ou notation manuelle)
- Finalisation de la compétition et publication du classement
- Journal d'audit des actions sensibles

### 🔄 Cycle de vie d'une soumission
`Brouillon → Soumise → En cours d'évaluation → Validée / Correction demandée / Rejetée`

---

## 🧰 Technologies

| Élément | Détail |
|---|---|
| Langage | Java 11 |
| Plateforme | Android (minSdk 24, targetSdk 37) |
| Interface | Material Components, ConstraintLayout, AppCompat |
| Base de données | SQLite (locale, via `DatabaseHelper`) |
| Build | Gradle (Kotlin DSL) |
| Langues | Français, Arabe |

---

## 🗂️ Structure du projet

```
app/src/main/java/com/scoutscore/
├── auth/          Connexion et gestion de session
├── troop/         Écrans de l'espace Troupe
├── commission/    Écrans de l'espace Commission
├── repositories/  Accès aux données (soumissions, scores, classements, ...)
├── models/        Classes de données (User, Troop, Competition, Score, ...)
├── database/      DatabaseHelper et données de démonstration
├── adapters/      Adaptateurs de listes
└── utils/         Constantes, calcul des scores, langue, fichiers, etc.
```

---

## 🚀 Installation

### Prérequis
- [Android Studio](https://developer.android.com/studio) (version récente)
- JDK 11 ou supérieur
- Un émulateur ou un téléphone Android (Android 7.0+)

### Étapes
1. Clone le dépôt :
   ```bash
   git clone https://github.com/lkinza807/ScoutScore.git
   ```
2. Ouvre le dossier dans Android Studio.
3. Attends la fin de la synchronisation Gradle.
4. Lance l'application sur un émulateur ou un appareil (▶ **Run**).

---

## 🔑 Comptes de démonstration

Au premier lancement, la base est remplie automatiquement avec des données de test :

| Rôle | Email | Mot de passe |
|---|---|---|
| Commission | `commission@scoutscore.tn` | `Commission2026` |
| Troupe 1 | `troupe1@scoutscore.tn` | `Troupe2026` |
| Troupe 2 | `troupe2@scoutscore.tn` | `Troupe2026` |
| Troupe 3 | `troupe3@scoutscore.tn` | `Troupe2026` |

> ⚠️ Ces comptes servent uniquement à la démonstration.

---


## 🛣️ Pistes d'amélioration
- Synchronisation avec un serveur distant
- Export du classement en PDF
- Notifications push

---

## 👤 Auteur

Projet réalisé par **Kinza Lajnef et Slim Djemel** — [GitHub](https://github.com/lkinza807, https://github.com/djemelslim4-cyber)


