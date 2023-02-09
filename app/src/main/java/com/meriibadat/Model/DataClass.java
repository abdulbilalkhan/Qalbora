package com.meriibadat.Model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

public class DataClass {
    @SerializedName("token")
    String token;
    @SerializedName("user_id")
    String user_id;
    @SerializedName("first_name")
    private String firstName;
    @SerializedName("last_name")
    private String lastName;
    @SerializedName("timing")
    ArrayList<Timing> timing;
    @SerializedName("masjid")
    ArrayList<MasjidModel> masjidlist;


//    public DataClass(String token) {
//        this.token = token;
//    }


    public ArrayList<Timing> getTiming() {
        return timing;
    }

    public void setTiming(ArrayList<Timing> timing) {
        this.timing = timing;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public ArrayList<MasjidModel> getMasjidlist() {
        return masjidlist;
    }

    public void setMasjidlist(ArrayList<MasjidModel> masjidlist) {
        this.masjidlist = masjidlist;
    }
}
