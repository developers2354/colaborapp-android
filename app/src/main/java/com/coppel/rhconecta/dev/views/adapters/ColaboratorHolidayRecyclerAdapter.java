package com.coppel.rhconecta.dev.views.adapters;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.ColaboratorHoliday;
import com.coppel.rhconecta.dev.databinding.ItemColaboratorHolidayBinding;
import com.coppel.rhconecta.dev.views.customviews.CircleImageView;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.utils.GlideApp;
import com.coppel.rhconecta.dev.views.utils.TextUtilities;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static com.coppel.rhconecta.dev.CoppelApp.getContext;

public class ColaboratorHolidayRecyclerAdapter extends RecyclerView.Adapter<ColaboratorHolidayRecyclerAdapter.ViewHolder> {
    private static final String EMPTY_PHOTO_VALUE = "__EMPTY__";
    private static final Map<String, String> PHOTO_CACHE = new ConcurrentHashMap<>();
    private static final Set<String> PHOTO_UNAVAILABLE = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private static Bitmap placeholderBitmap;

    private final Context context;
    private final boolean showMarker;
    private final Set<String> pendingPhotoRequests = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    private OnRequestSelectedClickListener onRequestSelectedClick;
    private OnEmployeePhotoRequestListener onEmployeePhotoRequestListener;
    private final List<ColaboratorHoliday> colaborators;
    private ItemColaboratorHolidayBinding binding;

    public ColaboratorHolidayRecyclerAdapter(Context context, List<ColaboratorHoliday> colaborators) {
        this(context, colaborators, false);
    }

    public ColaboratorHolidayRecyclerAdapter(Context context, List<ColaboratorHoliday> colaborators, boolean showMarker) {
        this.colaborators = colaborators;
        this.context = context;
        this.showMarker = showMarker;
    }

