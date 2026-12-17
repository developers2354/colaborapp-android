package com.coppel.rhconecta.dev.views.customviews;

import android.content.Context;
import android.graphics.Typeface;
import androidx.constraintlayout.widget.ConstraintLayout;
import android.text.InputFilter;
import android.text.InputType;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.utils.MoneyTextWatcher;
import com.coppel.rhconecta.dev.databinding.EditTextMoneyBinding;
import com.coppel.rhconecta.dev.views.utils.TextUtilities;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class EditTextMoney extends ConstraintLayout {

    private EditTextMoneyBinding binding;

    //@BindView(R.id.txvTitle)
    TextView txvTitle;
    //@BindView(R.id.edtQuantity)
    EditText edtQuantity;
    //@BindView(R.id.imgvArrow)
    ImageView imgvArrow;

    public EditTextMoney(Context context) {
        super(context);
        initViews();
    }

    public EditTextMoney(Context context, AttributeSet attrs) {
        super(context, attrs);
        initViews();
    }

    private void initViews() {
        //inflate(getContext(), R.layout.edit_text_money, this);
        //ButterKnife.bind(this);

        binding = EditTextMoneyBinding.inflate(LayoutInflater.from(getContext()), this, true);
        txvTitle = binding.txvTitle;
        edtQuantity = binding.edtQuantity;
        imgvArrow = binding.imgvArrow;


        edtQuantity.setImeOptions(EditorInfo.IME_ACTION_DONE);
    }

    public void setInformativeMode(String concept, String quantity) {
        imgvArrow.setVisibility(View.GONE);
        txvTitle.setText(concept);
        edtQuantity.setEnabled(false);
        edtQuantity.setText(quantity);
    }

    public void setEnableQuantity(boolean enable) {
        edtQuantity.setEnabled(enable);
    }


    public void setInformativeQuantity(String value) {
        edtQuantity.setTextColor(getResources().getColor(R.color.disable_text_color));
        edtQuantity.setBackground(null);
        edtQuantity.setText(TextUtilities.sanitizeDisplayText(value));
    }

    public void setSizeQuantity(float size) {
        edtQuantity.setTextSize(size);
    }

    public void setHint(String hint) {
        edtQuantity.setHint(hint);
    }

    public void setFont(String font) {
       // edtQuantity.setFon(hint);
        Typeface type = Typeface.createFromAsset(getContext().getAssets(),font);
        edtQuantity.setTypeface(type);
    }

    public void setPaddinRigthTitle(){

        txvTitle.setPadding(30,8,0,8);
    }

    public void setPaddingEditText(int left, int top,int right,int bottom){

        edtQuantity.setPadding( left, top, right ,bottom);
    }

    public void setTitleGravity(int gravity){
        txvTitle.setGravity(gravity);
    }

    public String getQuantity(){
        if(edtQuantity.getText() != null) {

            String content = edtQuantity.getText().toString().replace(",","");
            content =  content.replace("$","");
            content = content.replace(" ","");

            return content.trim();

        }

        return "";
    }
    public void setTextWatcherMoneyDecimal() {
        edtQuantity.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        InputFilter[] filterArray = new InputFilter[1];
        filterArray[0] = new InputFilter.LengthFilter(15);
        edtQuantity.setFilters(filterArray);

        edtQuantity.addTextChangedListener(new MoneyTextWatcher(edtQuantity, true));
    }

    public void setTextWatcherMoney(){
        edtQuantity.setInputType(InputType.TYPE_CLASS_NUMBER);

        InputFilter[] filterArray = new InputFilter[1];
        filterArray[0] = new InputFilter.LengthFilter(12);
        edtQuantity.setFilters(filterArray);

        edtQuantity.addTextChangedListener(new MoneyTextWatcher(edtQuantity));
    }


    public EditText getEdtQuantity() {
        return edtQuantity;
    }

    public void setVisibilityTitle(int visibility){
        txvTitle.setVisibility(visibility);
    }
}
