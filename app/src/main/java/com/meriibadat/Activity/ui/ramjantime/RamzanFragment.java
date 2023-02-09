package com.meriibadat.Activity.ui.ramjantime;

import androidx.lifecycle.ViewModelProvider;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.meriibadat.Adapters.NamazAllTimeRvAdapter;
import com.meriibadat.Adapters.RamzanTimeRvAdapter;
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

public class RamzanFragment extends Fragment {

    private RamzanViewModel mViewModel;
    RecyclerView ramzanTimeRv;
    RamzanTimeRvAdapter adapter;
    AppPreferences appPreferences;
    ArrayList<Timing> namajTimeClasses = new ArrayList<Timing>();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.ramzan_fragment, container, false);

        inits(root);

        return root;
    }

    private void inits(View view) {
        appPreferences = new AppPreferences();

        ramzanTimeRv = view.findViewById(R.id.ramzanTimeRv);
        ramzanTimeRv.setLayoutManager(new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL, false));


        getRamjanTimeListAll();
    }

    private void getRamjanTimeListAll() {
        String token = appPreferences.getPreferences(getActivity(), AppConstant.token);
        ApiInterface apiInterface = APIClient.getClientWithOkHttp(getActivity(), token).create(ApiInterface.class);

        Call<ModelClass> getRamzanTimeByMasjidAPI = apiInterface.getRamzanTimeByMasjidId("14");
        Log.e("RequestParam", getRamzanTimeByMasjidAPI.request().url().toString());
        getRamzanTimeByMasjidAPI.enqueue(new Callback<ModelClass>() {
            @Override
            public void onResponse(Call<ModelClass> call, Response<ModelClass> response) {
                ModelClass namajModelClass = response.body();

                namajTimeClasses = namajModelClass.data.getTiming();
                Log.e("Response", namajModelClass.data.getTiming().toString());
                if (namajModelClass != null || !namajModelClass.data.getTiming().isEmpty()) {

                    adapter = new RamzanTimeRvAdapter(getActivity(), namajTimeClasses);
                    ramzanTimeRv.setAdapter(adapter);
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
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
//        mViewModel = new ViewModelProvider(this).get(RamzanViewModel.class);
        // TODO: Use the ViewModel
    }

}