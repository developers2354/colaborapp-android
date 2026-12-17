package com.coppel.rhconecta.dev.views.adapters;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Point;
import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import android.view.Display;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.databinding.ItemHomeMenuBinding;
import com.coppel.rhconecta.dev.resources.db.models.HomeMenuItem;
import com.coppel.rhconecta.dev.views.utils.MenuUtilities;

import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;
import io.realm.Realm;

public class HomeMenuRecyclerViewAdapter extends RecyclerView.Adapter<HomeMenuRecyclerViewAdapter.ViewHolder> implements View.OnTouchListener,
        View.OnLongClickListener {

    private Context context;
    private List<HomeMenuItem> customMenu;
    private int itemSize;
    private Animation shake;
    private OnItemClick onItemClick;
    private ItemHomeMenuBinding binding;


    public HomeMenuRecyclerViewAdapter(Context context, List<HomeMenuItem> customMenu, int spanCount) {
        this.context = context;
        this.customMenu = customMenu;
        itemSize = getItemSize(spanCount);
        shake = AnimationUtils.loadAnimation(context, R.anim.anim_shake);
    }


    public void setCustomMenuUpdate(List<HomeMenuItem> customMenu){

        this.customMenu = customMenu;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        ItemHomeMenuBinding binding = ItemHomeMenuBinding.inflate(
                LayoutInflater.from(viewGroup.getContext()),
                viewGroup,
                false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {
        viewHolder.binding.ctlContainer.getLayoutParams().width = itemSize;
        viewHolder.binding.ctlContainer.getLayoutParams().height = itemSize;
        viewHolder.binding.imgvIcon.setImageDrawable(MenuUtilities.getIconByTag(customMenu.get(i).getTAG(), context));
        viewHolder.binding.txvName.setText(customMenu.get(i).getName());
        ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) viewHolder.binding.imgvIcon.getLayoutParams();

        /*if(customMenu.get(i).getTAG().equals("COLLAGE")){
            viewHolder.txvName.setVisibility(View.GONE);
            // Remueve la restricción inferior y centra verticalmente
            params.bottomToTop = ConstraintLayout.LayoutParams.UNSET;
            params.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
            params.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
        }*/
        if(customMenu.get(i).getNotifications() > 0){
            viewHolder.binding.txvNotifications.setText(customMenu.get(i).getNotifications()+"");
            viewHolder.binding.txvNotifications.setVisibility(View.VISIBLE);
        }else{
            viewHolder.binding.txvNotifications.setText("");
            viewHolder.binding.txvNotifications.setVisibility(View.INVISIBLE);
        }
        // Agregar la lógica para el background
        if (i < 3) {
            viewHolder.itemView.setBackgroundResource(R.drawable.background_especial); // Fondo especial para los primeros 3
        } else {
            //viewHolder.itemView.setBackgroundResource(R.drawable.background_normal);  // Fondo normal para el resto
        }
        viewHolder.itemView.setOnLongClickListener(this);
        viewHolder.itemView.setOnTouchListener(this);
        viewHolder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(onItemClick != null) {
                    onItemClick.onItemClick(customMenu.get(viewHolder.getAdapterPosition()).getTAG());
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return customMenu.size();
    }

    public List<HomeMenuItem> getCustomMenu() {
        return customMenu;
    }

    public int getItemSize() {
        return itemSize;
    }

    @Override
    public boolean onLongClick(View view) {
        view.startAnimation(shake);
        return true;
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if(motionEvent.getAction() == MotionEvent.ACTION_UP
                || motionEvent.getAction() == MotionEvent.ACTION_CANCEL){
            if(view.getAnimation() != null) {
                view.clearAnimation();
            }
        }
        return false;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {

        private ItemHomeMenuBinding binding;
        ConstraintLayout ctlContainer;
        ImageView imgvIcon;
        TextView txvName;
        TextView txvNotifications;

        public ViewHolder(@NonNull ItemHomeMenuBinding binding) {
            super(binding.getRoot());
            //ButterKnife.bind(this, itemView);
            this.binding = binding;
            ctlContainer = binding.ctlContainer;
            imgvIcon = binding.imgvIcon;
            txvName = binding.txvName;
            txvNotifications = binding.txvNotifications;
        }
    }

    private int getItemSize(int spanCount) {
        WindowManager windowManager = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        Display display = windowManager.getDefaultDisplay();
        Point point = new Point();
        display.getSize(point);
        return point.x / spanCount;
    }

    public interface OnItemClick {
        void onItemClick(String tag);
    }

    public void setOnItemClick(OnItemClick onItemClick) {
        this.onItemClick = onItemClick;
    }

    public  void setNotification(String TAG,int notifications){
        Realm realm = Realm.getDefaultInstance();
         List<HomeMenuItem> customMenuTmp= this.getCustomMenu();
        if (!realm.isInTransaction()) realm.beginTransaction();
        for (int i =0;i<customMenuTmp.size();i++){
            try {
                if(customMenuTmp.get(i).getTAG().equals(TAG)){ // agrega notificaciones a comunicados o videos
                    customMenuTmp.get(i).setNotifications(notifications);
                }
            }catch (Exception e){ /* PASS */ }
        }

        realm.commitTransaction();
        this.customMenu=customMenuTmp;
        this.notifyDataSetChanged();

    }

}
