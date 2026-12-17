package com.coppel.rhconecta.dev.views.fragments;


import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.databinding.FragmentEnrollmentBinding;
import com.coppel.rhconecta.dev.views.activities.LoginMicrosoftActivity;

//import butterknife.BindView;
//import butterknife.ButterKnife;

/**
 * A simple {@link Fragment} subclass.
 */
public class EnrollmentFragment extends Fragment implements View.OnClickListener{

    public static final String TAG = EnrollmentFragment.class.getSimpleName();
    private LoginMicrosoftActivity parent;
    //@BindView(R.id.imgvBack)
    ImageView imgvBack;

    private FragmentEnrollmentBinding binding;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        //View view = inflater.inflate(R.layout.fragment_enrollment, container, false);
        //ButterKnife.bind(this, view);
        binding = FragmentEnrollmentBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        imgvBack = binding.imgvBack;

        parent = ((LoginMicrosoftActivity) getActivity());
        imgvBack.setOnClickListener(this);
        return view;
    }

    @Override
    public void onClick(View v) {
        if (v == imgvBack){
            parent.onBackPressed();
        }
    }
}
