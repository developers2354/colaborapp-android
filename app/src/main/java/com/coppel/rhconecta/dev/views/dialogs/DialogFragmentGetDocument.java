package com.coppel.rhconecta.dev.views.dialogs;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;
import androidx.core.content.ContextCompat;
import androidx.viewbinding.ViewBinding;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.databinding.DialogFragmentExpensesBinding;
import com.coppel.rhconecta.dev.databinding.DialogFragmentGetVoucherBinding;
import com.coppel.rhconecta.dev.databinding.DialogFragmentGetVoucherShortBinding;
import com.coppel.rhconecta.dev.databinding.DialogFragmentHolidaysBinding;
import com.coppel.rhconecta.dev.views.customviews.EditTextEmail;

//import butterknife.BindView;
//import butterknife.ButterKnife;

import static android.view.View.GONE;

public class DialogFragmentGetDocument extends DialogFragment implements View.OnClickListener {

    public static final String TAG = DialogFragmentGetDocument.class.getSimpleName();
    public static final int SEND_TO = 0;
    public static final int VOUCHER_SENT = 1;
    public static final int VOUCHER_DOWNLOADED = 2;
    public static final int VOUCHER_SEND_FAIL = 3;
    public static final int VOUCHER_DOWNLOAD_FAIL = 4;
    /*Letters*/
    public static final int LETTER_SENT = 5;
    public static final int LETTER_DOWNLOADED = 6;
    public static final int LETTER_SEND_FAIL = 7;
    public static final int LETTER_DOWNLOAD_FAIL = 8;
    public static final int SEND_TO_LETTER = 9;

    public static final int NO_RESULT_BENEFITS = 10;
    public static final int NO_REFUSE_REMOVE = 11;
    public static final int MSG_ABONO = 12;
    public static final int MSG_EXPENSES_TRAVEL = 13;

    public static final int MSG_HOLIDAYS_OK = 14;
    public static final int MSG_HOLIDAYS_WARNING = 15;
    private int selectedType;
    private OnButtonClickListener onButtonClickListener;
    private Context context;
    private String email;
    private ViewBinding binding;
    //@BindView(R.id.ctlReady)
    ConstraintLayout ctlReady;
    //@BindView(R.id.imgvAction)
    ImageView imgvAction;
    //@BindView(R.id.txvAction)
    TextView txvAction;
    //@BindView(R.id.txvMsg)
    TextView txvMsg;
    //@BindView(R.id.btnActionAccept)
    Button btnActionAccept;
    //@BindView(R.id.imgvClose)
    ImageView imgvClose;
    //@BindView(R.id.ctlSendTo)
    ConstraintLayout ctlSentTo;
    //@BindView(R.id.editTextEmail)
    EditTextEmail editTextEmail;
    //@BindView(R.id.btnSendAccept)
    Button btnSendAccept;
    //@BindView(R.id.textView)
    TextView textViewSendTo;

