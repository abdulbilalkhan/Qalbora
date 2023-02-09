package com.meriibadat.Activity.ui.namaztime;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class NamazTimeViewModel extends ViewModel {

    private MutableLiveData<String> mText;

    public NamazTimeViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is slideshow fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }
}