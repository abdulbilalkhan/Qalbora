package com.meriibadat.Model;

import com.google.gson.annotations.SerializedName;

public class ProfileReponseModel {


    @SerializedName("status")
    public String ResponseCode;
    @SerializedName("message")
    public String ResponseMessage;
    @SerializedName("data")
    public ProfileModel data;

    public String getResponseCode() {
        return ResponseCode;
    }

    public void setResponseCode(String responseCode) {
        ResponseCode = responseCode;
    }

    public String getResponseMessage() {
        return ResponseMessage;
    }

    public void setResponseMessage(String responseMessage) {
        ResponseMessage = responseMessage;
    }

    public ProfileModel getData() {
        return data;
    }

    public void setData(ProfileModel data) {
        this.data = data;
    }
}
