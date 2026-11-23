package com.scoutscore.database;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;

import com.scoutscore.utils.Constants;
import com.scoutscore.utils.DateUtils;
import com.scoutscore.utils.PasswordHasher;

// Remplit la base au premier lancement : comptes, troupes, compétition, activités, critères.
// Les titres sont écrits en français / arabe car le contenu saisi n'est pas traduit par l'application.
public final class DemoDataSeeder {

    public static final String PASSWORD_COMMISSION = "Commission2026";
    public static final String PASSWORD_TROOP = "Troupe2026";

    private DemoDataSeeder() {
    }

    public static void seed(SQLiteDatabase db) {
        // 1. Troupes
        long troop1 = insertTroop(db, "Troupe Ibn Khaldoun", "Groupe Sfax Centre",
                "Ahmed Ben Salah", "+216 20 000 001");
        long troop2 = insertTroop(db, "Troupe Les Aigles", "Groupe Bizerte",
                "Salma Trabelsi", "+216 20 000 002");
        long troop3 = insertTroop(db, "Troupe Carthage", "Groupe Tunis Nord",
                "Karim Jebali", "+216 20 000 003");

        // 2. Comptes : un pour la commission, un par troupe
        insertUser(db, "commission@scoutscore.tn", PASSWORD_COMMISSION, Constants.ROLE_COMMISSION, null);
        insertUser(db, "troupe1@scoutscore.tn", PASSWORD_TROOP, Constants.ROLE_TROOP, troop1);
        insertUser(db, "troupe2@scoutscore.tn", PASSWORD_TROOP, Constants.ROLE_TROOP, troop2);
        insertUser(db, "troupe3@scoutscore.tn", PASSWORD_TROOP, Constants.ROLE_TROOP, troop3);

        // 3. Compétition active
        long competitionId = insertCompetition(db);

        // 4. Activités obligatoires (total 75 points)
        insertActivity(db, competitionId,
                "Nettoyage d'un espace naturel / تنظيف فضاء طبيعي",
                "Organiser une action de nettoyage dans un espace naturel (plage, forêt, parc) avec la troupe. / "
                        + "تنظيم حملة تنظيف في فضاء طبيعي (شاطئ، غابة، حديقة) مع الفرقة.",
                "Environnement / البيئة", 20, Constants.ACTIVITY_MANDATORY,
                new String[]{"Organisation / التنظيم", "Participation des membres / مشاركة الأعضاء",
                        "Impact sur l'environnement / الأثر على البيئة"},
                new double[]{6, 8, 6});

        insertActivity(db, competitionId,
                "Action de service à la communauté / عمل تطوعي لخدمة المجتمع",
                "Mener une action utile à la communauté locale (aide, sensibilisation, collecte). / "
                        + "القيام بعمل مفيد للمجتمع المحلي (مساعدة، توعية، جمع تبرعات).",
                "Service communautaire / خدمة المجتمع", 20, Constants.ACTIVITY_MANDATORY,
                new String[]{"Préparation / الإعداد", "Réalisation / التنفيذ",
                        "Bilan et suites / التقييم والمتابعة"},
                new double[]{5, 10, 5});

        insertActivity(db, competitionId,
                "Camp ou sortie en plein air / مخيم أو خرجة في الطبيعة",
                "Organiser un camp ou une sortie en plein air d'au moins une journée. / "
                        + "تنظيم مخيم أو خرجة في الطبيعة لمدة يوم على الأقل.",
                "Vie en plein air / الحياة في الطبيعة", 20, Constants.ACTIVITY_MANDATORY,
                new String[]{"Planification / التخطيط", "Sécurité / السلامة",
                        "Activités éducatives / الأنشطة التربوية"},
                new double[]{5, 5, 10});

        insertActivity(db, competitionId,
                "Atelier de secourisme / ورشة إسعافات أولية",
                "Animer un atelier de premiers secours pour les membres de la troupe. / "
                        + "تنشيط ورشة إسعافات أولية لفائدة أعضاء الفرقة.",
                "Santé et secourisme / الصحة والإسعاف", 15, Constants.ACTIVITY_MANDATORY,
                new String[]{"Contenu / المحتوى", "Pratique / التطبيق العملي",
                        "Participation / المشاركة"},
                new double[]{5, 5, 5});

        // 5. Activités bonus (total 25 points)
        insertActivity(db, competitionId,
                "Découverte du patrimoine local / اكتشاف التراث المحلي",
                "Découvrir un site ou une tradition du patrimoine local et le présenter. / "
                        + "اكتشاف موقع أو تقليد من التراث المحلي وتقديمه.",
                "Culture et patrimoine / الثقافة والتراث", 15, Constants.ACTIVITY_BONUS,
                new String[]{"Recherche / البحث", "Présentation / العرض", "Originalité / الأصالة"},
                new double[]{5, 5, 5});

        insertActivity(db, competitionId,
                "Création artistique scoute / إبداع فني كشفي",
                "Réaliser une œuvre créative (affiche, chant, théâtre) sur un thème scout. / "
                        + "إنجاز عمل إبداعي (ملصق، أغنية، مسرحية) حول موضوع كشفي.",
                "Créativité / الإبداع", 10, Constants.ACTIVITY_BONUS,
                new String[]{"Idée / الفكرة", "Réalisation / التنفيذ", "Message scout / الرسالة الكشفية"},
                new double[]{4, 4, 2});

        // 6. Inscription des trois troupes à la compétition
        insertRegistration(db, competitionId, troop1);
        insertRegistration(db, competitionId, troop2);
        insertRegistration(db, competitionId, troop3);
        // 7. Une édition passée, finalisée, avec son classement final figé
        insertPastEdition(db, troop1, troop2, troop3);

    }
    private static void insertPastEdition(SQLiteDatabase db, long troop1, long troop2, long troop3) {
        ContentValues v = new ContentValues();
        v.put("title", "Compétition régionale 2025 / المسابقة الجهوية 2025");
        v.put("year", 2025);
        v.put("startDate", "2025-10-01");
        v.put("endDate", "2025-12-31");
        v.put("status", Constants.COMPETITION_FINALIZED);
        v.put("registrationOpen", 0);
        v.put("submissionsOpen", 0);
        v.put("rankingPublished", 1);
        long competitionId = db.insertOrThrow(DatabaseHelper.TABLE_COMPETITIONS, null, v);

        insertFinalRank(db, competitionId, troop2, 78.5, 1);
        insertFinalRank(db, competitionId, troop3, 64, 2);
        insertFinalRank(db, competitionId, troop1, 51.5, 3);
    }

