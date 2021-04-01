package com.meriibadat.Model;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;

public class DataClass {
    @SerializedName("token")
    String token;
    @SerializedName("timing")
    ArrayList<Timing> timing;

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
}
