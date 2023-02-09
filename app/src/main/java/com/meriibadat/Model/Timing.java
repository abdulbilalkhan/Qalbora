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

    @SerializedName("day")
    private String day;

    @SerializedName("ramzan_date")
    private String ramzan_date;

    @SerializedName("sehri_end_at")
    private String sehri_end_at;
    @SerializedName("iftar_start_at")
    private String iftar_start_at;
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

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public String getSehri_end_at() {
        return sehri_end_at;
    }

    public void setSehri_end_at(String sehri_end_at) {
        this.sehri_end_at = sehri_end_at;
    }

    public String getRamzan_date() {
        return ramzan_date;
    }

    public void setRamzan_date(String ramzan_date) {
        this.ramzan_date = ramzan_date;
    }

    public String getIftar_start_at() {
        return iftar_start_at;
    }

    public void setIftar_start_at(String iftar_start_at) {
        this.iftar_start_at = iftar_start_at;
    }
}
