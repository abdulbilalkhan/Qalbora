package com.meriibadat.Activity;

import androidx.appcompat.app.AppCompatActivity;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;

import com.meriibadat.R;

public class SplashActivity extends AppCompatActivity {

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

        appLogo = findViewById(R.id.appLogoIV);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                Intent mainIntent = new Intent(SplashActivity.this, LoginActivity.class);
//                ActivityOptions options = new ActivityOptions.makeSceneTransitionAnimation(SplashActivity.this, appLogo, "transaction");
                startActivity(mainIntent);//, options.toBundle()
                finish();
            }
        }, SPLASH_DISPLAY_LENGTH);

    }
}