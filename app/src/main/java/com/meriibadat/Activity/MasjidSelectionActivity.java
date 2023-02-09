package com.meriibadat.Activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;

import com.meriibadat.Adapters.MasjidListAdapter;
import com.meriibadat.Constants.AppConstant;
import com.meriibadat.Constants.AppPreferences;
import com.meriibadat.Model.MasjidModel;
import com.meriibadat.Model.ModelClass;
import com.meriibadat.R;
import com.meriibadat.Services.APIClient;
import com.meriibadat.Services.ApiInterface;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MasjidSelectionActivity extends AppCompatActivity implements MasjidListAdapter.SelectMasjid {

    EditText searchView;
    RecyclerView masjidRecyclerView;
    MasjidListAdapter adapter;
    ArrayList<MasjidModel> masjidList = new ArrayList<MasjidModel>();
    AppPreferences appPreferences;
    String selectedPincode, userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_masjid_selection);
        if (getIntent() != null) {
            selectedPincode = getIntent().getStringExtra("pincode");

        }
        inits();
    }

    private void inits() {
        appPreferences = new AppPreferences();
        userId = appPreferences.getPreferences(MasjidSelectionActivity.this, AppConstant.userId);

        searchView =findViewById(R.id.searchMajid);
        masjidRecyclerView = findViewById(R.id.masjidRecyclerView);
        masjidRecyclerView.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        if (selectedPincode != null || !selectedPincode.equals("")) {
            getMasjidListByPinCode();
        } else {
            Toast.makeText(this, "Pincode error ask admin to fix", Toast.LENGTH_SHORT).show();
        }


        searchView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence s, int iq, int i1, int i2) {
                final String query = s.toString().toLowerCase().trim();
                final ArrayList<MasjidModel> filteredList = new ArrayList<>();

                for (int i = 0; i < masjidList.size(); i++) {

                    final String text = masjidList.get(i).getName().toLowerCase();
                    if (text.contains(query)) {
                        filteredList.add(masjidList.get(i));
                    }
                }

                adapter = new MasjidListAdapter(MasjidSelectionActivity.this, filteredList);
                masjidRecyclerView.setAdapter(adapter);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    private void getMasjidListByPinCode() {

        String token = appPreferences.getPreferences(MasjidSelectionActivity.this, AppConstant.token);
        ApiInterface apiInterface = APIClient.getClientWithOkHttp(this, token).create(ApiInterface.class);
        Call<ModelClass> getMasjidByPincodeAPI = apiInterface.getMasjidListByPinCode(selectedPincode);
        getMasjidByPincodeAPI.enqueue(new Callback<ModelClass>() {
            @Override
            public void onResponse(Call<ModelClass> call, Response<ModelClass> response) {
                if (response.isSuccessful()) {
                    ModelClass reponseModelClassses = response.body();

                    masjidList = reponseModelClassses.data.getMasjidlist();
                    Log.e("Response", reponseModelClassses.data.getMasjidlist().toString());
                    if (reponseModelClassses != null || !reponseModelClassses.data.getMasjidlist().isEmpty()) {

                        adapter = new MasjidListAdapter(MasjidSelectionActivity.this, masjidList);
                        masjidRecyclerView.setAdapter(adapter);
                        adapter.notifyDataSetChanged();
                    }

                } else {
                    Toast.makeText(MasjidSelectionActivity.this, "Something went wrong", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ModelClass> call, Throwable t) {
                Log.e("Error", t.toString());
            }
        });
    }

    private void filter(String text) {
        ArrayList<MasjidModel> newList = new ArrayList<>();
        for (MasjidModel item : masjidList) {
            if (item.getName().contains(text)){
                newList.add(item);
            }
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void updateMasjidIdInprofile(String masjidId) {
        {
            String token = appPreferences.getPreferences(MasjidSelectionActivity.this, AppConstant.token);
            ApiInterface apiInterface = APIClient.getClientWithOkHttp(this, token).create(ApiInterface.class);
            Call<ModelClass> updateMasjidIdInProfile = apiInterface.updateMasjidInProfileData(userId, masjidId);
            updateMasjidIdInProfile.enqueue(new Callback<ModelClass>() {
                @Override
                public void onResponse(Call<ModelClass> call, Response<ModelClass> response) {
                    if (response.isSuccessful()) {
                        Log.e("SuccessRes", response.body().ResponseMessage);
                        Intent intent = new Intent(MasjidSelectionActivity.this, HomeActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Log.e("FailureRes", response.body().ResponseMessage);
                    }
                }

                @Override
                public void onFailure(Call<ModelClass> call, Throwable t) {
                    Log.e("error", t.toString());
                }
            });
        }
    }
}