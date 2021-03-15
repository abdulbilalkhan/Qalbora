package com.meriibadat.Activity;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.EditText;

import com.meriibadat.R;

public class RegisterActivity extends AppCompatActivity {

    String receivedMobileNumber;
    EditText mobileNumberEdt;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        if (getIntent() != null) {
            receivedMobileNumber = getIntent().getStringExtra("enteredMobile");
        }

        inits();
    }

    private void inits() {

        mobileNumberEdt = findViewById(R.id.mobileNumberEdt);

        if (!receivedMobileNumber.equals("") || receivedMobileNumber != null) {
            mobileNumberEdt.setText(receivedMobileNumber);
            mobileNumberEdt.setEnabled(false);
        }

    }
}