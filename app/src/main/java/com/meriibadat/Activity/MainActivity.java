package com.meriibadat.Activity;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.meriibadat.Adapters.NamajViewPagerAdapter;
import com.meriibadat.Constants.AppConstant;
import com.meriibadat.Constants.AppPreferences;
import com.meriibadat.Model.ModelClass;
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

public class MainActivity extends AppCompatActivity implements NamajViewPagerAdapter.openAllNamaztime, View.OnClickListener {

    TextView todaysDateTv, todaysDateArabicTv;
    ViewPager viewPagerNamaj;
    NamajViewPagerAdapter mViewPagerAdapter;
    ImageView profileIV;
    AppPreferences appPreferences;
    ArrayList<Timing> namajTimeClasses = new ArrayList<Timing>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inits();
    }

    private void inits() {
        appPreferences = new AppPreferences();
        profileIV = findViewById(R.id.profileIV);
        todaysDateTv = findViewById(R.id.todaysDateTv);
        todaysDateArabicTv = findViewById(R.id.todaysDateArabicTv);

        profileIV.setOnClickListener(this);
        getTodaysDate();
        getMasjidNamazTimeList();

        viewPagerNamaj = findViewById(R.id.viewPager);
        viewPagerNamaj.setClipToPadding(false);
        viewPagerNamaj.setPadding(50, 0, 50, 0);
        viewPagerNamaj.setPageMargin(25);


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
    }

    private void getMasjidNamazTimeList() {
        String token = appPreferences.getPreferences(MainActivity.this, AppConstant.token);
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
                    mViewPagerAdapter = new NamajViewPagerAdapter(MainActivity.this, MainActivity.this, namajTimeClasses);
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
    public void openDialog() {
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        ViewGroup viewGroup = findViewById(android.R.id.content);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.ui_namaz_all_time_dialog, viewGroup, false);
        alertDialog.setView(dialogView);

        AlertDialog dialog = alertDialog.create();
        dialog.setCancelable(false);


        dialog.show();


    }

    @Override
    public void onClick(View view) {
        if (view == profileIV) {
            Intent intent = new Intent(MainActivity.this, NamazAllTimeDetailActivity.class);
            startActivity(intent);

        }
    }
}