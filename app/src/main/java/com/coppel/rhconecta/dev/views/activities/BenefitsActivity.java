package com.coppel.rhconecta.dev.views.activities;


import android.os.Bundle;
import android.view.WindowManager;

import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.BenefitsCategoriesResponse;
import com.coppel.rhconecta.dev.business.models.BenefitsRequestData;
import com.coppel.rhconecta.dev.databinding.BenefitsActivityBinding;
import com.coppel.rhconecta.dev.presentation.common.extension.IntentExtension;
import com.coppel.rhconecta.dev.views.fragments.benefits.DiscountsFragment;
import com.coppel.rhconecta.dev.views.utils.AppConstants;
import com.google.gson.Gson;

//import butterknife.BindView;
//import butterknife.ButterKnife;


/**
 * Created by flima on 18/01/2018.
 */

public class BenefitsActivity extends AppCompatActivity  {

    //@BindView(R.id.tbActionBar)
    Toolbar tbActionBar;

    private BenefitsRequestData benefitsRequestData;
    private BenefitsCategoriesResponse.Category category;

    private FragmentManager childFragmentManager;
    private FragmentTransaction fragmentTransaction;

    private BenefitsActivityBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //setContentView(R.layout.benefits_activity);
        //ButterKnife.bind(this);
        if (com.coppel.rhconecta.dev.BuildConfig.ENABLE_SECURE_FLAG) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        }
        binding = BenefitsActivityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        tbActionBar = binding.tbActionBar;

        setSupportActionBar(tbActionBar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
        }


        childFragmentManager = getSupportFragmentManager();
        fragmentTransaction = childFragmentManager.beginTransaction();

        category = IntentExtension
                .getSerializableExtra(getIntent(), AppConstants.BUNDLE_SELECTED_CATEGORY_BENEFITS, BenefitsCategoriesResponse.Category.class);
        benefitsRequestData = IntentExtension
                .getSerializableExtra(getIntent(), AppConstants.BUNDLE_SELECTED_BENEFIT_DATA, BenefitsRequestData.class);

        DiscountsFragment discountsFragment = new DiscountsFragment();
        Bundle bundle = new Bundle();
        bundle.putString(AppConstants.BUNDLE_SELECTED_CATEGORY_BENEFITS, new Gson().toJson(category));
        bundle.putString(AppConstants.BUNDLE_SELECTED_BENEFIT_DATA, new Gson().toJson(benefitsRequestData));
        discountsFragment.setArguments(bundle);

        fragmentTransaction.add(R.id.contentFragment, discountsFragment, DiscountsFragment.TAG).commit();

    }

    public void setToolbarTitle(String title) {
        tbActionBar.setTitle(title);
    }

}