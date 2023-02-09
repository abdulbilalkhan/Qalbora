package com.meriibadat.Activity.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager.widget.ViewPager;

import com.meriibadat.Activity.MainActivity;
import com.meriibadat.Activity.MasjidSelectionActivity;
import com.meriibadat.Activity.NamazAllTimeDetailActivity;
import com.meriibadat.Adapters.NamajViewPagerAdapter;
import com.meriibadat.Constants.AppConstant;
import com.meriibadat.Constants.AppPreferences;
import com.meriibadat.Model.ModelClass;
import com.meriibadat.Model.ProfileReponseModel;
import com.meriibadat.Model.Timing;
import com.meriibadat.R;
import com.meriibadat.Services.APIClient;
import com.meriibadat.Services.ApiInterface;

import net.time4j.SystemClock;
import net.time4j.calendar.HijriCalendar;
import net.time4j.calendar.HijriMonth;
import net.time4j.engine.StartOfDay;
import net.time4j.format.expert.ChronoFormatter;
import net.time4j.format.expert.PatternType;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class HomeFragment extends Fragment implements NamajViewPagerAdapter.openAllNamaztime, View.OnClickListener {
    TextView todaysDateTv, todaysDateArabicTv;
    ViewPager viewPagerNamaj;
    NamajViewPagerAdapter mViewPagerAdapter;
    ImageView profileIV;
    AppPreferences appPreferences;
    ArrayList<Timing> namajTimeClasses = new ArrayList<Timing>();
    private HomeViewModel homeViewModel;
    String userId;
    AlertDialog dialog;

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        homeViewModel =
                new ViewModelProvider(this).get(HomeViewModel.class);
        View root = inflater.inflate(R.layout.fragment_home, container, false);

        appPreferences = new AppPreferences();
        userId = appPreferences.getPreferences(getActivity(), AppConstant.userId);

        getProfile();
        inits(root);

      /*  final TextView todaysDateTv = root.findViewById(R.id.todaysDateTv);
        homeViewModel.getText().observe(getViewLifecycleOwner(), new Observer<String>() {
            @Override
            public void onChanged(@Nullable String s) {
                todaysDateTv.setText(s);
            }
        });*/
        return root;
    }

    private void inits(View view) {
        profileIV = view.findViewById(R.id.profileIV);
        todaysDateTv = view.findViewById(R.id.todaysDateTv);
        todaysDateArabicTv = view.findViewById(R.id.todaysDateArabicTv);

        profileIV.setOnClickListener(this);
        getTodaysDate();
        getMasjidNamazTimeList();

        viewPagerNamaj = view.findViewById(R.id.viewPager);
        viewPagerNamaj.setClipToPadding(false);
        viewPagerNamaj.setPadding(50, 0, 50, 0);
        viewPagerNamaj.setPageMargin(25);


    }

    public void getProfile() {
        ApiInterface apiInterface = APIClient.getClient1().create(ApiInterface.class);
        Log.e("userId", userId);
        Call<ProfileReponseModel> profileModelCall = apiInterface.getProfileData(userId);
        profileModelCall.enqueue(new Callback<ProfileReponseModel>() {
            @Override
            public void onResponse(Call<ProfileReponseModel> call, Response<ProfileReponseModel> response) {
                if (response.isSuccessful()) {
                    ProfileReponseModel profileViewModel = response.body();

                    if (profileViewModel.data.getMasjidId() == null || profileViewModel.data.getMasjidId().equals("")) {
                        String selectedPinCode = profileViewModel.data.getPincode();
                        Intent intent = new Intent(getActivity(), MasjidSelectionActivity.class);
                        intent.putExtra("pincode", selectedPinCode);
                        startActivity(intent);
                        getActivity().finish();
                    } else {
                        appPreferences.setPreferences(getActivity(), AppConstant.MasjidName, profileViewModel.data.getMasjidModel().getName());
                        appPreferences.setPreferences(getActivity(), AppConstant.MasjidAddress, profileViewModel.data.getMasjidModel().getAddress1() + " " + profileViewModel.data.getMasjidModel().getAddress2() + " " + profileViewModel.data.getMasjidModel().getCity() + " " + profileViewModel.data.getMasjidModel().getState());
                        appPreferences.setPreferences(getActivity(), AppConstant.MasjidPinCode, profileViewModel.data.getPincode());
                    }

                }
            }

            @Override
            public void onFailure(Call<ProfileReponseModel> call, Throwable t) {

            }
        });
    }

    private void showMasjidSelectionDialog() {
    /*    AlertDialog.Builder alertDialog = new AlertDialog.Builder(getActivity());
        ViewGroup viewGroup = getActivity().findViewById(android.R.id.content);
        View dialogView = LayoutInflater.from(getActivity()).inflate(R.layout.ui_masjid_selection_dialog, viewGroup, false);
        alertDialog.setView(dialogView);

        dialog = alertDialog.create();
        dialog.setCancelable(false);*/
    }

    public void getTodaysDate() {
        Calendar rightNow = Calendar.getInstance();
        Date c = Calendar.getInstance().getTime();
        SimpleDateFormat df = new SimpleDateFormat("dd-MMM-yyyy", Locale.getDefault());
        String formattedDate = df.format(c);
        todaysDateTv.setText(formattedDate);

        HijriCalendar todayHijri =
                SystemClock.inLocalView().now(
                        HijriCalendar.family(),
                        HijriCalendar.VARIANT_UMALQURA,
                        StartOfDay.EVENING
                ).toDate();

// standard localizable format (support for 46 languages)
        ChronoFormatter<HijriCalendar> hijriFormat =
                ChronoFormatter.setUp(HijriCalendar.class, new Locale("ar"))
                        .addPattern("d-MMMM-yyyy", PatternType.CLDR).build();
        String hijriView = hijriFormat.format(todayHijri);
//        System.out.println("Hijri: " + hijriView); // Hijri: ٢-ذو الحجة-١٤٣٦
//        System.out.println("ISO: " + todayHijri.transform(PlainDate.class)); // ISO: 2015-09-15

// custom format with following month names:
        Map<HijriMonth, String> monthNames = new HashMap<>();
        monthNames.put(HijriMonth.MUHARRAM, "Muharram");
        monthNames.put(HijriMonth.SAFAR, "Safar");
        monthNames.put(HijriMonth.RABI_I, "Rabi al-Awwal");
        monthNames.put(HijriMonth.RABI_II, "Rabi al-Akhir");
        monthNames.put(HijriMonth.JUMADA_I, "Jamadi al-Awwal");
        monthNames.put(HijriMonth.JUMADA_II, "Jamadi al-Akhir");
        monthNames.put(HijriMonth.RAJAB, "Rajab");
        monthNames.put(HijriMonth.SHABAN, "Shabaan");
        monthNames.put(HijriMonth.RAMADAN, "Ramadhan");
        monthNames.put(HijriMonth.SHAWWAL, "Shawwal");
        monthNames.put(HijriMonth.DHU_AL_QIDAH, "Zilqad");
        monthNames.put(HijriMonth.DHU_AL_HIJJAH, "Zilhajj");
        ChronoFormatter<HijriCalendar> hijriFormat2 =
                ChronoFormatter.setUp(HijriCalendar.class, Locale.ROOT)
                        .addInteger(HijriCalendar.DAY_OF_MONTH, 1, 2).addLiteral('-')
                        .addText(HijriCalendar.MONTH_OF_YEAR, monthNames)
                        .addPattern("-yyyy", PatternType.CLDR).build();
        System.out.println(hijriFormat2.format(todayHijri)); // 2-Zilhajj-1436
        todaysDateArabicTv.setText(hijriFormat2.format(todayHijri));
//        if ()
    }

    private void getMasjidNamazTimeList() {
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
                    mViewPagerAdapter = new NamajViewPagerAdapter(getActivity(), HomeFragment.this, namajTimeClasses);
                    viewPagerNamaj.setAdapter(mViewPagerAdapter);
                    mViewPagerAdapter.notifyDataSetChanged();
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
        if (view == profileIV) {
            Intent intent = new Intent(getActivity(), NamazAllTimeDetailActivity.class);
            startActivity(intent);

        }
    }

    @Override
    public void openDialog() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(getActivity());
        ViewGroup viewGroup = getActivity().findViewById(android.R.id.content);
        View dialogView = LayoutInflater.from(getActivity()).inflate(R.layout.ui_namaz_all_time_dialog, viewGroup, false);
        alertDialog.setView(dialogView);

        AlertDialog dialog = alertDialog.create();
        dialog.setCancelable(false);


        dialog.show();


    }

}