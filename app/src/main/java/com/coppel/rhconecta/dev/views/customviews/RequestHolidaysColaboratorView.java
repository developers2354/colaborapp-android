package com.coppel.rhconecta.dev.views.customviews;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.HolidayPeriod;
import com.coppel.rhconecta.dev.databinding.ItemSolicitudVacacionesColaboradorBinding;
import com.coppel.rhconecta.dev.views.adapters.ColaboratorHolidayRecyclerAdapter;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.utils.TextUtilities;

//import butterknife.BindView;
//import butterknife.ButterKnife;
public class RequestHolidaysColaboratorView extends RelativeLayout {

    //@BindView(R.id.imgColaborador)
    CircleImageView imgColaborador;
    //@BindView(R.id.nameColaborator)
    TextView nameColaborator;

    //@BindView(R.id.layoutInicial)
    RelativeLayout layoutInicial;
    //@BindView(R.id.layoutFinal)
    RelativeLayout layoutFinal;

    //@BindView(R.id.fechaInicio)
    TextView fechaInicio;
    //@BindView(R.id.fechaFin)
    TextView fechaFin;
    //@BindView(R.id.diasVacaciones)
    TextView diasVacaciones;
    //@BindView(R.id.layoutTotalDays)
    RelativeLayout layoutTotalDays;
    //@BindView(R.id.markerSpliceLeft)
    View markerSpliceLeft;
    //@BindView(R.id.container_main)
    RelativeLayout relativeLayout;

    private ItemSolicitudVacacionesColaboradorBinding binding;

    public void setThemeHoliday() {
        layoutInicial.setPadding(0,8,0,8);
        layoutFinal.setPadding(0,8,0,8);
        relativeLayout.setPadding(0,30,0,10);
        nameColaborator.setPadding(0,16,0,4);
        fechaInicio.setTextColor(getContext().getColor(R.color.textBlack));
        fechaFin.setTextColor(getContext().getColor(R.color.textBlack));
        fechaFin.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
        fechaInicio.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
    }


    public RequestHolidaysColaboratorView(Context context) {
        super(context);
        initViews();
    }

    public RequestHolidaysColaboratorView(Context context, AttributeSet attrs) {
        super(context, attrs);
        initViews();
    }

    private void initViews() {
        //inflate(getContext(), R.layout.item_solicitud_vacaciones_colaborador, this);
        //ButterKnife.bind(this);
        binding = ItemSolicitudVacacionesColaboradorBinding.inflate(LayoutInflater.from(getContext()), this, true);
        imgColaborador = binding.imgColaborador;
        nameColaborator = binding.nameColaborator;
        layoutInicial = binding.layoutInicial;
        layoutFinal = binding.layoutFinal;
        fechaInicio = binding.fechaInicio;
        fechaFin = binding.fechaFin;
        diasVacaciones = binding.diasVacaciones;
        layoutTotalDays = binding.layoutTotalDays;
        markerSpliceLeft = binding.markerSpliceLeft;
        relativeLayout = binding.containerMain;

    }


    public void setDetailData(HolidayPeriod period,boolean showTotalDays){
        nameColaborator.setText(TextUtilities.capitalizeText(getContext(),period.getNom_empleado()));
        bindProfileImage(period);

        fechaInicio.setText(formatHolidayDateWithDay(period.getFec_ini()));
        fechaFin.setText(formatHolidayDateWithDay(period.getFec_fin()));

        layoutInicial.setVisibility(period.getFec_ini().isEmpty() ? GONE : VISIBLE);
        layoutFinal.setVisibility(period.getFec_fin().isEmpty() ? GONE : VISIBLE);

        layoutTotalDays.setVisibility(showTotalDays ? VISIBLE: GONE);


        if(period.getNum_dias() != null &&!period.getNum_dias().isEmpty()){
            diasVacaciones.setText(formatHolidayDays(period.getNum_dias()));
        }


        markerSpliceLeft.setBackgroundResource(period.getIdu_marca() == 1 ?  R.drawable.backgroud_circle_melon :  R.drawable.backgroud_circle_green);
        markerSpliceLeft.setVisibility(period.isShowMarker() ? VISIBLE : GONE);

    }

    private void bindProfileImage(HolidayPeriod period) {
        String cachedPhoto = ColaboratorHolidayRecyclerAdapter.getCachedPhotoForPerson(period.getPersonId());
        String photoValue = cachedPhoto != null ? cachedPhoto : period.getFotoperfil();
        AppUtilities.loadDynamicProfileImage(getContext(), photoValue, imgColaborador);
    }

    private String formatHolidayDays(String daysValue) {
        try {
            if (daysValue == null || daysValue.trim().isEmpty()) {
                return "";
            }

            String trimmedValue = daysValue.trim();
            String numericValue = trimmedValue.split(" ")[0].replace(",", ".");
            double totalDays = Double.parseDouble(numericValue);

            if (totalDays % 1 == 0) {
                int integerDays = (int) totalDays;
                return String.format("%d %s", integerDays, integerDays == 1 ? "día" : "días");
            }

            return trimmedValue.contains("día") ? trimmedValue : String.format("%s día", numericValue);
        } catch (Exception e) {
            return daysValue;
        }
    }

    private String formatHolidayDateWithDay(String date) {
        try {
            if (date == null || date.trim().isEmpty() || date.contains(",")) {
                return date;
            }

            String cleanDate = date.trim();
            if (cleanDate.contains("T")) {
                cleanDate = cleanDate.split("T")[0].trim();
            }

            String[] dateFormat = cleanDate.split("-");
            if (dateFormat.length != 3) {
                return date;
            }

            String formattedDate;
            if (dateFormat[0].trim().length() == 4) {
                formattedDate = String.format("%s-%s-%s", dateFormat[2], dateFormat[1], dateFormat[0]);
            } else {
                formattedDate = cleanDate;
            }
            return String.format("%s, %s",
                    TextUtilities.capitalizeText(getContext(), TextUtilities.getDayNameFromDate(formattedDate)),
                    formattedDate);
        } catch (Exception e) {
            return date;
        }
    }


}
