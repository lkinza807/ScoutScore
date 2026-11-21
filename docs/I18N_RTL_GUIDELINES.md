# RÈGLES BILINGUES (FR / AR) ET RTL : À APPLIQUER PAR LES DEUX DÉVELOPPEURS

## Règles générales
1. Toute Activity écrit "extends BaseActivity", jamais "extends AppCompatActivity".
2. Toute Activity est déclarée dans le Manifest.
3. Aucun texte visible écrit en dur (Java ou XML) : uniquement @string/... ou getString().
4. Chaque texte existe dans res/values (français) ET res/values-ar (arabe).
5. Dans le code, getString() s'appelle depuis une Activity (this), jamais depuis
   getApplicationContext() : sinon la langue choisie n'est pas appliquée.
6. Les dialogues (AlertDialog) se créent avec l'Activity : new AlertDialog.Builder(this).
7. La base ne contient que des CODES (ex. VALIDATED). L'affichage passe par LabelHelper.
8. Les textes saisis par la commission (titres, critères) ne sont pas traduits.
9. Les textes avec valeurs utilisent %1$s, %2$s (jamais de concaténation de phrases).

## Remplacements obligatoires dans les layouts XML
| Interdit (fixe)                | À utiliser (suit la langue)             |
|--------------------------------|------------------------------------------|
| layout_marginLeft / Right      | layout_marginStart / End                 |
| paddingLeft / Right            | paddingStart / End                       |
| drawableLeft / Right           | drawableStart / End                      |
| gravity="left" / "right"       | gravity="start" / "end"                  |
| layout_alignParentLeft/Right   | layout_alignParentStart / End            |
| layout_toLeftOf / toRightOf    | layout_toStartOf / toEndOf               |
| (ConstraintLayout) Left/Right  | constraintStart / constraintEnd          |

## Icônes
- Créées avec New > Vector Asset, nommées ic_xxx.
- Icône qui indique une DIRECTION (flèche, suivant, retour, envoyer) :
  cocher "Enable auto mirroring for RTL layout".
- NE PAS inverser : logos, photos, coche, signe +, horloge, chiffres.

## Champs de saisie
- E-mail, mot de passe, nombres, adresses : textDirection="ltr" et textAlignment="viewStart".
- Champs de texte libre (description) : ne rien forcer, la direction suit le texte.
- Descriptions multilignes : gravity="top|start".

## Nombres et dates
- Toujours formater avec LocaleHelper.getLocale(this) :
  String.format(LocaleHelper.getLocale(this), "%.1f", valeur)
- Les scores (ex. 8.5 / 10) : textDirection="ltr" pour garder l'ordre des chiffres.

## Navigation et listes
- LinearLayout horizontal, BottomNavigationView, RecyclerView : l'ordre se renverse seul.
- Ne jamais coder un ordre gauche/droite à la main.

## Check-list avant de fusionner un écran dans main (à cocher pour CHAQUE écran)
[ ] Écran testé en français puis en arabe
[ ] Aucun texte resté dans la mauvaise langue
[ ] Aucun attribut Left/Right (chercher "Left" et "Right" avec Ctrl+Shift+F)
[ ] Textes alignés à droite en arabe, boutons et icônes en miroir
[ ] Flèches directionnelles inversées, logos et photos intacts
[ ] Champs e-mail et mot de passe corrects en arabe
[ ] Nombres en chiffres 0-9
[ ] Changement de langue depuis l'écran : aucune donnée perdue
[ ] Aucun plantage en revenant sur l'écran précédent après un changement de langue
[ ] Dialogues et messages d'erreur traduits

## Outils pour tester le RTL
1. Aperçu : ouvrir un layout > Design > icône globe > "Preview as Right To Left".
2. Émulateur : Settings > System > Developer options > "Force RTL layout direction"
   (inverse la mise en page sans changer la langue).
3. Réel : bouton العربية de l'application.