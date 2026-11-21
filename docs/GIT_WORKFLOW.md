# FLUX DE TRAVAIL GIT (projet réalisé seule)

## Principe
- main = la version stable : elle compile et se lance toujours.
- Une branche courte par fonctionnalité : feature/<sujet> (ex. feature/auth-login).
- On fusionne dans main seulement après un test sur l'émulateur (français ET arabe),
  puis on supprime la branche.

## Messages de commit (en français)
Format : "Type : description courte"
Types : Ajout, Correction, Modification, Refonte, Documentation, Nettoyage
Exemples :
Ajout : écran de connexion avec vérification du mot de passe
Correction : le score dépassait le maximum de l'activité

## Routine pour chaque fonctionnalité
1. git checkout main
2. git checkout -b feature/<sujet>
3. Coder par petites étapes ; un commit à chaque étape qui fonctionne
4. Tester sur l'émulateur, en français puis en arabe
5. git checkout main
6. git merge feature/<sujet>
7. git branch -d feature/<sujet>
8. (si GitHub) git push

## Ne jamais enregistrer
local.properties, dossiers build/, mots de passe, clés d'accès.

## Jalons (tags)
phase1-socle : fin de la Phase 1 (modèles, base SQLite, bilingue, session et rôles)

## Commandes utiles
git status                          état du dépôt
git log --oneline --graph --all     historique en arbre
git diff                            changements pas encore enregistrés
git restore <fichier>               annuler les changements d'un fichier non enregistré
git checkout <tag ou commit>        revoir une ancienne version (puis : git checkout main)