    private String contentText;
    private String msgText;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_TITLE, R.style.FullScreen);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = null;

        if(selectedType == LETTER_SENT){
            DialogFragmentGetVoucherShortBinding shortBinding = DialogFragmentGetVoucherShortBinding.inflate(inflater, container, false);
            ctlReady = shortBinding.ctlReady;
            imgvAction = shortBinding.imgvAction;
            txvAction = shortBinding.txvAction;
            txvMsg = shortBinding.txvMsg;
            btnActionAccept = shortBinding.btnActionAccept;
            imgvClose = shortBinding.imgvClose;
            ctlSentTo = shortBinding.ctlSendTo;
            editTextEmail = shortBinding.editTextEmail;
            btnSendAccept = shortBinding.btnSendAccept;
            textViewSendTo = shortBinding.textView;
            view = shortBinding.getRoot();
        } else if (selectedType == MSG_EXPENSES_TRAVEL) {
            DialogFragmentExpensesBinding expensesBinding = DialogFragmentExpensesBinding.inflate(inflater, container, false);
            //ctlReady = expensesBinding.ctlReady;
            //imgvAction = expensesBinding.imgvAction;
            ctlReady = expensesBinding.ctlReady;
            imgvAction = expensesBinding.imgvAction;
            txvAction = expensesBinding.txvAction;
            txvMsg = expensesBinding.txvMsg;
            btnActionAccept = expensesBinding.btnActionAccept;
            imgvClose = expensesBinding.imgvClose;
            ctlSentTo = expensesBinding.ctlSendTo;
            editTextEmail = expensesBinding.editTextEmail;
            btnSendAccept = expensesBinding.btnSendAccept;
            textViewSendTo = expensesBinding.textView;
            view = expensesBinding.getRoot();
        } else if (selectedType == MSG_HOLIDAYS_OK || selectedType == MSG_HOLIDAYS_WARNING) {
            DialogFragmentHolidaysBinding holidaysBinding = DialogFragmentHolidaysBinding.inflate(inflater, container, false);
            ctlReady = holidaysBinding.ctlReady;
            imgvAction = holidaysBinding.imgvAction;
            txvAction = holidaysBinding.txvAction;
            txvMsg = holidaysBinding.txvMsg;
            btnActionAccept = holidaysBinding.btnActionAccept;
            imgvClose = holidaysBinding.imgvClose;
            ctlSentTo = holidaysBinding.ctlSendTo;
            editTextEmail = holidaysBinding.editTextEmail;
            btnSendAccept = holidaysBinding.btnSendAccept;
            textViewSendTo = holidaysBinding.textView;
            view = holidaysBinding.getRoot();
        } else{
            DialogFragmentGetVoucherBinding voucherBinding = DialogFragmentGetVoucherBinding.inflate(inflater, container, false);
            ctlReady = voucherBinding.ctlReady;
            imgvAction = voucherBinding.imgvAction;
            txvAction = voucherBinding.txvAction;
            txvMsg = voucherBinding.txvMsg;
            btnActionAccept = voucherBinding.btnActionAccept;
            imgvClose = voucherBinding.imgvClose;
            ctlSentTo = voucherBinding.ctlSendTo;
            editTextEmail = voucherBinding.editTextEmail;
            btnSendAccept = voucherBinding.btnSendAccept;
            textViewSendTo = voucherBinding.textView;
            view = voucherBinding.getRoot();
        }
        //View view = inflater.inflate(selectedType == LETTER_SENT ? R.layout.dialog_fragment_get_voucher_short :
        //        (selectedType == MSG_EXPENSES_TRAVEL ? R.layout.dialog_fragment_expenses :
        //                (selectedType == MSG_HOLIDAYS_OK || selectedType == MSG_HOLIDAYS_WARNING ? R.layout.dialog_fragment_holidays : R.layout.dialog_fragment_get_voucher)), container, false);
        //ButterKnife.bind(this, view);

        initViews(selectedType);
        if (getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawableResource(R.color.colorBackgroundDialogs);
        }

        return view;
    }

    private void initViews(int type) {
        switch (type) {
            case SEND_TO:
                ctlReady.setVisibility(GONE);
                ctlSentTo.setVisibility(View.VISIBLE);
                editTextEmail.setWhiteMode();
                if (email != null && !email.isEmpty()) {
                    editTextEmail.setText(email);
                }
                imgvClose.setOnClickListener(this);
                btnSendAccept.setOnClickListener(this);
                break;
            case SEND_TO_LETTER:
                ctlReady.setVisibility(GONE);
                ctlSentTo.setVisibility(View.VISIBLE);
                textViewSendTo.setText(getString(R.string.send_to_letter));
                editTextEmail.setWhiteMode();
                if (email != null && !email.isEmpty()) {
                    editTextEmail.setText(email);
                }
                imgvClose.setOnClickListener(this);
                btnSendAccept.setOnClickListener(this);
                break;

            case VOUCHER_SENT:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_sent));
                txvAction.setText(getString(R.string.voucher_sent));
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;
            case VOUCHER_DOWNLOADED:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                txvMsg.setVisibility(View.VISIBLE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_sent));
                txvAction.setText(getString(R.string.voucher_download));
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;
            case VOUCHER_SEND_FAIL:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_warning));
                txvAction.setText(getString(R.string.voucher_sent_fail));
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;
            case VOUCHER_DOWNLOAD_FAIL:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_warning));
                txvAction.setText(getString(R.string.voucher_download_fail));
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;

            case LETTER_SENT:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_sent));
                txvAction.setText(getString(R.string.employment_letters_sent));
                txvMsg.setVisibility(View.VISIBLE);
                txvMsg.setText(contentText);
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;

            case LETTER_DOWNLOADED:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                txvMsg.setVisibility(View.VISIBLE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_sent));
                txvAction.setText(getString(R.string.employment_letters_download));
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;


            case LETTER_SEND_FAIL:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_warning));
                txvAction.setText(getString(R.string.voucher_sent_fail));
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;
            case LETTER_DOWNLOAD_FAIL:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_warning));
                txvAction.setText(getString(R.string.letter_download_fail));
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;

            case NO_RESULT_BENEFITS:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_warning));
                txvAction.setText(contentText);
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;

            case NO_REFUSE_REMOVE:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_warning));
                txvAction.setText(contentText);
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;

            case MSG_ABONO:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_warning));
                txvAction.setText(contentText);
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;

            case MSG_EXPENSES_TRAVEL:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_sent));
                txvAction.setText(contentText);
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;


            case MSG_HOLIDAYS_OK:
                ctlReady.setVisibility(View.VISIBLE);
                ctlSentTo.setVisibility(GONE);
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_sent));
                txvAction.setText(contentText);
                txvAction.setVisibility(contentText.isEmpty() ? GONE : View.VISIBLE);
                txvMsg.setText(msgText);
                txvMsg.setVisibility(View.VISIBLE);
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;


            case MSG_HOLIDAYS_WARNING:
                imgvAction.setImageDrawable(ContextCompat.getDrawable(context, R.drawable.ic_warning));
                txvAction.setText(contentText);
                txvAction.setVisibility(contentText.isEmpty() ? GONE : View.VISIBLE);
                txvMsg.setText(msgText);
                txvMsg.setVisibility(View.VISIBLE);
                btnActionAccept.setText(getString(R.string.accept));
                btnActionAccept.setOnClickListener(this);
                break;
        }
    }

    public void setMsgText(String msgText) {
        this.msgText = msgText;
    }

    public void setType(int type, Context context) {
        this.selectedType = type;
        this.context = context;
    }

    public void setContentText(String content) {
        this.contentText = content;
    }

    public void setPreloadedText(String email) {
        this.email = email;
    }

    public void setWarningMessage(String message) {
        editTextEmail.setWarningMessage(message);
    }

    public void close() {
        if (getDialog() != null && isVisible()) {
            dismiss();
        }
    }

    @Override
    public void onClick(View view) {
        if (onButtonClickListener != null) {
            if(view == btnActionAccept){
                onButtonClickListener.onAccept();
            } else if (view == btnSendAccept) {
                onButtonClickListener.onSend(editTextEmail.getText());
            } else if (view == imgvClose) {
                close();
            }
        }
    }

    public interface OnButtonClickListener {
        void onSend(String email);

        void onAccept();
    }

    public void setOnButtonClickListener(OnButtonClickListener onButtonClickListener) {
        this.onButtonClickListener = onButtonClickListener;
    }
}
