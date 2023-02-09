package com.meriibadat.Model;

import com.google.gson.annotations.SerializedName;

public class MasjidModel {

    @SerializedName("id")
    String id;
    @SerializedName("name")
    String name;
    @SerializedName("address1")
    String address1;
    @SerializedName("address2")
    String address2;
    @SerializedName("city")
    String city;
    @SerializedName("state")
    String state;
    @SerializedName("pincode")
    String pincode;
    @SerializedName("latitude")
    String latitude;
    @SerializedName("longitude")
    String longitude;

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(String longitude) {
        this.longitude = longitude;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress1() {
        return address1;
    }

    public void setAddress1(String address1) {
        this.address1 = address1;
    }

    public String getAddress2() {
        return address2;
    }

    public void setAddress2(String address2) {
        this.address2 = address2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

}
