package com.coppel.rhconecta.dev.views.customviews;

import android.content.Context;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.databinding.HeaderExpandibleSimpleBinding;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class ExpandableSimpleTitle extends ConstraintLayout implements View.OnClickListener {

    private OnExpadableListener onExpadableListener;
    private OnOptionClickListener onOptionClickListener;
    private boolean isExpanded;
    private HeaderExpandibleSimpleBinding binding;
    //@BindView(R.id.ctlContainer)
    ConstraintLayout ctlContainer;
    //@BindView(R.id.imgvArrow)
    ImageView imgvArrow;
    //@BindView(R.id.txvTitle)
    TextView txvTitle;
    //@BindView(R.id.divider)
    View divider;
    //@BindView(R.id.guideline79)
    Guideline guideline79;
    private boolean isBlackArrow;



    public ExpandableSimpleTitle(Context context) {
        super(context);
        initViews();
    }

    public ExpandableSimpleTitle(Context context, AttributeSet attrs) {
        super(context, attrs);
        initViews();
    }

    private void initViews() {
        //inflate(getContext(), R.layout.header_expandible_simple, this);
        //ButterKnife.bind(this);
        binding = HeaderExpandibleSimpleBinding.inflate(LayoutInflater.from(getContext()), this, true);
        ctlContainer = binding.ctlContainer;
        imgvArrow = binding.imgvArrow;
        txvTitle = binding.txvTitle;
        divider = binding.divider;
        guideline79 = binding.guideline79;

        ctlContainer.setOnClickListener(this);
        imgvArrow.setOnClickListener(this);
    }


    public void setText(String text1) {
        txvTitle.setText(text1);
    }

    public void setColorText(int color) {
        txvTitle.setTextColor(color);
    }

    public void setsizeText(int size) {
        txvTitle.setTextSize(size);
    }

    public void setVisibilityDivider(int visibility){
        divider.setVisibility(visibility);
    }

    public void setMarginLeft(boolean margin){

        guideline79.setGuidelinePercent( margin ?  0.05f: 0.00f);
    }

    public void setBlackArrow(boolean blackArrow) {
        isBlackArrow = blackArrow;
        imgvArrow.setImageResource( isBlackArrow ? R.drawable.ic_down_arrow_black : R.drawable.ic_down_arrow_blue);
    }

    @Override
    public void onClick(View view) {

        if(view == ctlContainer || view == imgvArrow){
            if (onExpadableListener != null) {
                if (isExpanded) {
                    setExpandedFalse();
                } else {
                    setExpandedTrue();
                }
                onExpadableListener.onClick();
            }
        }
    }

    public interface OnExpadableListener {
        void onClick();
    }

    public interface OnOptionClickListener {
        void onMailClick();

        void onDownloadClick();
    }

    public void setOnExpadableListener(OnExpadableListener onExpadableListener) {
        this.onExpadableListener = onExpadableListener;
    }

    public void setOnOptionClickListener(OnOptionClickListener onOptionClickListener) {
        this.onOptionClickListener = onOptionClickListener;
    }

    public boolean isExpanded() {
        return isExpanded;
    }

    public void setExpandedFalse() {
        imgvArrow.setImageResource( isBlackArrow ? R.drawable.ic_down_arrow_black : R.drawable.ic_down_arrow_blue);
        isExpanded = false;
    }

    public void setExpandedTrue() {
        imgvArrow.setImageResource(  isBlackArrow ? R.drawable.ic_up_arrow_black : R.drawable.ic_up_arrow_blue);
        isExpanded = true;
    }
}
