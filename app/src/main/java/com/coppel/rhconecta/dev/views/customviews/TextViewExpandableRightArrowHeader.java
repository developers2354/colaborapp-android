package com.coppel.rhconecta.dev.views.customviews;

import android.content.Context;
import androidx.constraintlayout.widget.ConstraintLayout;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.databinding.TextViewExpandableHeaderRightArrowBinding;
import com.coppel.rhconecta.dev.views.utils.TextUtilities;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class TextViewExpandableRightArrowHeader extends ConstraintLayout implements View.OnClickListener {

    private OnExpandableListener OnExpandableListener;
    private boolean isExpanded;
    //@BindView(R.id.ctlContainer)
    ConstraintLayout ctlContainer;
    //@BindView(R.id.imgvArrow)
    ImageView imgvArrow;
    //@BindView(R.id.txvTitle)
    TextView txvTitle;
    //@BindView(R.id.txvValue)
    TextView txvValue;
    //@BindView(R.id.viewDivider)
    View viewDivider;
    private TextViewExpandableHeaderRightArrowBinding binding;


    public TextViewExpandableRightArrowHeader(Context context) {
        super(context);
        initViews();
    }

    public TextViewExpandableRightArrowHeader(Context context, AttributeSet attrs) {
        super(context, attrs);
        initViews();
    }

    private void initViews() {
        //inflate(getContext(), R.layout.text_view_expandable_header_right_arrow, this);
        //ButterKnife.bind(this);
        binding = TextViewExpandableHeaderRightArrowBinding.inflate(LayoutInflater.from(getContext()), this, true);
        ctlContainer = binding.ctlContainer;
        imgvArrow = binding.imgvArrow;
        txvTitle = binding.txvTitle;
        txvValue = binding.txvValue;
        viewDivider = binding.viewDivider;

        ctlContainer.setOnClickListener(this);
        imgvArrow.setOnClickListener(this);
    }

    public void setTexts(String startText, String endText) {
        txvTitle.setText(TextUtilities.sanitizeDisplayText(startText));
        txvValue.setText(TextUtilities.sanitizeDisplayText(endText));
    }

    public boolean isExpanded() {
        return isExpanded;
    }


    public void setTitleTextSize(float size){
        txvTitle.setTextSize(size);
    }

    public void setValueTextSize(float size){
        txvValue.setTextSize(size);
    }

    @Override
    public void onClick(View v) {
        if(v == ctlContainer || v == imgvArrow){
            if (OnExpandableListener != null) {
                if (isExpanded) {
                    setExpandedFalse();
                } else {
                    setExpandedTrue();
                }
                OnExpandableListener.onClick();
            }
        }
    }

    public interface OnExpandableListener {
        void onClick();
    }

    public void setOnExpandableListener(OnExpandableListener OnExpandableListener) {
        this.OnExpandableListener = OnExpandableListener;
    }

    public void setExpandedFalse() {
        imgvArrow.setImageResource(R.drawable.ic_down_arrow_blue);
        isExpanded = false;
    }

    public void setExpandedTrue() {
        imgvArrow.setImageResource(R.drawable.ic_up_arrow_blue);
        isExpanded = true;
    }

    public void hideDivider(boolean hide){
        viewDivider.setVisibility(hide ? GONE : VISIBLE);
    }
}
