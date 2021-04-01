package com.meriibadat.Model;

import com.google.gson.annotations.SerializedName;

public class Timing {
    @SerializedName("end_at")
    private String endAt;
    @SerializedName("updated_at")
    private String updatedAt;
    @SerializedName("jamaat_at")
    private String jamaatAt;
    @SerializedName("azaan_at")
    private String azaanAt;
    @SerializedName("created_at")
    private String createdAt;
    @SerializedName("id")
    private int id;
    @SerializedName("type")
    private String namazName;
    @SerializedName("start_at")
    private String startAt;
    @SerializedName("masjid_id")
    private int masjidId;

    public void setEndAt(String endAt) {
        this.endAt = endAt;
    }

    public String getEndAt() {
        return endAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setJamaatAt(String jamaatAt) {
        this.jamaatAt = jamaatAt;
    }

    public String getJamaatAt() {
        return jamaatAt;
    }

    public void setAzaanAt(String azaanAt) {
        this.azaanAt = azaanAt;
    }

    public String getAzaanAt() {
        return azaanAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getNamazName() {
        return namazName;
    }

    public void setNamazName(String namazName) {
        this.namazName = namazName;
    }

    public void setStartAt(String startAt) {
        this.startAt = startAt;
    }

    public String getStartAt() {
        return startAt;
    }

    public void setMasjidId(int masjidId) {
        this.masjidId = masjidId;
    }

    public int getMasjidId() {
        return masjidId;
    }

    @Override
    public String toString() {
        return
                "Timing{" +
                        "end_at = '" + endAt + '\'' +
                        ",updated_at = '" + updatedAt + '\'' +
                        ",jamaat_at = '" + jamaatAt + '\'' +
                        ",azaan_at = '" + azaanAt + '\'' +
                        ",created_at = '" + createdAt + '\'' +
                        ",id = '" + id + '\'' +
                        ",namazName = '" + namazName + '\'' +
                        ",start_at = '" + startAt + '\'' +
                        ",masjid_id = '" + masjidId + '\'' +
                        "}";
    }
}