    private static void insertFinalRank(SQLiteDatabase db, long competitionId, long troopId,
                                        double total, int position) {
        ContentValues v = new ContentValues();
        v.put("competitionId", competitionId);
        v.put("troopId", troopId);
        v.put("totalScore", total);
        v.put("rankPosition", position);
        db.insertOrThrow(DatabaseHelper.TABLE_FINAL_RANKING, null, v);
    }

    private static long insertTroop(SQLiteDatabase db, String name, String groupName,
                                    String responsible, String contact) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("groupName", groupName);
        v.put("responsibleName", responsible);
        v.put("contact", contact);
        v.put("active", 1);
        return db.insertOrThrow(DatabaseHelper.TABLE_TROOPS, null, v);
    }

    private static void insertUser(SQLiteDatabase db, String email, String password,
                                   String role, Long troopId) {
        ContentValues v = new ContentValues();
        v.put("email", email);
        v.put("passwordHash", PasswordHasher.hash(password));
        v.put("role", role);
        if (troopId != null) {
            v.put("troopId", troopId);
        }
        v.put("active", 1);
        db.insertOrThrow(DatabaseHelper.TABLE_USERS, null, v);
    }

    private static long insertCompetition(SQLiteDatabase db) {
        ContentValues v = new ContentValues();
        v.put("title", "Compétition régionale 2026 / المسابقة الجهوية 2026");
        v.put("year", 2026);
        v.put("startDate", "2026-10-01");
        v.put("endDate", "2026-12-31");
        v.put("status", Constants.COMPETITION_ACTIVE);
        v.put("registrationOpen", 1);
        v.put("submissionsOpen", 1);
        v.put("rankingPublished", 0);
        return db.insertOrThrow(DatabaseHelper.TABLE_COMPETITIONS, null, v);
    }

    // Crée l'activité dans le catalogue, la copie figée dans la compétition,
    // puis ses critères (catalogue + copie figée).
    private static void insertActivity(SQLiteDatabase db, long competitionId, String title,
                                       String description, String category, double maxPoints,
                                       String type, String[] criteriaNames, double[] criteriaMax) {
        // Catalogue
        ContentValues a = new ContentValues();
        a.put("title", title);
        a.put("description", description);
        a.put("category", category);
        a.put("maxPoints", maxPoints);
        a.put("active", 1);
        long activityId = db.insertOrThrow(DatabaseHelper.TABLE_ACTIVITY_CATALOG, null, a);

        // Copie figée dans la compétition
        ContentValues ca = new ContentValues();
        ca.put("competitionId", competitionId);
        ca.put("activityId", activityId);
        ca.put("activityType", type);
        ca.put("titleSnapshot", title);
        ca.put("descriptionSnapshot", description);
        ca.put("categorySnapshot", category);
        ca.put("maxPointsSnapshot", maxPoints);
        ca.put("status", Constants.COMP_ACTIVITY_ACTIVE);
        long competitionActivityId =
                db.insertOrThrow(DatabaseHelper.TABLE_COMPETITION_ACTIVITIES, null, ca);

        // Critères
        for (int i = 0; i < criteriaNames.length; i++) {
            ContentValues c = new ContentValues();
            c.put("activityId", activityId);
            c.put("name", criteriaNames[i]);
            c.put("maxPoints", criteriaMax[i]);   // les pourcentages 100/50/10 sont les valeurs par défaut
            long criterionId = db.insertOrThrow(DatabaseHelper.TABLE_CRITERIA, null, c);

            ContentValues cc = new ContentValues();
            cc.put("competitionActivityId", competitionActivityId);
            cc.put("criterionId", criterionId);
            cc.put("name", criteriaNames[i]);
            cc.put("maxPoints", criteriaMax[i]);
            cc.put("bienPercentage", 100);
            cc.put("moyenPercentage", 50);
            cc.put("mediocrePercentage", 10);
            db.insertOrThrow(DatabaseHelper.TABLE_COMPETITION_CRITERIA, null, cc);
        }
    }

    private static void insertRegistration(SQLiteDatabase db, long competitionId, long troopId) {
        ContentValues v = new ContentValues();
        v.put("competitionId", competitionId);
        v.put("troopId", troopId);
        v.put("registeredAt", DateUtils.now());
        db.insertOrThrow(DatabaseHelper.TABLE_COMPETITION_TROOPS, null, v);
    }
}