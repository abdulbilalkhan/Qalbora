package com.meriibadat.Receiver;


import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.meriibadat.Constants.NetworkUtil;

import io.reactivex.subjects.PublishSubject;


public class NetworkChangeReceiver extends BroadcastReceiver {

    private PublishSubject<Boolean> publishSubject = PublishSubject.create();

    @Override
    public void onReceive(final Context context, final Intent intent) {

        int status = NetworkUtil.getConnectivityStatusString(context);
        publishSubject.onNext(status == NetworkUtil.NETWORK_STATUS_NOT_CONNECTED);

    }

}