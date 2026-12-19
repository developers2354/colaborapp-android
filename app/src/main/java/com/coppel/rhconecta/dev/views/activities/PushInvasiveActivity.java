package com.coppel.rhconecta.dev.views.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.Window;
import android.view.WindowManager;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.PushData;
import com.coppel.rhconecta.dev.databinding.InvasiveContainerBinding;
import com.coppel.rhconecta.dev.presentation.common.extension.IntentExtension;

//import butterknife.ButterKnife;

import static com.coppel.rhconecta.dev.views.customviews.PushInvasiveDialog.KEY_PUSH_DATA;


/**
 * Created by flima on 18/01/2018.
 */

public class PushInvasiveActivity extends AppCompatActivity {
    private String TAG = getClass().getSimpleName();
    public final static String SHOW_PUSH_EVENT = "_SHOW_PUSH_EVENT";
    private PushData pushData;
    private InvasiveContainerBinding binding;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.requestWindowFeature(Window.FEATURE_NO_TITLE);
        //setContentView(R.layout.invasive_container);
        //initViews();
        if (com.coppel.rhconecta.dev.BuildConfig.ENABLE_SECURE_FLAG) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        }
        binding = InvasiveContainerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        //ToolbarUI.setStatusBarTranslucent(this,true);
        if(getIntent().hasExtra(KEY_PUSH_DATA)){
            pushData = IntentExtension.getSerializableExtra(getIntent(), KEY_PUSH_DATA, PushData.class);
           /* PushInvasiveDialog pushInvasiveDialog = PushInvasiveDialog.getInstance((PushData)data);
            pushInvasiveDialog.setCancelable(true);
            pushInvasiveDialog.show(getSupportFragmentManager(),PushInvasiveDialog.TAG);*/

        }else {
            finish();
        }
    }

    public void initViews() {
        //ButterKnife.bind(this);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

    }

}