    @NonNull
    @Override
    public ColaboratorHolidayRecyclerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup viewGroup, int i) {
        binding = ItemColaboratorHolidayBinding.inflate(LayoutInflater.from(viewGroup.getContext()), viewGroup, false);
        return new ColaboratorHolidayRecyclerAdapter.ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder viewHolder, int i) {
        final ColaboratorHoliday currentItem = colaborators.get(i);

        viewHolder.txvName.setText(TextUtilities.capitalizeText(getContext(), currentItem.getNom_empleado()));
        bindProfileImage(viewHolder.imgColaborador, currentItem);

        viewHolder.cardview.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onRequestSelectedClick.onRequestSelectedClick(currentItem);
            }
        });

        if (showMarker) {
            viewHolder.markerSplice.setVisibility(View.VISIBLE);
            if (currentItem.isHasSplice()) {
                viewHolder.markerSplice.setBackgroundResource(R.drawable.backgroud_circle_melon);
            } else {
                viewHolder.markerSplice.setVisibility(View.GONE);
            }
        }

        if (currentItem.getNom_estatus() != null && !currentItem.getNom_estatus().isEmpty()) {
            viewHolder.status.setVisibility(View.VISIBLE);
            viewHolder.status.setText(currentItem.getNom_estatus());
            viewHolder.status.setTextColor(Color.parseColor("#000000"));
            GradientDrawable gd = new GradientDrawable();
            gd.setColor(Color.parseColor(currentItem.getColorletra()));
            gd.setCornerRadius(80);
            viewHolder.status.setBackgroundDrawable(gd);
        } else {
            viewHolder.status.setVisibility(View.GONE);
        }
    }

    public List<ColaboratorHoliday> getColaborators() {
        return colaborators;
    }

    private void bindProfileImage(CircleImageView imageView, ColaboratorHoliday colaboratorHoliday) {
        GlideApp.with(context).clear(imageView);
        showPlaceholder(imageView);

        String photoValue = colaboratorHoliday.getFotoperfil();
        if (photoValue != null && !photoValue.isEmpty() && !EMPTY_PHOTO_VALUE.equals(photoValue)) {
            loadProfileImage(imageView, photoValue);
            return;
        }

        String personId = colaboratorHoliday.getPersonId();
        if (personId == null || personId.trim().isEmpty()) {
            return;
        }

        String cachedPhoto = PHOTO_CACHE.get(personId);
        if (cachedPhoto != null) {
            if (!EMPTY_PHOTO_VALUE.equals(cachedPhoto)) {
                colaboratorHoliday.setFotoperfil(cachedPhoto);
                loadProfileImage(imageView, cachedPhoto);
            }
            return;
        }

        if (PHOTO_UNAVAILABLE.contains(personId) || pendingPhotoRequests.contains(personId)) {
            return;
        }

        pendingPhotoRequests.add(personId);
        if (onEmployeePhotoRequestListener != null) {
            onEmployeePhotoRequestListener.onEmployeePhotoRequest(colaboratorHoliday);
        }
    }

    private void loadProfileImage(CircleImageView imageView, String photoValue) {
        if (photoValue == null || photoValue.isEmpty() || EMPTY_PHOTO_VALUE.equals(photoValue)) {
            showPlaceholder(imageView);
            return;
        }

        String normalizedPhotoValue = normalizePhotoValue(photoValue);
        if (normalizedPhotoValue == null || normalizedPhotoValue.isEmpty()) {
            showPlaceholder(imageView);
            return;
        }

        if (isHttpPhoto(normalizedPhotoValue)) {
            AppUtilities.loadServiceProfileImage(context, normalizedPhotoValue, imageView);
            return;
        }

        try {
            byte[] decodedString = Base64.decode(normalizedPhotoValue, Base64.DEFAULT);
            Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
            if (decodedByte != null) {
                imageView.setImageBitmap(decodedByte);
                return;
            }
        } catch (Exception ignored) {
        }

        showPlaceholder(imageView);
    }

    private boolean isHttpPhoto(String photoValue) {
        return photoValue.startsWith("http://")
                || photoValue.startsWith("https://")
                || photoValue.startsWith("content://")
                || photoValue.startsWith("file://");
    }

    private String normalizePhotoValue(String photoValue) {
        if (photoValue == null) {
            return null;
        }

        String normalizedPhoto = photoValue.trim();
        int commaIndex = normalizedPhoto.indexOf(",");
        if (commaIndex >= 0 && commaIndex < normalizedPhoto.length() - 1) {
            normalizedPhoto = normalizedPhoto.substring(commaIndex + 1);
        }

        return normalizedPhoto.replaceAll("\\s+", "");
    }

    private void showPlaceholder(CircleImageView imageView) {
        Bitmap localPlaceholderBitmap = getPlaceholderBitmap();
        if (localPlaceholderBitmap != null) {
            imageView.setImageBitmap(localPlaceholderBitmap);
        } else {
            imageView.setImageResource(R.drawable.ic_account_white);
        }
    }

    private Bitmap getPlaceholderBitmap() {
        if (placeholderBitmap != null && !placeholderBitmap.isRecycled()) {
            return placeholderBitmap;
        }

        Drawable placeholderDrawable = AppCompatResources.getDrawable(context, R.drawable.ic_account_white);
        if (placeholderDrawable == null) {
            return null;
        }

        Drawable wrappedDrawable = DrawableCompat.wrap(placeholderDrawable.mutate());
        DrawableCompat.setTint(wrappedDrawable, ContextCompat.getColor(context, R.color.colorTextGrayDark));
        placeholderBitmap = drawableToBitmap(wrappedDrawable);
        return placeholderBitmap;
    }

    private Bitmap drawableToBitmap(Drawable drawable) {
        int width = drawable.getIntrinsicWidth() > 0 ? drawable.getIntrinsicWidth() : 48;
        int height = drawable.getIntrinsicHeight() > 0 ? drawable.getIntrinsicHeight() : 48;
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return bitmap;
    }

    public void updatePhotoForPerson(String personId, String photo) {
        pendingPhotoRequests.remove(personId);

        if (personId == null || personId.isEmpty()) {
            return;
        }

        String normalizedPhoto = normalizePhotoValue(photo);
        if (normalizedPhoto == null || normalizedPhoto.isEmpty()) {
            PHOTO_CACHE.put(personId, EMPTY_PHOTO_VALUE);
            PHOTO_UNAVAILABLE.add(personId);
        } else {
            PHOTO_CACHE.put(personId, normalizedPhoto);
            PHOTO_UNAVAILABLE.remove(personId);
        }

        for (int i = 0; i < colaborators.size(); i++) {
            ColaboratorHoliday colaborator = colaborators.get(i);
            if (personId.equals(colaborator.getPersonId())) {
                colaborator.setFotoperfil(normalizedPhoto == null || normalizedPhoto.isEmpty() ? EMPTY_PHOTO_VALUE : normalizedPhoto);
                notifyItemChanged(i);
            }
        }
    }

    public static String getCachedPhotoForPerson(String personId) {
        if (personId == null || personId.isEmpty()) {
            return null;
        }

        String cachedPhoto = PHOTO_CACHE.get(personId);
        if (cachedPhoto == null || EMPTY_PHOTO_VALUE.equals(cachedPhoto)) {
            return null;
        }

        return cachedPhoto;
    }

    @Override
    public int getItemCount() {
        return colaborators.size();
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getItemViewType(int position) {
        return position;
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        CardView cardview;
        CircleImageView imgColaborador;
        TextView txvName;
        TextView status;
        View markerSplice;

        public ViewHolder(@NonNull ItemColaboratorHolidayBinding binding) {
            super(binding.getRoot());
            cardview = binding.cardview;
            imgColaborador = binding.imgColaborador;
            txvName = binding.nameElement;
            status = binding.status;
            markerSplice = binding.markerSplice;
        }
    }

    public interface OnRequestSelectedClickListener {
        void onRequestSelectedClick(ColaboratorHoliday colaboratorHoliday);
    }

    public void setOnRequestSelectedClickListener(OnRequestSelectedClickListener onRequestSelectedClick) {
        this.onRequestSelectedClick = onRequestSelectedClick;
    }

    public interface OnEmployeePhotoRequestListener {
        void onEmployeePhotoRequest(ColaboratorHoliday colaboratorHoliday);
    }

    public void setOnEmployeePhotoRequestListener(OnEmployeePhotoRequestListener onEmployeePhotoRequestListener) {
        this.onEmployeePhotoRequestListener = onEmployeePhotoRequestListener;
    }
}
