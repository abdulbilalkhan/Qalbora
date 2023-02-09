package com.meriibadat.Activity;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.snackbar.Snackbar;
import com.meriibadat.Constants.APIFields;
import com.meriibadat.Model.ModelClass;
import com.meriibadat.R;
import com.meriibadat.Services.APIClient;
import com.meriibadat.Services.ApiInterface;

import org.json.JSONException;
import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity implements View.OnClickListener {

    String receivedMobileNumber, userId;
    EditText firstNameEdt, lastNameEdt, mobileNumberEdt, emailIdEdt, areaPinCodeEdt, passwordEdt;
    Button registerBtn;
    TextView loginBtnTV;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        if (getIntent() != null) {
            receivedMobileNumber = getIntent().getStringExtra("enteredMobile");
            userId = getIntent().getStringExtra("userId");
        }


        inits();
    }

    private void inits() {

        firstNameEdt = findViewById(R.id.firstNameEdt);
        lastNameEdt = findViewById(R.id.lastNameEdt);
        mobileNumberEdt = findViewById(R.id.mobileNumberEdt);
        emailIdEdt = findViewById(R.id.emailIdEdt);
        areaPinCodeEdt = findViewById(R.id.pincodeEdt);
        passwordEdt = findViewById(R.id.passwordEdt);
        registerBtn = findViewById(R.id.registerBtn);
        loginBtnTV = findViewById(R.id.loginTV);


        if (!receivedMobileNumber.equals("") || receivedMobileNumber != null) {
            mobileNumberEdt.setText(receivedMobileNumber);
            mobileNumberEdt.setEnabled(false);
        }

        registerBtn.setOnClickListener(this);
        loginBtnTV.setOnClickListener(this);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();


    }

    @Override
    public void onClick(View view) {
        if (view == registerBtn) {
            if (firstNameEdt.getText().toString().trim().equals("")) {
                Toast.makeText(this, "Enter First Name", Toast.LENGTH_SHORT).show();
                firstNameEdt.requestFocus();
            } else if (lastNameEdt.getText().toString().trim().equals("")) {
                Toast.makeText(this, "Enter Last Name", Toast.LENGTH_SHORT).show();
                lastNameEdt.requestFocus();
            } else if (emailIdEdt.getText().toString().trim().equals("")) {
                Toast.makeText(this, "Enter email id", Toast.LENGTH_SHORT).show();
                emailIdEdt.requestFocus();
            } else if (isValidEmail(emailIdEdt.getText().toString().trim()) == false) {
                Toast.makeText(this, "Enter valid email", Toast.LENGTH_SHORT).show();
                emailIdEdt.requestFocus();
            } else if (areaPinCodeEdt.getText().toString().trim().equals("")) {
                Toast.makeText(this, "Enter your area pin code", Toast.LENGTH_SHORT).show();
                areaPinCodeEdt.requestFocus();
            } else if (passwordEdt.getText().toString().trim().equals("")) {
                Toast.makeText(this, "Enter password", Toast.LENGTH_SHORT).show();
                passwordEdt.requestFocus();
            } else {
                callRegisterProfile();
            }
        }

        if (view == loginBtnTV) {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }
    }

    private void callRegisterProfile() {

            ApiInterface apiInterface = APIClient.getClient1().create(ApiInterface.class);
           /* JSONObject jsonObject = new JSONObject();

            jsonObject.put(APIFields.USER_ID, userId);
            jsonObject.put(APIFields.FIRST_NAME, firstNameEdt.getText().toString().trim());
            jsonObject.put(APIFields.LAST_NAME, lastNameEdt.getText().toString().trim());
            jsonObject.put(APIFields.EMAIL_ID, emailIdEdt.getText().toString().trim());
            jsonObject.put(APIFields.PINCODE, areaPinCodeEdt.getText().toString().trim());
            jsonObject.put(APIFields.PASSWORD, passwordEdt.getText().toString().trim());

            Log.e("RegisterReq", jsonObject.toString());*/

            Call<ModelClass> registerProfile = apiInterface.registerUserUsingUserId(userId,firstNameEdt.getText().toString().trim(),
                    lastNameEdt.getText().toString().trim(),emailIdEdt.getText().toString().trim(),areaPinCodeEdt.getText().toString().trim(),
                    passwordEdt.getText().toString().trim());
            registerProfile.enqueue(new Callback<ModelClass>() {
                @Override
                public void onResponse(Call<ModelClass> call, Response<ModelClass> response) {
                    if (response.isSuccessful()) {
                        ModelClass registerProfileModelClass = response.body();
                        String statusMessage = registerProfileModelClass.ResponseMessage;
                        String status = registerProfileModelClass.ResponseCode;
                        Log.e("statusMessage", statusMessage);
                    if (status.equals("Success")) {
                        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(RegisterActivity.this, statusMessage, Toast.LENGTH_SHORT).show();

                    }
                    }else {
                        Log.e("Response",response.errorBody().toString());
                    }
                }

                @Override
                public void onFailure(Call<ModelClass> call, Throwable t) {
                    Log.e("error", t.toString());
                }
            });



    }


    public static boolean isValidEmail(CharSequence target) {
        return (!TextUtils.isEmpty(target) && Patterns.EMAIL_ADDRESS.matcher(target).matches());
    }
}