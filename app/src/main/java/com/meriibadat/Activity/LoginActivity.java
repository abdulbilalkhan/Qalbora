package com.meriibadat.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.snackbar.Snackbar;
import com.meriibadat.R;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener {

    EditText mobileNumberEdt, passwordEdt;
    Button loginBtn;
    TextView registerBtn, forgetPassword;

    private RequestQueue mRequestQueue;
    private StringRequest mStringRequest;

    String BaseUrl = "http://localhost:8080/fetchUser";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        inits();
    }

    private void inits() {

        mobileNumberEdt = findViewById(R.id.mobileNumberEdt);
        passwordEdt = findViewById(R.id.passwordEdt);
        forgetPassword = findViewById(R.id.forgotPasswordTV);
        loginBtn = findViewById(R.id.loginBtn);
        registerBtn = findViewById(R.id.registerHereTV);

        loginBtn.setOnClickListener(this);
        registerBtn.setOnClickListener(this);

    }

    @Override
    public void onClick(View view) {

        if (view == loginBtn) {
            if (mobileNumberEdt.getText().toString().trim().equals("")) {
//                Toast.makeText(this, "Please enter mobile number", Toast.LENGTH_SHORT).show();
                Snackbar.make(loginBtn, "Please enter mobile number", Snackbar.LENGTH_SHORT).show();
                mobileNumberEdt.requestFocus();
            } else if (mobileNumberEdt.getText().toString().trim().length() != 10) {
                Snackbar.make(loginBtn, "Please enter valid mobile number", Snackbar.LENGTH_SHORT).show();
                mobileNumberEdt.requestFocus();
            } else if (passwordEdt.getText().toString().trim().equals("")) {
                Snackbar.make(loginBtn, "Please enter password", Snackbar.LENGTH_SHORT).show();
                passwordEdt.requestFocus();
            } else {
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
//                sendAndRequestResponse();
            }
        } else if (view == registerBtn) {
            openDialogFor(view, "register");

        }

    }

    private void openDialogFor(View view, String regFor) {

        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        ViewGroup viewGroup = findViewById(android.R.id.content);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.ui_register_forgot_dialog, viewGroup, false);
        alertDialog.setView(dialogView);

        AlertDialog dialog = alertDialog.create();
        dialog.setCancelable(false);

        TextView otpTitle;
        EditText newMobileEdt, otpEdt;
        Button otpFunctionalBtn;
        ImageView cancelDialog;

        cancelDialog = dialogView.findViewById(R.id.closeDialogIV);
        otpTitle = dialogView.findViewById(R.id.otpTitle);
        newMobileEdt = dialogView.findViewById(R.id.registerMobileNumberEdt);
        otpEdt = dialogView.findViewById(R.id.otpEdt);
        otpFunctionalBtn = dialogView.findViewById(R.id.otpBtn);
        otpTitle.setVisibility(View.GONE);
        otpEdt.setVisibility(View.GONE);
        otpFunctionalBtn.setText(getResources().getString(R.string.send_otp));

        otpFunctionalBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (otpFunctionalBtn.getText().toString().equals(getResources().getString(R.string.send_otp))) {
                    if (newMobileEdt.getText().toString().trim().equals("")) {
                        Toast.makeText(dialogView.getContext(), "Enter mobile number", Toast.LENGTH_SHORT).show();
                        newMobileEdt.requestFocus();
                    } else if (newMobileEdt.getText().toString().trim().length() != 10) {
                        Toast.makeText(dialogView.getContext(), "Enter valid mobile number", Toast.LENGTH_SHORT).show();
                        newMobileEdt.requestFocus();
                    } else {
                        otpTitle.setVisibility(View.VISIBLE);
                        otpEdt.setVisibility(View.VISIBLE);
                        otpFunctionalBtn.setText(getResources().getString(R.string.verify_otp));
                    }

                } else {
                    if (newMobileEdt.getText().toString().trim().equals("")) {
                        Toast.makeText(dialogView.getContext(), "Enter mobile number", Toast.LENGTH_SHORT).show();
                        newMobileEdt.requestFocus();
                    } else if (newMobileEdt.getText().toString().trim().length() != 10) {
                        Toast.makeText(dialogView.getContext(), "Enter valid mobile number", Toast.LENGTH_SHORT).show();
                        newMobileEdt.requestFocus();
                    } else if (otpEdt.getText().toString().trim().equals("")) {
                        Toast.makeText(dialogView.getContext(), "Enter OTP", Toast.LENGTH_SHORT).show();
                        otpEdt.requestFocus();
                    } else {
                        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                        intent.putExtra("enteredMobile", newMobileEdt.getText().toString().trim());
                        startActivity(intent);
                    }
                }
            }
        });

        cancelDialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });


        dialog.show();

    }

/*
    private void sendAndRequestResponse() {

        //RequestQueue initialized
        mRequestQueue = Volley.newRequestQueue(this);

        //String Request initialized
        mStringRequest = new StringRequest(Request.Method.GET, BaseUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {

                Toast.makeText(getApplicationContext(), "Response :" + response.toString(), Toast.LENGTH_LONG).show();//display the response on screen

            }
        }, new Response.ErrorListener() {

            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(LoginActivity.this, "" + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        mRequestQueue.add(mStringRequest);
    }
*/


}