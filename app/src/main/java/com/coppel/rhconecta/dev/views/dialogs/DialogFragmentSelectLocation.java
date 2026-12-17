package com.coppel.rhconecta.dev.views.dialogs;

import android.app.Dialog;
import android.os.Bundle;
import android.os.SystemClock;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.BenefitsCitiesResponse;
import com.coppel.rhconecta.dev.business.models.BenefitsStatesResponse;
import com.coppel.rhconecta.dev.databinding.DialogSelectLocationBinding;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class DialogFragmentSelectLocation extends DialogFragment implements View.OnClickListener {

    public static final String TAG = DialogFragmentSelectLocation.class.getSimpleName();
    public static final String KEY_COMPANY = "KEY_COMPANY";
    //@BindView(R.id.viewState)
    View viewState;
    //@BindView(R.id.viewCity)
    View viewCity;
    //@BindView(R.id.state)
    EditText state;
    //@BindView(R.id.city)
    EditText city;
    //@BindView(R.id.btnLeftOption)
    Button btnLeftOption;
    //@BindView(R.id.btnRightOption)
    Button btnRightOption;

    //@BindView(R.id.stateError)
    TextView stateError;
    //@BindView(R.id.cityError)
    TextView cityError;

    private OnSelectLocationsButtonsClickListener onSelectLocationsButtonsClickListener;
    private  BenefitsStatesResponse.States stateSelected;

    private long mLastClickTime = 0;
    private boolean cityEnable;

    private DialogSelectLocationBinding binding;

    public static DialogFragmentSelectLocation getInstance(){
        DialogFragmentSelectLocation dialogFragmentCompany = new DialogFragmentSelectLocation();
        return dialogFragmentCompany;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        //View view = inflater.inflate(R.layout.dialog_select_location, container, false);
        //ButterKnife.bind(this, view);
        binding = DialogSelectLocationBinding.inflate(inflater, container, false);
        View view = binding.getRoot();

        viewState = binding.viewState;
        viewCity = binding.viewCity;;
        state = binding.state;
        city = binding.city;
        btnLeftOption = binding.btnLeftOption;
        btnRightOption = binding.btnRightOption;
        stateError = binding.stateError;
        cityError = binding.cityError;

        //setCancelable(false);
        initView();
        return view;
    }

    private void initView() {
        btnRightOption.setOnClickListener(this);
        btnLeftOption.setOnClickListener(this);
        viewState.setOnClickListener(this);
        viewCity.setOnClickListener(this);
        viewCity.setEnabled(false);
        viewCity.setAlpha(0.2f);
    }

    public void close() {
        if (getDialog() != null && isVisible()) {
            dismiss();
        }
    }

    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        final Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_iset);
        return dialog;
    }

    @Override
    public void onClick(View view) {

        if (SystemClock.elapsedRealtime() - mLastClickTime < 800){
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();

        if (view == btnLeftOption){
            onSelectLocationsButtonsClickListener.closeSelectLocationDialog();
            close();
        } else if (view == btnRightOption) {
            if (state.getText().toString().isEmpty()
                    || !cityEnable) {
                return;
            }else {
                onSelectLocationsButtonsClickListener.onSelectLocation();
            }
        } else if (view == viewState) {
            onSelectLocationsButtonsClickListener.onSelectState();
        } else if (view == viewCity) {
            if(this.stateSelected != null ) {
                onSelectLocationsButtonsClickListener.onSelectCity(this.stateSelected);
            }
        }
    }

    public void setState(BenefitsStatesResponse.States stateSelected){
        this.stateSelected =stateSelected;
        state.setText(stateSelected.getNombre());

        city.setText(R.string.label_dialog_city);
        cityEnable = false;
        viewCity.setEnabled(true);
        viewCity.setAlpha(1f);
    }


    public void setCity(BenefitsCitiesResponse.City citySelected){
        //this.stateSelected =stateSelected;
        city.setText(citySelected.getNombre());
        cityEnable = true;
    }

    public interface OnSelectLocationsButtonsClickListener {
        void onSelectLocation();
        void onSelectState();
        void onSelectCity(BenefitsStatesResponse.States state);
        void closeSelectLocationDialog();
    }

    public void setOnSelectLocationsButtonsClickListener(OnSelectLocationsButtonsClickListener onSelectLocationsButtonsClickListener) {
        this.onSelectLocationsButtonsClickListener = onSelectLocationsButtonsClickListener;
    }
}