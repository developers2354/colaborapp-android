package com.coppel.rhconecta.dev.views.customviews;

import android.content.Context;
import androidx.constraintlayout.widget.ConstraintLayout;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.databinding.TextViewExpandableHeaderBinding;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class TextViewExpandableHeader extends ConstraintLayout implements View.OnClickListener {

    private OnExpandableListener OnExpandableListener;
    private boolean isExpanded;
    private TextViewExpandableHeaderBinding binding;
    //@BindView(R.id.ctlContainer)
    ConstraintLayout ctlContainer;
    //@BindView(R.id.imgvArrow)
    ImageView imgvArrow;
    //@BindView(R.id.txvTitle)
    TextView txvTitle;
    //@BindView(R.id.txvValue)
    TextView txvValue;

    public TextViewExpandableHeader(Context context) {
        super(context);
        initViews();
    }

    public TextViewExpandableHeader(Context context, AttributeSet attrs) {
        super(context, attrs);
        initViews();
    }

    private void initViews() {
        //inflate(getContext(), R.layout.text_view_expandable_header, this);
        //ButterKnife.bind(this);
        binding = TextViewExpandableHeaderBinding.inflate(LayoutInflater.from(getContext()), this, true);

        ctlContainer = binding.ctlContainer;
        imgvArrow = binding.imgvArrow;
        txvTitle = binding.txvTitle;
        txvValue = binding.txvValue;

        ctlContainer.setOnClickListener(this);
        imgvArrow.setOnClickListener(this);
    }

    public void setTexts(String startText, String endText) {
        txvTitle.setText(startText);
        txvValue.setText(endText);
    }

    public boolean isExpanded() {
        return isExpanded;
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
        imgvArrow.setImageResource(R.drawable.ic_down_arrow_black);
        isExpanded = false;
    }

    public void setExpandedTrue() {
        imgvArrow.setImageResource(R.drawable.ic_up_arrow_black);
        isExpanded = true;
    }
}
