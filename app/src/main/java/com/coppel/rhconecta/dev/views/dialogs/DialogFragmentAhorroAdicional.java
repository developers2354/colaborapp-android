package com.coppel.rhconecta.dev.views.dialogs;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.databinding.DialogFragmentAhorroAdicionalBinding;

//import butterknife.BindView;
//import butterknife.ButterKnife;

import static android.view.View.GONE;

public class DialogFragmentAhorroAdicional extends DialogFragment implements View.OnClickListener {

    public static final String TAG = DialogFragmentAhorroAdicional.class.getSimpleName();
    private OnOptionClick onOptionClick;
    //@BindView(R.id.imgvAction)
    ImageView imgvAction;
    //@BindView(R.id.txvTitle)
    TextView txvTitle;
    //@BindView(R.id.txvSubtitle)
    TextView txvSubtitle;
    //@BindView(R.id.txvMessage)
    TextView txvMessage;
    //@BindView(R.id.txtAmount)
    TextView txtAmount;
    //@BindView(R.id.btnActionAccept)
    Button btnActionAccept;
    //@BindView(R.id.btnActionCancel)
    Button btnActionCancel;

    private String btnTitle = "";
    private String title = "";
    private String subtitle = "";
    private String msg = "";
    private String amoun = "";
    private int iResIcon;

    private int visibilityCancel;

    private DialogFragmentAhorroAdicionalBinding binding;
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_TITLE, R.style.FullScreen);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        //View view = inflater.inflate(R.layout.dialog_fragment_ahorro_adicional, container, false);
        //ButterKnife.bind(this, view);
        binding = DialogFragmentAhorroAdicionalBinding.inflate(inflater, container, false);
        View view = binding.getRoot();
        imgvAction = binding.imgvAction;
        txvTitle = binding.txvTitle ;
        txvSubtitle = binding.txvSubtitle;
        txvMessage = binding.txvMessage ;
        txtAmount = binding.txtAmount ;
        btnActionAccept = binding.btnActionAccept ;
        btnActionCancel = binding.btnActionCancel ;

        setCancelable(false);
        if (getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawableResource(R.color.colorBackgroundDialogs);
        }

        initView();
        return view;
    }

    public void initView() {
        btnActionCancel.setOnClickListener(this);
        btnActionAccept.setOnClickListener(this);


        btnActionCancel.setVisibility(visibilityCancel);
        txvTitle.setText(title);
        txvSubtitle.setText(subtitle);
        txvMessage.setText(msg);
        txtAmount.setText(amoun);

        btnActionAccept.setText(btnTitle);
        txvTitle.setVisibility(title.isEmpty() ? GONE : View.VISIBLE);
        txvSubtitle.setVisibility(subtitle.isEmpty() ? GONE : View.VISIBLE);
        txvMessage.setVisibility(msg.isEmpty() ? GONE : View.VISIBLE);
        txtAmount.setVisibility(amoun.isEmpty() ? GONE : View.VISIBLE);

        if(iResIcon > 0){
            imgvAction.setImageResource(iResIcon);
            imgvAction.setVisibility(View.VISIBLE);
        }else {
            imgvAction.setVisibility(GONE);
        }
    }

    public void close() {
        if (getDialog() != null && isVisible()) {
            dismiss();
        }
    }

    @Override
    public void onClick(View view) {
        if (onOptionClick != null) {
            if (view == btnActionAccept){
                onOptionClick.onAccept();
            } else if (view == btnActionCancel ) {
                onOptionClick.onCancel();
            }
        }
    }

    public interface OnOptionClick {

        void onAccept();
        void onCancel();
    }

    public void setOnOptionClick(OnOptionClick onOptionClick) {
        this.onOptionClick = onOptionClick;
    }

    public void setTxvTitle(String text) {
        this.title = text;
    }

    public void setTxvSubtitle(String text) {
        this.subtitle = text;
    }

    public void setTxvMessage(String text) {
        this.msg  = text;
    }

    public void setTxtAmount(String text) {
        this.amoun  = text;
    }

    public void setiResIcon(int iResIcon) {
        this.iResIcon = iResIcon;
    }


    public void setBtnTitle(String btnTitle) {
        this.btnTitle = btnTitle;
    }

    public void setVisibleCancelButton(int visibility){
        visibilityCancel = visibility;
    }
}
