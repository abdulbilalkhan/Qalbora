package com.meriibadat.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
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

import com.google.android.material.snackbar.Snackbar;
import com.meriibadat.Constants.AppConstant;
import com.meriibadat.Constants.AppPreferences;
import com.meriibadat.Model.ModelClass;
import com.meriibadat.R;
import com.meriibadat.Services.APIClient;
import com.meriibadat.Services.ApiInterface;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity implements View.OnClickListener {

    EditText mobileNumberEdt, passwordEdt;
    Button loginBtn;
    TextView registerBtn, forgetPassword;
    AppPreferences appPreferences;
    AlertDialog dialog;
    String otpSentStr = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        inits();
    }

    private void inits() {

        appPreferences = new AppPreferences();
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
//                sendAndRequestResponse();
                callLoginAPI();
            }
        } else if (view == registerBtn) {
            openDialogFor(view, "register");

        }

    }

    private void callLoginAPI() {
//        try {

        ApiInterface apiInterface = APIClient.getClient1().create(ApiInterface.class);

        String username = mobileNumberEdt.getText().toString();
        String passw = passwordEdt.getText().toString();
        Call<ModelClass> loginAPI = apiInterface.login(username, passw);

        loginAPI.enqueue(new Callback<ModelClass>() {
            @Override
            public void onResponse(Call<ModelClass> call, Response<ModelClass> response) {

                ModelClass loginModelClass = response.body();
                String statusMessage = loginModelClass.ResponseMessage;
                String status = loginModelClass.ResponseCode;
                if (status.equals("Success")) {
                    if ((response.body().data.getFirstName() == null || response.body().data.getFirstName().equals("")) || (response.body().data.getLastName() == null || response.body().data.getLastName().equals(""))) {
                        String userId = loginModelClass.data.getUser_id();
                        Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                        intent.putExtra("enteredMobile", mobileNumberEdt.getText().toString());
                        intent.putExtra("userId", userId);
                        startActivity(intent);
                    } else {

                        appPreferences.setPreferences(LoginActivity.this, AppConstant.isLoggedIn, "1");
                        appPreferences.setPreferences(LoginActivity.this, AppConstant.userId, loginModelClass.data.getUser_id());
                        appPreferences.setPreferences(LoginActivity.this, AppConstant.token, loginModelClass.data.getToken());
                        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                        startActivity(intent);
                        finish();

                    }
                } else {
                    Snackbar.make(loginBtn, statusMessage, Snackbar.LENGTH_SHORT).show();
                }

            }

            @Override
            public void onFailure(Call<ModelClass> call, Throwable t) {
                Log.e("error", t.toString());
            }
        });

//        } catch (Exception e) {
//        }
    }

    private void openDialogFor(View view, String regFor) {

        AlertDialog.Builder alertDialog = new AlertDialog.Builder(this);
        ViewGroup viewGroup = findViewById(android.R.id.content);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.ui_register_forgot_dialog, viewGroup, false);
        alertDialog.setView(dialogView);

        dialog = alertDialog.create();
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
                        ApiInterface apiInterface = APIClient.getClient1().create(ApiInterface.class);

                        Call<ModelClass> sendOTP = apiInterface.sendOTPForRegistration(newMobileEdt.getText().toString().trim());
                        sendOTP.enqueue(new Callback<ModelClass>() {
                            @Override
                            public void onResponse(Call<ModelClass> call, Response<ModelClass> response) {
                                ModelClass sendOtpModelClass = response.body();

                                String statusMessage = sendOtpModelClass.ResponseMessage;
                                Log.e("statusMessage", statusMessage);
                                String status = sendOtpModelClass.ResponseCode;
                                if (status.equals("Success")) {
                                    otpSentStr = statusMessage.substring(statusMessage.length() - 5, statusMessage.length());
                                    Log.e("OTPReceived", statusMessage + " /  " + otpSentStr);
                                    otpTitle.setVisibility(View.VISIBLE);
                                    otpEdt.setVisibility(View.VISIBLE);
                                    otpFunctionalBtn.setText(getResources().getString(R.string.verify_otp));
                                    otpEdt.setText(otpSentStr.trim());
                                } else {
                                    Toast.makeText(dialog.getContext(), statusMessage, Toast.LENGTH_SHORT).show();
//                                    Snackbar.make(loginBtn, statusMessage, Snackbar.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<ModelClass> call, Throwable t) {
                                Log.e("error", t.toString());
                            }
                        });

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
                        ApiInterface apiInterface = APIClient.getClient1().create(ApiInterface.class);

                        Call<ModelClass> verifyOTP = apiInterface.verifyOTPForRegistration(newMobileEdt.getText().toString().trim(), otpEdt.getText().toString());
                        Log.e("ReqNody", verifyOTP.request().body().toString());
                        Log.e("ReqUrl", verifyOTP.request().url().toString());
                        verifyOTP.enqueue(new Callback<ModelClass>() {
                            @Override
                            public void onResponse(Call<ModelClass> call, Response<ModelClass> response) {
                                ModelClass verifyOtpModelClass = response.body();
                                String statusMessage = verifyOtpModelClass.ResponseMessage;
                                String status = verifyOtpModelClass.ResponseCode;
                                Log.e("statusMessage", statusMessage);
                                if (status.equals("Success")) {
                                    String userId = verifyOtpModelClass.data.getUser_id();
                                    Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                                    intent.putExtra("enteredMobile", newMobileEdt.getText().toString().trim());
                                    intent.putExtra("userId", userId);
                                    startActivity(intent);
                                } else {
                                    Toast.makeText(dialog.getContext(), statusMessage, Toast.LENGTH_SHORT).show();
//                                    Snackbar.make(loginBtn, statusMessage, Snackbar.LENGTH_SHORT).show();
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
        });

        cancelDialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
            }
        });

        if (!isFinishing()) {

            dialog.show();

        }

    }

}