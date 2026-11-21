package com.scoutscore.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // ---------- Informations générales ----------
    public static final String DB_NAME = "scoutscore.db";
    // À augmenter (2, 3...) à chaque modification du schéma, après accord du binôme
    public static final int DB_VERSION = 2;

    // ---------- Noms des tables (utilisés par les repositories) ----------
    public static final String TABLE_TROOPS = "TROOPS";
    public static final String TABLE_USERS = "USERS";
    public static final String TABLE_COMPETITIONS = "COMPETITIONS";
    public static final String TABLE_ACTIVITY_CATALOG = "ACTIVITY_CATALOG";
    public static final String TABLE_CRITERIA = "CRITERIA";
    public static final String TABLE_COMPETITION_ACTIVITIES = "COMPETITION_ACTIVITIES";
    public static final String TABLE_COMPETITION_CRITERIA = "COMPETITION_CRITERIA";
    public static final String TABLE_COMPETITION_TROOPS = "COMPETITION_TROOPS";
    public static final String TABLE_SUBMISSIONS = "SUBMISSIONS";
    public static final String TABLE_EVIDENCE = "EVIDENCE";
    public static final String TABLE_SCORES = "SCORES";
    public static final String TABLE_CRITERION_SCORES = "CRITERION_SCORES";
    public static final String TABLE_NOTIFICATIONS = "NOTIFICATIONS";
    public static final String TABLE_AUDIT_LOGS = "AUDIT_LOGS";
    public static final String TABLE_FINAL_RANKING = "FINAL_RANKING";

    // ---------- Une seule instance partagée dans toute l'application ----------
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ---------- Instructions SQL de création ----------

    private static final String CREATE_TROOPS =
            "CREATE TABLE TROOPS ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "name TEXT NOT NULL UNIQUE, "
                    + "groupName TEXT, "
                    + "responsibleName TEXT NOT NULL, "
                    + "contact TEXT, "
                    + "active INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0, 1))"
                    + ")";

    private static final String CREATE_USERS =
            "CREATE TABLE USERS ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "email TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                    + "passwordHash TEXT NOT NULL, "
                    + "role TEXT NOT NULL CHECK (role IN ('TROOP', 'COMMISSION')), "
                    + "troopId INTEGER UNIQUE, "
                    + "active INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0, 1)), "
                    + "FOREIGN KEY (troopId) REFERENCES TROOPS(id), "
                    + "CHECK ((role = 'TROOP' AND troopId IS NOT NULL) "
                    + "OR (role = 'COMMISSION' AND troopId IS NULL))"
                    + ")";

    private static final String CREATE_COMPETITIONS =
            "CREATE TABLE COMPETITIONS ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "title TEXT NOT NULL, "
                    + "year INTEGER NOT NULL, "
                    + "startDate TEXT NOT NULL, "
                    + "endDate TEXT NOT NULL, "
                    + "status TEXT NOT NULL DEFAULT 'INACTIVE' "
                    + "CHECK (status IN ('INACTIVE', 'ACTIVE', 'FINALIZED')), "
                    + "registrationOpen INTEGER NOT NULL DEFAULT 0 CHECK (registrationOpen IN (0, 1)), "
                    + "submissionsOpen INTEGER NOT NULL DEFAULT 0 CHECK (submissionsOpen IN (0, 1)), "
                    + "rankingPublished INTEGER NOT NULL DEFAULT 0 CHECK (rankingPublished IN (0, 1)), "
                    + "CHECK (endDate >= startDate)"
                    + ")";

    // Une seule compétition ACTIVE à la fois
    private static final String CREATE_INDEX_ONE_ACTIVE =
            "CREATE UNIQUE INDEX idx_one_active_competition "
                    + "ON COMPETITIONS(status) WHERE status = 'ACTIVE'";

    private static final String CREATE_ACTIVITY_CATALOG =
            "CREATE TABLE ACTIVITY_CATALOG ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "title TEXT NOT NULL, "
                    + "description TEXT, "
                    + "category TEXT NOT NULL, "
                    + "maxPoints REAL NOT NULL CHECK (maxPoints > 0), "
                    + "active INTEGER NOT NULL DEFAULT 1 CHECK (active IN (0, 1))"
                    + ")";

    private static final String CREATE_CRITERIA =
            "CREATE TABLE CRITERIA ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "activityId INTEGER NOT NULL, "
                    + "name TEXT NOT NULL, "
                    + "description TEXT, "
                    + "maxPoints REAL NOT NULL CHECK (maxPoints > 0), "
                    + "bienPercentage REAL NOT NULL DEFAULT 100 "
                    + "CHECK (bienPercentage BETWEEN 0 AND 100), "
                    + "moyenPercentage REAL NOT NULL DEFAULT 50 "
                    + "CHECK (moyenPercentage BETWEEN 0 AND 100), "
                    + "mediocrePercentage REAL NOT NULL DEFAULT 10 "
                    + "CHECK (mediocrePercentage BETWEEN 0 AND 100), "
                    + "FOREIGN KEY (activityId) REFERENCES ACTIVITY_CATALOG(id) ON DELETE CASCADE"
                    + ")";

    private static final String CREATE_COMPETITION_ACTIVITIES =
            "CREATE TABLE COMPETITION_ACTIVITIES ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "competitionId INTEGER NOT NULL, "
                    + "activityId INTEGER NOT NULL, "
                    + "activityType TEXT NOT NULL CHECK (activityType IN ('MANDATORY', 'BONUS')), "
                    + "titleSnapshot TEXT NOT NULL, "
                    + "descriptionSnapshot TEXT, "
                    + "categorySnapshot TEXT NOT NULL, "
                    + "maxPointsSnapshot REAL NOT NULL CHECK (maxPointsSnapshot > 0), "
                    + "status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'INACTIVE')), "
                    + "UNIQUE (competitionId, activityId), "
                    + "FOREIGN KEY (competitionId) REFERENCES COMPETITIONS(id), "
                    + "FOREIGN KEY (activityId) REFERENCES ACTIVITY_CATALOG(id)"
                    + ")";

    private static final String CREATE_COMPETITION_CRITERIA =
            "CREATE TABLE COMPETITION_CRITERIA ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "competitionActivityId INTEGER NOT NULL, "
                    + "criterionId INTEGER, "
                    + "name TEXT NOT NULL, "
                    + "description TEXT, "
                    + "maxPoints REAL NOT NULL CHECK (maxPoints > 0), "
                    + "bienPercentage REAL NOT NULL, "
                    + "moyenPercentage REAL NOT NULL, "
                    + "mediocrePercentage REAL NOT NULL, "
                    + "FOREIGN KEY (competitionActivityId) REFERENCES COMPETITION_ACTIVITIES(id) "
                    + "ON DELETE CASCADE, "
                    + "FOREIGN KEY (criterionId) REFERENCES CRITERIA(id) ON DELETE SET NULL"
                    + ")";

    private static final String CREATE_COMPETITION_TROOPS =
            "CREATE TABLE COMPETITION_TROOPS ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "competitionId INTEGER NOT NULL, "
                    + "troopId INTEGER NOT NULL, "
                    + "registeredAt TEXT NOT NULL, "
                    + "UNIQUE (competitionId, troopId), "
                    + "FOREIGN KEY (competitionId) REFERENCES COMPETITIONS(id), "
                    + "FOREIGN KEY (troopId) REFERENCES TROOPS(id)"
                    + ")";

    private static final String CREATE_SUBMISSIONS =
            "CREATE TABLE SUBMISSIONS ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "competitionId INTEGER NOT NULL, "
                    + "competitionActivityId INTEGER NOT NULL, "
                    + "troopId INTEGER NOT NULL, "
                    + "description TEXT, "
                    + "completionDate TEXT, "
                    + "achievedObjectives TEXT, "
                    + "reviewComment TEXT, "
                    + "status TEXT NOT NULL DEFAULT 'DRAFT' CHECK (status IN ("
                    + "'DRAFT', 'SUBMITTED', 'UNDER_EVALUATION', "
                    + "'REVISION_REQUESTED', 'VALIDATED', 'REJECTED')), "
                    + "submittedAt TEXT, "
                    + "UNIQUE (competitionActivityId, troopId), "
                    + "FOREIGN KEY (competitionId) REFERENCES COMPETITIONS(id), "
                    + "FOREIGN KEY (competitionActivityId) REFERENCES COMPETITION_ACTIVITIES(id), "
                    + "FOREIGN KEY (troopId) REFERENCES TROOPS(id)"
                    + ")";

    private static final String CREATE_EVIDENCE =
            "CREATE TABLE EVIDENCE ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "submissionId INTEGER NOT NULL, "
                    + "filePath TEXT NOT NULL, "
                    + "fileType TEXT NOT NULL CHECK (fileType IN ('PHOTO', 'DOCUMENT')), "
                    + "FOREIGN KEY (submissionId) REFERENCES SUBMISSIONS(id) ON DELETE CASCADE"
                    + ")";

    private static final String CREATE_SCORES =
            "CREATE TABLE SCORES ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "submissionId INTEGER NOT NULL UNIQUE, "
                    + "evaluatorId INTEGER NOT NULL, "
                    + "automaticTotal REAL NOT NULL DEFAULT 0 CHECK (automaticTotal >= 0), "
                    + "finalScore REAL NOT NULL DEFAULT 0 CHECK (finalScore >= 0), "
                    + "validatedAt TEXT, "
                    + "FOREIGN KEY (submissionId) REFERENCES SUBMISSIONS(id), "
                    + "FOREIGN KEY (evaluatorId) REFERENCES USERS(id)"
                    + ")";

    private static final String CREATE_CRITERION_SCORES =
            "CREATE TABLE CRITERION_SCORES ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "scoreId INTEGER NOT NULL, "
                    + "competitionCriterionId INTEGER NOT NULL, "
                    + "criterionMaxPoints REAL NOT NULL, "
                    + "evaluationMode TEXT NOT NULL CHECK (evaluationMode IN ('LEVEL', 'MANUAL')), "
                    + "selectedLevel TEXT CHECK (selectedLevel IN ('BIEN', 'MOYEN', 'MEDIOCRE')), "
                    + "selectedPercentage REAL, "
                    + "manualScore REAL, "
                    + "awardedPoints REAL NOT NULL, "
                    + "UNIQUE (scoreId, competitionCriterionId), "
                    + "CHECK (awardedPoints >= 0 AND awardedPoints <= criterionMaxPoints), "
                    + "CHECK ("
                    + "(evaluationMode = 'LEVEL' AND selectedLevel IS NOT NULL AND manualScore IS NULL) "
                    + "OR "
                    + "(evaluationMode = 'MANUAL' AND manualScore IS NOT NULL AND selectedLevel IS NULL "
                    + "AND manualScore >= 0 AND manualScore <= criterionMaxPoints)), "
                    + "FOREIGN KEY (scoreId) REFERENCES SCORES(id) ON DELETE CASCADE, "
                    + "FOREIGN KEY (competitionCriterionId) REFERENCES COMPETITION_CRITERIA(id)"
                    + ")";

    private static final String CREATE_NOTIFICATIONS =
            "CREATE TABLE NOTIFICATIONS ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "userId INTEGER NOT NULL, "
                    + "type TEXT NOT NULL, "
                    + "relatedId INTEGER, "
                    + "isRead INTEGER NOT NULL DEFAULT 0 CHECK (isRead IN (0, 1)), "
                    + "createdAt TEXT NOT NULL, "
                    + "FOREIGN KEY (userId) REFERENCES USERS(id) ON DELETE CASCADE"
                    + ")";

    private static final String CREATE_AUDIT_LOGS =
            "CREATE TABLE AUDIT_LOGS ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "actorId INTEGER NOT NULL, "
                    + "\"action\" TEXT NOT NULL, "
                    + "targetId INTEGER, "
                    + "details TEXT, "
                    + "timestamp TEXT NOT NULL, "
                    + "FOREIGN KEY (actorId) REFERENCES USERS(id)"
                    + ")";

    private static final String CREATE_FINAL_RANKING =
            "CREATE TABLE FINAL_RANKING ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "competitionId INTEGER NOT NULL, "
                    + "troopId INTEGER NOT NULL, "
                    + "totalScore REAL NOT NULL, "
                    + "rankPosition INTEGER NOT NULL, "
                    + "UNIQUE (competitionId, troopId), "
                    + "FOREIGN KEY (competitionId) REFERENCES COMPETITIONS(id), "
                    + "FOREIGN KEY (troopId) REFERENCES TROOPS(id)"
                    + ")";

    // Index pour accélérer les recherches les plus fréquentes
    private static final String CREATE_INDEX_SUBMISSIONS_TROOP =
            "CREATE INDEX idx_submissions_troop ON SUBMISSIONS(troopId)";

    private static final String CREATE_INDEX_SUBMISSIONS_COMPETITION =
            "CREATE INDEX idx_submissions_competition_status "
                    + "ON SUBMISSIONS(competitionId, status)";

    private static final String CREATE_INDEX_NOTIFICATIONS_USER =
            "CREATE INDEX idx_notifications_user ON NOTIFICATIONS(userId, isRead)";

    // ---------- Méthodes du cycle de vie ----------

    // Appelée à chaque ouverture, AVANT onCreate : on active les clés étrangères ici
    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    // Appelée une seule fois, quand la base n'existe pas encore.
    // L'ordre est important : une table ne peut référencer qu'une table déjà créée.
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TROOPS);
        db.execSQL(CREATE_USERS);
        db.execSQL(CREATE_COMPETITIONS);
        db.execSQL(CREATE_INDEX_ONE_ACTIVE);
        db.execSQL(CREATE_ACTIVITY_CATALOG);
        db.execSQL(CREATE_CRITERIA);
        db.execSQL(CREATE_COMPETITION_ACTIVITIES);
        db.execSQL(CREATE_COMPETITION_CRITERIA);
        db.execSQL(CREATE_COMPETITION_TROOPS);
        db.execSQL(CREATE_SUBMISSIONS);
        db.execSQL(CREATE_EVIDENCE);
        db.execSQL(CREATE_SCORES);
        db.execSQL(CREATE_CRITERION_SCORES);
        db.execSQL(CREATE_NOTIFICATIONS);
        db.execSQL(CREATE_AUDIT_LOGS);
        db.execSQL(CREATE_FINAL_RANKING);

        db.execSQL(CREATE_INDEX_SUBMISSIONS_TROOP);
        db.execSQL(CREATE_INDEX_SUBMISSIONS_COMPETITION);
        db.execSQL(CREATE_INDEX_NOTIFICATIONS_USER);
        DemoDataSeeder.seed(db);
    }

    // Appelée quand DB_VERSION augmente.
    // Pendant le développement : on supprime tout et on recrée (les données sont perdues).
    // Avant une vraie livraison, on la remplacerait par des modifications ciblées.
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        dropAllTables(db);
        onCreate(db);
    }

    // Suppression dans l'ordre INVERSE de la création (les enfants avant les parents)
    private void dropAllTables(SQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS FINAL_RANKING");
        db.execSQL("DROP TABLE IF EXISTS AUDIT_LOGS");
        db.execSQL("DROP TABLE IF EXISTS NOTIFICATIONS");
        db.execSQL("DROP TABLE IF EXISTS CRITERION_SCORES");
        db.execSQL("DROP TABLE IF EXISTS SCORES");
        db.execSQL("DROP TABLE IF EXISTS EVIDENCE");
        db.execSQL("DROP TABLE IF EXISTS SUBMISSIONS");
        db.execSQL("DROP TABLE IF EXISTS COMPETITION_TROOPS");
        db.execSQL("DROP TABLE IF EXISTS COMPETITION_CRITERIA");
        db.execSQL("DROP TABLE IF EXISTS COMPETITION_ACTIVITIES");
        db.execSQL("DROP TABLE IF EXISTS CRITERIA");
        db.execSQL("DROP TABLE IF EXISTS ACTIVITY_CATALOG");
        db.execSQL("DROP TABLE IF EXISTS COMPETITIONS");
        db.execSQL("DROP TABLE IF EXISTS USERS");
        db.execSQL("DROP TABLE IF EXISTS TROOPS");
    }
}