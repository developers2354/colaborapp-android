package com.coppel.rhconecta.dev.views.activities;

import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_LETTER;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.BUNDLE_RESPONSE_CONFIG_LETTER;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.TYPE_BANK_CREDIT;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.TYPE_IMSS;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.TYPE_INFONAVIT;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.TYPE_KINDERGARTEN;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.TYPE_VISA_PASSPORT;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.TYPE_WORK_RECORD;

import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBar;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager.widget.ViewPager;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.analytics.time.AnalyticsTimeAppCompatActivity;
import com.coppel.rhconecta.dev.business.interfaces.ILettersNavigation;
import com.coppel.rhconecta.dev.business.models.LetterConfigResponse;
import com.coppel.rhconecta.dev.business.models.PreviewDataVO;
import com.coppel.rhconecta.dev.databinding.ActivityConfigLetterBinding;
import com.coppel.rhconecta.dev.presentation.common.extension.IntentExtension;
import com.coppel.rhconecta.dev.views.adapters.PagerAdapter;
import com.coppel.rhconecta.dev.views.customviews.ZendeskInboxView;
import com.coppel.rhconecta.dev.views.fragments.employmentLetters.ChildInfoLetterFragment;
import com.coppel.rhconecta.dev.views.fragments.employmentLetters.ConfigFieldLetterFragment;
import com.coppel.rhconecta.dev.views.fragments.employmentLetters.HolidaysLetterFragment;
import com.coppel.rhconecta.dev.views.fragments.employmentLetters.PreviewLetterFragment;
import com.coppel.rhconecta.dev.views.fragments.employmentLetters.ScheduleInfoLetterFragment;
import com.coppel.rhconecta.dev.views.utils.ZendeskStatusCallBack;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class ConfigLetterActivity extends AnalyticsTimeAppCompatActivity implements ILettersNavigation, ZendeskStatusCallBack {

    //@BindView(R.id.toolbar)
    Toolbar toolbar;
    //@BindView(R.id.titleToolbar)
    AppCompatTextView tvTitleToolbar;
    //@BindView(R.id.zendeskInbox)
    ZendeskInboxView zendeskInbox;
    //@BindView(R.id.viewPager)
    ViewPager viewPager;
    private  int typeLetter;
    private PreviewDataVO previewDataVO = new PreviewDataVO();
    private LetterConfigResponse letterConfigResponse;
    private ActivityConfigLetterBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //setContentView(R.layout.activity_config_letter);
        //ButterKnife.bind(this);
        if (com.coppel.rhconecta.dev.BuildConfig.ENABLE_SECURE_FLAG) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        }
        binding = ActivityConfigLetterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        toolbar = binding.appBarMain.toolbar;
        tvTitleToolbar = binding.appBarMain.titleToolbar;
        zendeskInbox = binding.appBarMain.zendeskInbox;
        viewPager = binding.viewPager;

        setSupportActionBar(toolbar);
        ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setDisplayHomeAsUpEnabled(true);
            actionBar.setDisplayShowHomeEnabled(true);
        }

        typeLetter = IntentExtension.getIntExtra(getIntent(), BUNDLE_LETTER);
        letterConfigResponse = (LetterConfigResponse)
                IntentExtension.getSerializableExtra(getIntent(), BUNDLE_RESPONSE_CONFIG_LETTER);

        zendeskInbox.setOnClickListener(view -> clickZendesk());
        initPaging(typeLetter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        setCallBackAndRefreshStatus(this);
    }

    private void initPaging(int typeLetter) {

        PagerAdapter pagerAdapter = new PagerAdapter(getSupportFragmentManager());
        ConfigFieldLetterFragment configFieldLetterFragment = ConfigFieldLetterFragment.getInstance(typeLetter,letterConfigResponse);
        pagerAdapter.addFragment(configFieldLetterFragment);

        if(typeLetter == TYPE_KINDERGARTEN){
            ScheduleInfoLetterFragment scheduleInfoLetterFragment = ScheduleInfoLetterFragment.getInstance(typeLetter);
            HolidaysLetterFragment holidaysLetterFragment = HolidaysLetterFragment.getInstance(typeLetter);
            ChildInfoLetterFragment childInfoLetterFragment = ChildInfoLetterFragment.getInstance(typeLetter);
            // FIX: Null check para evitar NullPointerException si getDatosGuarderia() es null
            if (letterConfigResponse != null &&
                    letterConfigResponse.getData() != null &&
                    letterConfigResponse.getData().getResponse() != null &&
                    letterConfigResponse.getData().getResponse().getDatosGuarderia() != null) {
                scheduleInfoLetterFragment.setDataSchedule(letterConfigResponse.getData().getResponse().getDatosGuarderia().getDatoshorario());
            }
            pagerAdapter.addFragment(childInfoLetterFragment);
            pagerAdapter.addFragment(scheduleInfoLetterFragment);
            pagerAdapter.addFragment(holidaysLetterFragment);
        }

        PreviewLetterFragment previewLetterFragment = PreviewLetterFragment.getInstance(typeLetter);
        pagerAdapter.addFragment(previewLetterFragment);
        viewPager.setOffscreenPageLimit(pagerAdapter.getCount());
        viewPager.setAdapter(pagerAdapter);
    }


    @Override
    public void showFragmentAtPosition(int position, Object data) {
        previewDataVO = (PreviewDataVO) data;
        if(position == viewPager.getChildCount() - 1 ){
            PreviewLetterFragment previewLetterFragment = (PreviewLetterFragment) ((PagerAdapter)viewPager.getAdapter()).getFragmentAtPosition(position);
            previewLetterFragment.setDataLetter(previewDataVO);
        }
        viewPager.setCurrentItem(position);
    }

    @Override
    public void showFragmentAtPosition(int position) {
        viewPager.setCurrentItem(position);
    }

    @Override
    public void setKinderGardenData(Object data) {

        LetterConfigResponse configResponse = (LetterConfigResponse) data;
        // FIX: Null checks para evitar NullPointerException si los fragmentos aún no están listos
        // o si getDatosGuarderia() es null
        if (configResponse == null ||
                configResponse.getData() == null ||
                configResponse.getData().getResponse() == null ||
                configResponse.getData().getResponse().getDatosGuarderia() == null) {
            return;
        }

        ChildInfoLetterFragment childInfoLetterFragment =
                (ChildInfoLetterFragment) ((PagerAdapter) viewPager.getAdapter()).getFragmentAtPosition(1);
        ScheduleInfoLetterFragment scheduleInfoLetterFragment =
                (ScheduleInfoLetterFragment) ((PagerAdapter) viewPager.getAdapter()).getFragmentAtPosition(2);

        if (childInfoLetterFragment != null) {
            childInfoLetterFragment.setDataChild(configResponse.getData().getResponse().getDatosGuarderia().getNombre_hijos());
        }
        if (scheduleInfoLetterFragment != null) {
            scheduleInfoLetterFragment.setDataSchedule(configResponse.getData().getResponse().getDatosGuarderia().getDatoshorario());
        }
    }

    public void setToolbarTitle(String title) {
        tvTitleToolbar.setText(title);
    }


    public PreviewDataVO getPreviewDataVO() {
        return previewDataVO;
    }

    public ViewPager getViewPager() {
        return viewPager;
    }

    public String getTitleLetter(){

        switch (typeLetter){
            case TYPE_WORK_RECORD:
                    return getString(R.string.work_record);
                case TYPE_VISA_PASSPORT:
                    return getString(R.string.visa_passport);
                case TYPE_BANK_CREDIT:
                     return getString(R.string.bank_credit);
                case TYPE_IMSS:
                     return getString(R.string.imss);
                case TYPE_INFONAVIT:
                     return getString(R.string.infonavit);
                case TYPE_KINDERGARTEN:
                     return getString(R.string.kindergarten);

                    default: return "";
        }
    }

    /**
     * Callbacks zendesk
     */
    @Override
    public void enableZendeskFeature() {
        zendeskInbox.setVisibility(View.VISIBLE);
    }

    @Override
    public void disableZendeskFeature() {
        zendeskInbox.setVisibility(View.GONE);
    }

    @Override
    public void zendeskChatOnLine() {
        zendeskInbox.setActive();
    }

    @Override
    public void zendeskChatOutLine() {
        zendeskInbox.setDisable();
    }

    @Override
    public void zendeskSetNotification() {
        zendeskInbox.setNotification();
    }

    @Override
    public void zendeskRemoveNotification() {
        zendeskInbox.removeNotification();
    }

    @Override
    public void zendeskErrorMessage(@NonNull String message) {
        showWarningDialog(message);
    }

}
