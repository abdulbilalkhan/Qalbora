package com.meriibadat.Activity;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentActivity;

import android.os.Build;
import android.os.Bundle;

import com.meriibadat.Constants.AppPreferences;
import com.meriibadat.R;
import com.meriibadat.Receiver.NetworkChangeReceiver;

public class BaseActivity extends FragmentActivity {


    private String TAG = "BASE_ACTIVITY";
    private AlertDialog logOutAlertDialog = null;
    AlertDialog networkAlertDialog = null;
    private NetworkChangeReceiver networkChangeReceiver;
    AppPreferences appPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        appPreferences = new AppPreferences();


        setContentView(R.layout.activity_base);
    }

    boolean isInternetNotAvailableDialogVisible() {
        return networkAlertDialog.isShowing();
    }

    private void inits() {
        networkChangeReceiver = new NetworkChangeReceiver();

//        AlertDialog.Builder builder = null;
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            builder = new AlertDialog.Builder(this, android.R.style.Theme_Material_Light_Dialog_NoActionBar)
//        } else {
//            builder = new AlertDialog.Builder(this);
//        }
//        networkAlertDialog = builder.setTitle("Internet Not Available !!!")
//                .setMessage("Please connect and try again")
//                .setIcon(android.R.drawable.ic_dialog_alert)
//                .setCancelable(false)
//                .create();


    }
}

