package com.meriibadat.Activity.ui.namaztime;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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


public class NamazTimeFragment extends Fragment implements View.OnClickListener {

    TextView backButton,currentMasjidNameTv,currentMasjidAddressTv,currentMasjidPincodeTv;
    RecyclerView namazTimeRv;
    NamazAllTimeRvAdapter adapter;
    AppPreferences appPreferences;
    ArrayList<Timing> namajTimeClasses = new ArrayList<Timing>();
    private NamazTimeViewModel namazTimeViewModel;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
//        namazTimeViewModel =
//                new ViewModelProvider(this).get(NamazTimeViewModel.class);
        View root = inflater.inflate(R.layout.fragment_namaz_time, container, false);
//        final TextView textView = root.findViewById(R.id.text_slideshow);
//        namazTimeViewModel.getText().observe(getViewLifecycleOwner(), new Observer<String>() {
//            @Override
//            public void onChanged(@Nullable String s) {
//                textView.setText(s);
//            }
//        }
        inits(root);

        return root;
    }

    private void inits(View view) {
        appPreferences = new AppPreferences();

        currentMasjidNameTv =view.findViewById(R.id.currentMasjidNameTv);
        currentMasjidAddressTv =view.findViewById(R.id.currentMasjidAddressTv);
        currentMasjidPincodeTv =view.findViewById(R.id.currentMasjidPinCodeTv);

        namazTimeRv = view.findViewById(R.id.namazTimeRv);
        namazTimeRv.setLayoutManager(new LinearLayoutManager(getActivity(), RecyclerView.VERTICAL, false));


        getNamajTimeAll();
    }

    private void getNamajTimeAll() {


        currentMasjidNameTv.setText(appPreferences.getPreferences(getActivity(),AppConstant.MasjidName));
        currentMasjidAddressTv.setText(appPreferences.getPreferences(getActivity(),AppConstant.MasjidAddress));
        currentMasjidPincodeTv.setText(appPreferences.getPreferences(getActivity(),AppConstant.MasjidPinCode));
        String token = appPreferences.getPreferences(getActivity(), AppConstant.token);
        ApiInterface apiInterface = APIClient.getClientWithOkHttp(getActivity(), token).create(ApiInterface.class);

        Call<ModelClass> getNamazTimeByMasjidAPI = apiInterface.getNamazTimeByMasjidId("14");
        Log.e("RequestParam", getNamazTimeByMasjidAPI.request().url().toString());
        getNamazTimeByMasjidAPI.enqueue(new Callback<ModelClass>() {
            @Override
            public void onResponse(Call<ModelClass> call, Response<ModelClass> response) {
                ModelClass namajModelClass = response.body();

                namajTimeClasses = namajModelClass.data.getTiming();
                Log.e("Response", namajModelClass.data.getTiming().toString());
                if (namajModelClass != null || !namajModelClass.data.getTiming().isEmpty()) {

                    adapter = new NamazAllTimeRvAdapter(getActivity(), namajTimeClasses);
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

    }
}