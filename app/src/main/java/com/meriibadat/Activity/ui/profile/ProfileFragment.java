package com.meriibadat.Activity.ui.profile;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.meriibadat.Constants.AppConstant;
import com.meriibadat.Constants.AppPreferences;
import com.meriibadat.Model.ProfileModel;
import com.meriibadat.Model.ProfileReponseModel;
import com.meriibadat.R;
import com.meriibadat.Services.APIClient;
import com.meriibadat.Services.ApiInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class ProfileFragment extends Fragment {

    AppPreferences appPreferences;
    EditText firstNameEdt, lastNameEdt, mobileNumberEdt, emailIdEdt, areaPinCodeEdt, masjidEdt;
    private ProfileViewModel profileViewModel;
    String userId;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        profileViewModel =
                new ViewModelProvider(this).get(ProfileViewModel.class);
        View root = inflater.inflate(R.layout.fragment_profile, container, false);

        inits(root);

        return root;
    }

    private void inits(View view) {

        appPreferences = new AppPreferences();
        userId = appPreferences.getPreferences(getActivity(), AppConstant.userId);

        firstNameEdt = view.findViewById(R.id.firstNameEdt);
        lastNameEdt = view.findViewById(R.id.lastNameEdt);
        mobileNumberEdt = view.findViewById(R.id.mobileNumberEdt);
        emailIdEdt = view.findViewById(R.id.emailIdEdt);
        areaPinCodeEdt = view.findViewById(R.id.pincodeEdt);
        masjidEdt = view.findViewById(R.id.masjidEdt);

        getProfileData();

    }

    private void getProfileData() {
        ApiInterface apiInterface = APIClient.getClient1().create(ApiInterface.class);
        Log.e("userId", userId);
        Call<ProfileReponseModel> profileModelCall = apiInterface.getProfileData(userId);
        profileModelCall.enqueue(new Callback<ProfileReponseModel>() {
            @Override
            public void onResponse(Call<ProfileReponseModel> call, Response<ProfileReponseModel> response) {
                if (response.isSuccessful()) {
                    ProfileReponseModel profileViewModel = response.body();
                    Log.e("response", profileViewModel.data.getEmail());

                    AttachData(profileViewModel);
                }
            }

            @Override
            public void onFailure(Call<ProfileReponseModel> call, Throwable t) {

            }
        });
    }

    private void AttachData(ProfileReponseModel profileViewModel) {
        if (profileViewModel != null) {
            firstNameEdt.setText(profileViewModel.data.getFirstName());
            lastNameEdt.setText(profileViewModel.data.getLastName());
            mobileNumberEdt.setText(profileViewModel.data.getMobile());
            emailIdEdt.setText(profileViewModel.data.getEmail());
            masjidEdt.setText(profileViewModel.data.getMasjidModel().getName());
            areaPinCodeEdt.setText(profileViewModel.data.getMasjidModel().getPincode());
        }
    }
}