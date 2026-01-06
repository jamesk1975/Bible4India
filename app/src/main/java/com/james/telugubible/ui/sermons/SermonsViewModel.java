package com.james.telugubible.ui.sermons;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SermonsViewModel extends ViewModel {

    private final MutableLiveData<String> mText;

    public SermonsViewModel() {
        mText = new MutableLiveData<>();
        mText.setValue("This is Sermon fragment");
    }

    public LiveData<String> getText() {
        return mText;
    }
}