package com.meriibadat.Services;

import com.meriibadat.Model.ModelClass;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface ApiInterface {


    @FormUrlEncoded
    @POST("auth/login")
    Call<ModelClass> login(@Field("username") String username, @Field("password") String password);

    @FormUrlEncoded
    @POST("masjid_namaz_timing")
    Call<ModelClass> getNamazTimeByMasjidId( @Field("mid") String mid);

    @FormUrlEncoded
    @POST("masjid_ramzan_timing")
    Call<ModelClass> getRamzanTimeByMasjidId( @Field("mid") String mid);

}
