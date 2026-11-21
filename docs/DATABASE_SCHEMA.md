# SCHÉMA SQLITE DE SCOUTSCORE

Conventions
- Booléens : INTEGER 0 ou 1 (SQLite n'a pas de type booléen)
- Dates : TEXT "yyyy-MM-dd" ; date et heure : TEXT "yyyy-MM-dd HH:mm:ss"
- Points : REAL (nombres décimaux)
- FK : clé étrangère. CASCADE : les lignes enfants sont supprimées avec le parent.
  Sans mention : la suppression du parent est refusée.
- On ne supprime pas les troupes, comptes, compétitions et activités : on les désactive.

Ordre de création (une table ne peut référencer qu'une table déjà créée)
TROOPS, USERS, COMPETITIONS, ACTIVITY_CATALOG, CRITERIA,
COMPETITION_ACTIVITIES, COMPETITION_CRITERIA, COMPETITION_TROOPS,
SUBMISSIONS, EVIDENCE, SCORES, CRITERION_SCORES,
NOTIFICATIONS, AUDIT_LOGS, FINAL_RANKING

-------------------------------------------------------------
TROOPS
id               INTEGER  PK AUTOINCREMENT
name             TEXT     NOT NULL UNIQUE
groupName        TEXT
responsibleName  TEXT     NOT NULL
contact          TEXT
active           INTEGER  NOT NULL DEFAULT 1, CHECK (0 ou 1)

USERS
id               INTEGER  PK AUTOINCREMENT
email            TEXT     NOT NULL UNIQUE
passwordHash     TEXT     NOT NULL
role             TEXT     NOT NULL, CHECK ('TROOP' ou 'COMMISSION')
troopId          INTEGER  FK -> TROOPS(id), UNIQUE (un seul compte par troupe)
active           INTEGER  NOT NULL DEFAULT 1, CHECK (0 ou 1)
CHECK : role TROOP => troopId renseigné ; role COMMISSION => troopId NULL

COMPETITIONS
id               INTEGER  PK AUTOINCREMENT
title            TEXT     NOT NULL
year             INTEGER  NOT NULL
startDate        TEXT     NOT NULL
endDate          TEXT     NOT NULL, CHECK (endDate >= startDate)
status           TEXT     NOT NULL DEFAULT 'INACTIVE',
CHECK ('INACTIVE', 'ACTIVE' ou 'FINALIZED')
registrationOpen INTEGER  NOT NULL DEFAULT 0
submissionsOpen  INTEGER  NOT NULL DEFAULT 0
rankingPublished INTEGER  NOT NULL DEFAULT 0
INDEX UNIQUE PARTIEL sur (status) WHERE status = 'ACTIVE'
=> une seule compétition active à la fois

ACTIVITY_CATALOG
id               INTEGER  PK AUTOINCREMENT
title            TEXT     NOT NULL
description      TEXT
category         TEXT     NOT NULL
maxPoints        REAL     NOT NULL, CHECK (> 0)
active           INTEGER  NOT NULL DEFAULT 1

CRITERIA                      (critères du catalogue, modifiables)
id               INTEGER  PK AUTOINCREMENT
activityId       INTEGER  NOT NULL FK -> ACTIVITY_CATALOG(id) ON DELETE CASCADE
name             TEXT     NOT NULL
description      TEXT
maxPoints        REAL     NOT NULL, CHECK (> 0)
bienPercentage      REAL  NOT NULL DEFAULT 100, CHECK (0 à 100)
moyenPercentage     REAL  NOT NULL DEFAULT 50,  CHECK (0 à 100)
mediocrePercentage  REAL  NOT NULL DEFAULT 10,  CHECK (0 à 100)

COMPETITION_ACTIVITIES        (copie figée d'une activité dans une édition)
id               INTEGER  PK AUTOINCREMENT
competitionId    INTEGER  NOT NULL FK -> COMPETITIONS(id)
activityId       INTEGER  NOT NULL FK -> ACTIVITY_CATALOG(id)   (origine)
activityType     TEXT     NOT NULL, CHECK ('MANDATORY' ou 'BONUS')
titleSnapshot        TEXT NOT NULL
descriptionSnapshot  TEXT
categorySnapshot     TEXT NOT NULL                              [M2]
maxPointsSnapshot    REAL NOT NULL
status           TEXT     NOT NULL DEFAULT 'ACTIVE',
CHECK ('ACTIVE' ou 'INACTIVE')  (visible par les troupes ?)
UNIQUE (competitionId, activityId)

COMPETITION_CRITERIA          (copie figée des critères)           [M1]
id                    INTEGER PK AUTOINCREMENT
competitionActivityId INTEGER NOT NULL FK -> COMPETITION_ACTIVITIES(id) ON DELETE CASCADE
criterionId           INTEGER FK -> CRITERIA(id) ON DELETE SET NULL  (origine)
name                  TEXT    NOT NULL
description           TEXT
maxPoints             REAL    NOT NULL, CHECK (> 0)
bienPercentage, moyenPercentage, mediocrePercentage   REAL NOT NULL

COMPETITION_TROOPS            (inscriptions)                       [M5]
id               INTEGER  PK AUTOINCREMENT
competitionId    INTEGER  NOT NULL FK -> COMPETITIONS(id)
troopId          INTEGER  NOT NULL FK -> TROOPS(id)
registeredAt     TEXT     NOT NULL
UNIQUE (competitionId, troopId)

SUBMISSIONS
id                    INTEGER PK AUTOINCREMENT
competitionId         INTEGER NOT NULL FK -> COMPETITIONS(id)
competitionActivityId INTEGER NOT NULL FK -> COMPETITION_ACTIVITIES(id)
troopId               INTEGER NOT NULL FK -> TROOPS(id)
description           TEXT
completionDate        TEXT
achievedObjectives    TEXT                                         [M4]
reviewComment         TEXT                                         [M3]
status                TEXT NOT NULL DEFAULT 'DRAFT',
CHECK (DRAFT, SUBMITTED, UNDER_EVALUATION,
REVISION_REQUESTED, VALIDATED, REJECTED)
submittedAt           TEXT
UNIQUE (competitionActivityId, troopId)   (une troupe = une soumission par activité)

EVIDENCE
id               INTEGER  PK AUTOINCREMENT
submissionId     INTEGER  NOT NULL FK -> SUBMISSIONS(id) ON DELETE CASCADE
filePath         TEXT     NOT NULL
fileType         TEXT     NOT NULL, CHECK ('PHOTO' ou 'DOCUMENT')

SCORES
id               INTEGER  PK AUTOINCREMENT
submissionId     INTEGER  NOT NULL UNIQUE FK -> SUBMISSIONS(id)
evaluatorId      INTEGER  NOT NULL FK -> USERS(id)
automaticTotal   REAL     NOT NULL DEFAULT 0, CHECK (>= 0)
finalScore       REAL     NOT NULL DEFAULT 0, CHECK (>= 0)
validatedAt      TEXT     (NULL tant que la note n'est pas officielle)

CRITERION_SCORES
id                    INTEGER PK AUTOINCREMENT
scoreId               INTEGER NOT NULL FK -> SCORES(id) ON DELETE CASCADE
competitionCriterionId INTEGER NOT NULL FK -> COMPETITION_CRITERIA(id)  [M1]
criterionMaxPoints    REAL    NOT NULL
evaluationMode        TEXT    NOT NULL, CHECK ('LEVEL' ou 'MANUAL')
selectedLevel         TEXT    CHECK (NULL, 'BIEN', 'MOYEN' ou 'MEDIOCRE')
selectedPercentage    REAL
manualScore           REAL
awardedPoints         REAL    NOT NULL, CHECK (0 <= awardedPoints <= criterionMaxPoints)
UNIQUE (scoreId, competitionCriterionId)
CHECK : mode LEVEL => selectedLevel renseigné et manualScore NULL
mode MANUAL => manualScore renseigné (entre 0 et criterionMaxPoints)
et selectedLevel NULL

NOTIFICATIONS                                                        [M7]
id               INTEGER  PK AUTOINCREMENT
userId           INTEGER  NOT NULL FK -> USERS(id) ON DELETE CASCADE
type             TEXT     NOT NULL  (code, ex. SUBMISSION_VALIDATED)
relatedId        INTEGER  (soumission ou compétition concernée)
isRead           INTEGER  NOT NULL DEFAULT 0
createdAt        TEXT     NOT NULL

AUDIT_LOGS                    (journal : on ajoute, on ne modifie jamais)
id               INTEGER  PK AUTOINCREMENT
actorId          INTEGER  NOT NULL FK -> USERS(id)
action           TEXT     NOT NULL  (code, ex. VALIDATE_SCORE)
targetId         INTEGER
details          TEXT
timestamp        TEXT     NOT NULL

FINAL_RANKING                 (classement figé à la publication)   [M6]
id               INTEGER  PK AUTOINCREMENT
competitionId    INTEGER  NOT NULL FK -> COMPETITIONS(id)
troopId          INTEGER  NOT NULL FK -> TROOPS(id)
totalScore       REAL     NOT NULL
rankPosition     INTEGER  NOT NULL   (égalité de score = même position)
UNIQUE (competitionId, troopId)

-------------------------------------------------------------
Classement provisoire (requête type)
Total d'une troupe = SUM(SCORES.finalScore) des soumissions de statut VALIDATED
de l'édition. Une soumission a au plus un score (UNIQUE), donc jamais comptée deux fois.