package com.meriibadat.Activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;

import com.meriibadat.Constants.AppConstant;
import com.meriibadat.Constants.AppPreferences;
import com.meriibadat.R;

public class SplashActivity extends AppCompatActivity {
    AppPreferences appPreferences;
    ImageView appLogo;
    /**
     * Duration of wait
     **/
    private final int SPLASH_DISPLAY_LENGTH = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        inits();
    }

    private void inits() {
        appPreferences = new AppPreferences();
        appLogo = findViewById(R.id.appLogoIV);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (appPreferences.getPreferences(SplashActivity.this, AppConstant.isLoggedIn).equals("1")) {
                    Intent intent = new Intent(SplashActivity.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Intent mainIntent = new Intent(SplashActivity.this, LoginActivity.class);
//                ActivityOptions options = new ActivityOptions.makeSceneTransitionAnimation(SplashActivity.this, appLogo, "transaction");
                    startActivity(mainIntent);//, options.toBundle()
                    finish();
                }
            }
        }, SPLASH_DISPLAY_LENGTH);

    }
}