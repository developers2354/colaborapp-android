package com.coppel.rhconecta.dev.views.dialogs;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import android.util.Log;

import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieDrawable;
import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.databinding.DialogFragmentLoaderBinding;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class DialogFragmentLoader extends DialogFragment {

    public static final String TAG = DialogFragmentLoader.class.getSimpleName();
    private DialogFragmentLoaderBinding binding;
    //@BindView(R.id.lavLoader)
    LottieAnimationView lavLoader;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_TITLE, R.style.FullScreen);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogFragmentLoaderBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        //ButterKnife.bind(this, view);
        lavLoader = binding.lavLoader;
        setCancelable(false);
        if (getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawableResource(R.color.colorBackgroundDialogs);
        }
        lavLoader.setAnimation(R.raw.loader);
        lavLoader.setRepeatCount(LottieDrawable.INFINITE);
        lavLoader.setRepeatMode(LottieDrawable.RESTART);
        lavLoader.playAnimation();
        return view;
    }

    public void close() {
        try {
            dismissAllowingStateLoss();
        } catch (Exception e) {
            Log.e(TAG, "Error closing dialog");
        }
    }
}
