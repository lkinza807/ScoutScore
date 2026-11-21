package com.scoutscore.utils;

import android.content.Context;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.provider.OpenableColumns;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

// Copie les fichiers choisis dans le stockage PRIVÉ de l'application (aucune permission nécessaire)
// Arborescence : <stockage privé>/evidence/<id de la soumission>/<fichier>
public final class FileStorageHelper {

    private static final int MAX_IMAGE_SIDE = 1600;                  // pixels
    private static final long MAX_DOCUMENT_BYTES = 10L * 1024 * 1024; // 10 Mo

    private FileStorageHelper() {
    }

    private static File getEvidenceDir(Context context, int submissionId) throws IOException {
        File dir = new File(context.getFilesDir(), "evidence/" + submissionId);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("Dossier impossible à créer");
        }
        return dir;
    }

    // Copie une photo en la réduisant (1600 px max) et en corrigeant son orientation
    public static String importImage(Context context, Uri uri, int submissionId) throws IOException {
        // 1. Lire seulement les dimensions
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new IOException("Flux illisible");
            }
            BitmapFactory.decodeStream(in, null, bounds);
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw new IOException("Image invalide");
        }

        // 2. Décoder en sous-échantillonnant pour économiser la mémoire
        int sample = 1;
        while (Math.max(bounds.outWidth, bounds.outHeight) / sample > MAX_IMAGE_SIDE * 2) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        Bitmap bitmap;
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            bitmap = in == null ? null : BitmapFactory.decodeStream(in, null, options);
        }
        if (bitmap == null) {
            throw new IOException("Décodage impossible");
        }

        // 3. Redimensionner à 1600 px max et tourner selon l'orientation EXIF
        float scale = Math.min(1f, (float) MAX_IMAGE_SIDE / Math.max(bitmap.getWidth(), bitmap.getHeight()));
        Matrix matrix = new Matrix();
        matrix.postScale(scale, scale);
        matrix.postRotate(readRotation(context, uri));
        Bitmap result = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        if (result != bitmap) {
            bitmap.recycle();
        }

        // 4. Enregistrer en JPEG
        File file = new File(getEvidenceDir(context, submissionId), "img_" + System.currentTimeMillis() + ".jpg");
        try (OutputStream out = new FileOutputStream(file)) {
            result.compress(Bitmap.CompressFormat.JPEG, 85, out);
        } catch (IOException e) {
            file.delete();
            throw e;
        } finally {
            result.recycle();
        }
        return file.getAbsolutePath();
    }

    // Copie un document tel quel (10 Mo maximum)
    public static String importDocument(Context context, Uri uri, int submissionId) throws IOException {
        String name = sanitize(queryDisplayName(context, uri));
        File file = new File(getEvidenceDir(context, submissionId), System.currentTimeMillis() + "_" + name);

        long total = 0;
        try (InputStream in = context.getContentResolver().openInputStream(uri);
             OutputStream out = new FileOutputStream(file)) {
            if (in == null) {
                throw new IOException("Flux illisible");
            }
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                total += read;
                if (total > MAX_DOCUMENT_BYTES) {
                    throw new IOException("Fichier trop volumineux");
                }
                out.write(buffer, 0, read);
            }
        } catch (IOException e) {
            file.delete();   // jamais de fichier partiel
            throw e;
        }
        return file.getAbsolutePath();
    }

    // Nom lisible d'un fichier enregistré (sans le préfixe numérique)
    public static String displayName(String path) {
        String name = new File(path).getName();
        int index = name.indexOf('_');
        return index > 0 ? name.substring(index + 1) : name;
    }

    public static void deleteFile(String path) {
        if (path == null) {
            return;
        }
        File file = new File(path);
        if (file.exists()) {
            file.delete();
        }
    }

    // Miniature d'une image enregistrée (null si illisible)
    public static Bitmap loadThumbnail(String path, int maxSidePx) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }
        int sample = 1;
        while (Math.min(bounds.outWidth, bounds.outHeight) / (sample * 2) >= maxSidePx) {
            sample *= 2;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = sample;
        return BitmapFactory.decodeFile(path, options);
    }

    private static int readRotation(Context context, Uri uri) {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return 0;
            }
            ExifInterface exif = new ExifInterface(in);
            switch (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL)) {
                case ExifInterface.ORIENTATION_ROTATE_90:
                    return 90;
                case ExifInterface.ORIENTATION_ROTATE_180:
                    return 180;
                case ExifInterface.ORIENTATION_ROTATE_270:
                    return 270;
                default:
                    return 0;
            }
        } catch (IOException | RuntimeException e) {
            return 0;   // orientation inconnue : on garde l'image telle quelle
        }
    }

    private static String queryDisplayName(Context context, Uri uri) {
        try (Cursor c = context.getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                String name = c.getString(0);
                if (name != null && !name.isEmpty()) {
                    return name;
                }
            }
        } catch (RuntimeException e) {
            // on utilise le nom par défaut
        }
        return "document.pdf";
    }

    // Garde lettres (y compris arabes), chiffres, point, tiret et souligné
    private static String sanitize(String name) {
        return name.replaceAll("[^\\p{L}\\p{N}._-]", "_");
    }
}