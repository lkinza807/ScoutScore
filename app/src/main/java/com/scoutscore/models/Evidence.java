package com.scoutscore.models;

import com.scoutscore.utils.Constants;

public class Evidence {

    private int id;
    private int submissionId;
    private String filePath;   // chemin du fichier dans le stockage privé de l'application
    private String fileType;   // PHOTO ou DOCUMENT

    public Evidence() {
    }

    public Evidence(int submissionId, String filePath, String fileType) {
        this.submissionId = submissionId;
        this.filePath = filePath;
        this.fileType = fileType;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getSubmissionId() { return submissionId; }
    public void setSubmissionId(int submissionId) { this.submissionId = submissionId; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getFileType() { return fileType; }
    public void setFileType(String fileType) { this.fileType = fileType; }

    public boolean isPhoto() {
        return Constants.FILE_PHOTO.equals(fileType);
    }
}