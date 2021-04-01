package com.meriibadat.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.meriibadat.Adapters.NamajViewPagerAdapter;
import com.meriibadat.Adapters.NamazAllTimeRvAdapter;
import com.meriibadat.Constants.AppConstant;
import com.meriibadat.Constants.AppPreferences;
import com.meriibadat.Model.ModelClass;
import com.meriibadat.Model.Timing;
import com.meriibadat.R;
import com.meriibadat.Services.APIClient;
import com.meriibadat.Services.ApiInterface;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NamazAllTimeDetailActivity extends AppCompatActivity implements View.OnClickListener {

    TextView backButton;
    RecyclerView namazTimeRv;
    NamazAllTimeRvAdapter adapter;
    AppPreferences appPreferences;
    ArrayList<Timing> namajTimeClasses = new ArrayList<Timing>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_namaz_all_time_detail);

        inits();
    }

    private void inits() {

        appPreferences = new AppPreferences();

        backButton = findViewById(R.id.backbtn);
        namazTimeRv = findViewById(R.id.namazTimeRv);
        namazTimeRv.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));

        backButton.setOnClickListener(this);

        getNamajTimeAll();

    }

    private void getNamajTimeAll() {
            String token = appPreferences.getPreferences(NamazAllTimeDetailActivity.this, AppConstant.token);
            ApiInterface apiInterface = APIClient.getClientWithOkHttp(this, token).create(ApiInterface.class);

            Call<ModelClass> getNamazTimeByMasjidAPI = apiInterface.getNamazTimeByMasjidId("14");
            Log.e("RequestParam", getNamazTimeByMasjidAPI.request().url().toString());
            getNamazTimeByMasjidAPI.enqueue(new Callback<ModelClass>() {
                @Override
                public void onResponse(Call<ModelClass> call, Response<ModelClass> response) {
                    ModelClass namajModelClass = response.body();

                    namajTimeClasses = namajModelClass.data.getTiming();
                    Log.e("Response", namajModelClass.data.getTiming().toString());
                    if (namajModelClass != null || !namajModelClass.data.getTiming().isEmpty()) {

                        adapter = new NamazAllTimeRvAdapter(NamazAllTimeDetailActivity.this, namajTimeClasses);
                        namazTimeRv.setAdapter(adapter);
                        adapter.notifyDataSetChanged();
                    }
                }

                @Override
                public void onFailure(Call<ModelClass> call, Throwable t) {
                    Log.e("Errorrr", t.getMessage().toString());
                }
            });


    }

    @Override
    public void onClick(View view) {
        if (view == backButton) {
            onBackPressed();
        }
    }
}