package com.meriibadat.Services;

import com.meriibadat.Model.ModelClass;
import com.meriibadat.Model.ProfileModel;
import com.meriibadat.Model.ProfileReponseModel;

import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.PATCH;
import retrofit2.http.POST;

public interface ApiInterface {


    @FormUrlEncoded
    @POST("auth/login")
    Call<ModelClass> login(@Field("username") String username, @Field("password") String password);


    @FormUrlEncoded
    @POST("auth/register")
    Call<ModelClass> sendOTPForRegistration(@Field("username") String username);

    @FormUrlEncoded
    @POST("auth/otp-verified")
    Call<ModelClass> verifyOTPForRegistration(@Field("username") String username, @Field("otp") String otp);

    @FormUrlEncoded
    @POST("auth/profile")
    Call<ModelClass> registerUserUsingUserId(@Field("user_id") String userId, @Field("first_name") String first_name, @Field("last_name") String last_name, @Field("email") String email, @Field("pincode") String pincode, @Field("password") String password);

    @FormUrlEncoded
    @POST("masjid/namaz-timing")
    Call<ModelClass> getNamazTimeByMasjidId(@Field("masjid_id") String masjid_id);

    @FormUrlEncoded
    @POST("masjid/ramzan-timing")
    Call<ModelClass> getRamzanTimeByMasjidId(@Field("masjid_id") String masjid_id);

    @FormUrlEncoded
    @POST("profile")
    Call<ProfileReponseModel> getProfileData(@Field("user_id") String user_id);

    @FormUrlEncoded
    @POST("search")
    Call<ModelClass> getMasjidListByPinCode(@Field("pincode") String pincode);

    @FormUrlEncoded
    @PATCH("profile/update")
    Call<ModelClass> updateMasjidInProfileData(@Field("user_id") String user_id, @Field("masjid_id") String masjid_id);

}
