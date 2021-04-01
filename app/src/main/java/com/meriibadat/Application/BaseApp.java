package com.meriibadat.Application;

import android.app.Application;

import net.time4j.android.ApplicationStarter;

public class BaseApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        ApplicationStarter.initialize(this,true);
    }
}
