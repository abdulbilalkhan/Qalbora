package com.meriibadat.Model;

import com.google.gson.annotations.SerializedName;

public class ModelClass {

    @SerializedName("username")
    public String UserName;
    @SerializedName("password")
    public String Password;
    @SerializedName("status")
    public String ResponseCode;
    @SerializedName("message")
    public String ResponseMessage;
    @SerializedName("data")
    public DataClass data;

    public ModelClass(String username, String password) {
        this.UserName = username;
        this.Password = password;
    }

    public ModelClass(String responseCode, String responseMessage, DataClass data) {
        ResponseCode = responseCode;
        ResponseMessage = responseMessage;
        this.data = data;
    }

    public String getUserName() {
        return UserName;
    }

    public void setUserName(String userName) {
        UserName = userName;
    }

    public String getPassword() {
        return Password;
    }

    public void setPassword(String password) {
        Password = password;
    }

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

    public DataClass getData() {
        return data;
    }

    public void setData(DataClass data) {
        this.data = data;
    }
}
