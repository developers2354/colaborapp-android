package com.coppel.rhconecta.dev.views.dialogs;

import android.content.Context;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.CatalogueData;
import com.coppel.rhconecta.dev.business.models.Center;
import com.coppel.rhconecta.dev.business.utils.Command;
import com.coppel.rhconecta.dev.views.adapters.CenterRecyclerAdapter;

import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class DialogFragmentCenter extends DialogFragment implements View.OnClickListener {

    public static final String TAG = DialogFragmentCenter.class.getSimpleName();
    public static final String KEY_DATA = "KEY_DATA";
    public static final String KEY_LAYOUT = "KEY_LAYOUT";
    private OnButonOptionClick onButtonClickListener;
    private Context context;
    private String email;
    //@BindView(R.id.rcvFields)
    RecyclerView rcvFields;
    //@BindView(R.id.btnActionLeft)
    Button btnActionLeft;
    //@BindView(R.id.btnActionRight)
    Button btnActionRight;
    //@BindView(R.id.imgvClose)
    ImageView imgvClose;
    private CatalogueData catalogueData;
    private List<Center> centers;
    private CenterRecyclerAdapter centerRecyclerAdapter;
    private String contentText;
    private int iResLayout;


    public static DialogFragmentCenter newInstance(CatalogueData statesData, int iResLayout){
        DialogFragmentCenter fragmentScheduleData = new DialogFragmentCenter();
        Bundle args = new Bundle();
        args.putSerializable(KEY_DATA,statesData);
        args.putInt(KEY_LAYOUT,iResLayout);
        fragmentScheduleData.setArguments(args);
        return fragmentScheduleData;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(DialogFragment.STYLE_NO_TITLE, R.style.FullScreen);
        iResLayout = getArguments().getInt(KEY_LAYOUT);
        catalogueData = (CatalogueData) getArguments().getSerializable(KEY_DATA);
        centers =  (List<Center>)catalogueData.getData();
    }


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
          View view = inflater.inflate(iResLayout, container, false);
        //ButterKnife.bind(this, view);
        rcvFields = view.findViewById(R.id.rcvFields);
        btnActionLeft = view.findViewById(R.id.btnActionLeft);
        btnActionRight = view.findViewById(R.id.btnActionRight);
        imgvClose = view.findViewById(R.id.imgvClose);

        if (getDialog().getWindow() != null) {
            getDialog().getWindow().setBackgroundDrawableResource(R.color.colorBackgroundDialogs);
        }

        initViews();
        return view;
    }

    private void initViews() {
        rcvFields.setHasFixedSize(true);
        rcvFields.setLayoutManager(new LinearLayoutManager(getContext()));
        btnActionRight.setEnabled( false);

        btnActionRight.setBackgroundResource(R.drawable.background_gray_rounded);
        centerRecyclerAdapter = new CenterRecyclerAdapter(getContext(), centers);
        centerRecyclerAdapter.setActionSelect(new Command() {
            @Override
            public void execute(Object... params) {

                btnActionRight.setEnabled(centerRecyclerAdapter.hasCenterSelected() ? true : false);

                btnActionRight.setBackgroundResource(centerRecyclerAdapter.hasCenterSelected() ?
                    R.drawable.background_blue_rounded:  R.drawable.background_gray_rounded);
            }
        });
        rcvFields.setAdapter(centerRecyclerAdapter);
        btnActionLeft.setOnClickListener(this);
        btnActionRight.setOnClickListener(this);
    }

    public void close() {
        if (getDialog() != null && isVisible()) {
            dismiss();
        }
    }

    @Override
    public void onClick(View view) {
        if (onButtonClickListener != null) {
            if(view == btnActionLeft){
                onButtonClickListener.onLeftOptionStateClick();
            } else if (view == btnActionRight) {
                onButtonClickListener.onRightOptionStateClick(centerRecyclerAdapter.getCenterSelected());
            } else if (view == imgvClose) {
                close();
            }
        }
    }

    public interface OnButonOptionClick {

        void onLeftOptionStateClick();

        void onRightOptionStateClick(Center data);
    }

    public void setOnButtonClickListener(OnButonOptionClick onButtonClickListener) {
        this.onButtonClickListener = onButtonClickListener;
    }

}
