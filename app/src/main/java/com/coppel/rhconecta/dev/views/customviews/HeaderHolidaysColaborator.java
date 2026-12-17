package com.coppel.rhconecta.dev.views.customviews;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.HolidaysPeriodsResponse;
import com.coppel.rhconecta.dev.databinding.LayoutDetailHolidaysBinding;
import com.coppel.rhconecta.dev.views.utils.AppConstants;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.utils.TextUtilities;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class HeaderHolidaysColaborator extends RelativeLayout {

    private LayoutDetailHolidaysBinding binding;
    //@BindView(R.id.titleDetail)
    TextViewExpandableRightArrowHeader titleDetail;
    //@BindView(R.id.diasDecision)
    TextViewDetail diasDecision;
    //@BindView(R.id.diasPendientesAnterior)
    TextViewDetail diasPendientesAnterior;
    //@BindView(R.id.diasAdicionalesPendientes)
    TextViewDetail diasAdicionalesPendientes;
    //@BindView(R.id.diasAdicionalesRegistrados)
    TextViewDetail diasAdicionalesRegistrados;
    TextViewDetail diasAdicionalesNominaDirectivo;
    //@BindView(R.id.fechaPrimaVacacional)
    TextViewDetail fechaPrimaVacacional;
    //@BindView(R.id.imageView2)
    //@BindView(R.id.layoutDetail)
    LinearLayout layoutDetail;


    public HeaderHolidaysColaborator(Context context) {
        super(context);
        initViews();
    }

    public HeaderHolidaysColaborator(Context context, AttributeSet attrs) {
        super(context, attrs);
        initViews();
    }

    private void initViews() {
        //inflate(getContext(), R.layout.layout_detail_holidays, this);
        //ButterKnife.bind(this);

        binding = LayoutDetailHolidaysBinding.inflate(LayoutInflater.from(getContext()), this, true);
        titleDetail = binding.titleDetail;
        diasDecision = binding.diasDecision;
        diasPendientesAnterior = binding.diasPendientesAnterior;
        diasAdicionalesPendientes = binding.diasAdicionalesPendientes;
        diasAdicionalesRegistrados = binding.diasAdicionalesRegistrados;
        diasAdicionalesNominaDirectivo = binding.diasAdicionalesNominaDirectivo;
        fechaPrimaVacacional = binding.fechaPrimaVacacional;
        layoutDetail = binding.layoutDetail;

        titleDetail.setOnExpandableListener(new TextViewExpandableRightArrowHeader.OnExpandableListener() {
            @Override
            public void onClick() {
                if (titleDetail.isExpanded()) {
                    layoutDetail.setVisibility(View.VISIBLE);
                } else {
                    layoutDetail.setVisibility(View.GONE);
                }
            }
        });

    }


    public void setDetailData(HolidaysPeriodsResponse detailData) {
        HolidaysPeriodsResponse.Response response = detailData.getData().getResponse();
        titleDetail.setTitleTextSize(17);
        titleDetail.setValueTextSize(20);

        double holidayDaysTotal = response.getNum_diasvacaciones();

        String numHolidays = String.valueOf(holidayDaysTotal);
        if (holidayDaysTotal % 1 == 0) {
            numHolidays = numHolidays.substring(0, numHolidays.indexOf("."));
            numHolidays = String.valueOf(Integer.parseInt(numHolidays));
        }

        titleDetail.setTexts(getContext().getString(R.string.title_holidays_days), String.format("%s %s", numHolidays, getContext().getString(R.string.title_days)));

        diasDecision.setSingleLine(true);
        diasDecision.setGuideline73(0.70f);
        String daysDesition = String.valueOf(response.getNum_decision());
        if (response.getNum_decision() % 1 == 0) {
            daysDesition = daysDesition.substring(0, daysDesition.indexOf("."));
            daysDesition = String.valueOf(Integer.parseInt(daysDesition));
        }
        diasDecision.setTexts(getContext().getString(R.string.title_day_availables), String.format("%s %s", daysDesition, getContext().getString(R.string.title_days)));
        diasDecision.setTextsSize(12, 12);
        diasDecision.setStartTextColor(getContext().getResources().getColor(R.color.disable_text_color));
        diasDecision.setEndTextColor(getContext().getResources().getColor(R.color.colorTextGrayDark));

        //La etiqueta “Días Pendientes Año anterior” solo se mostrara si el campo num_decisionanterior es
        //mayor a 0.
        //if (response.getNum_decisionanterior() > 0) {
            diasPendientesAnterior.setVisibility(VISIBLE);
            diasPendientesAnterior.setGuideline73(0.70f);
            diasPendientesAnterior.setSingleLine(true);

            String daysPending = String.valueOf(response.getNum_decisionanterior());
            if (response.getNum_decisionanterior() % 1 == 0) {
                daysPending = daysPending.substring(0, daysPending.indexOf("."));
                daysPending = String.valueOf(Integer.parseInt(daysPending));
            }

            diasPendientesAnterior.setTexts(getContext().getString(R.string.title_days_pending_lastyear), String.format("%s %s", daysPending, getContext().getString(R.string.title_days)));
            diasPendientesAnterior.setTextsSize(12, 12);
            diasPendientesAnterior.setStartTextColor(getContext().getResources().getColor(R.color.disable_text_color));
            diasPendientesAnterior.setEndTextColor(getContext().getResources().getColor(R.color.colorTextGrayDark));

        /*} else {
            diasPendientesAnterior.setVisibility(GONE);
        }*/

        diasAdicionalesPendientes.setGuideline73(0.70f);
        diasAdicionalesPendientes.setSingleLine(true);

        String daysPendingAditional = String.valueOf(response.getNum_adicionales());
        if (response.getNum_adicionales() % 1 == 0) {
            daysPendingAditional = daysPendingAditional.substring(0, daysPendingAditional.indexOf("."));
            daysPendingAditional = String.valueOf(Integer.parseInt(daysPendingAditional));
        }

        diasAdicionalesPendientes.setTexts(getContext().getString(R.string.title_days_aditionals), String.format("%s %s", daysPendingAditional, getContext().getString(R.string.title_days)));
        diasAdicionalesPendientes.setTextsSize(12, 12);
        diasAdicionalesPendientes.setStartTextColor(getContext().getResources().getColor(R.color.disable_text_color));
        diasAdicionalesPendientes.setEndTextColor(getContext().getResources().getColor(R.color.colorTextGrayDark));

        diasAdicionalesRegistrados.setGuideline73(0.85f);
        diasAdicionalesRegistrados.setSingleLine(true);
        String daysRegisteredAditional = String.valueOf(response.getNum_adicionalesagregadas());
        if (response.getNum_adicionalesagregadas() % 1 == 0) {
            daysRegisteredAditional = daysRegisteredAditional.substring(0, daysRegisteredAditional.indexOf("."));
            daysRegisteredAditional = String.valueOf(Integer.parseInt(daysRegisteredAditional));
        }

        diasAdicionalesRegistrados.setTexts(getContext().getString(R.string.title_days_aditionals_register), String.format("%s %s", daysRegisteredAditional, getContext().getString(R.string.title_days)));
        diasAdicionalesRegistrados.setTextsSize(12, 12);
        diasAdicionalesRegistrados.setStartTextColor(getContext().getResources().getColor(R.color.disable_text_color));
        diasAdicionalesRegistrados.setEndTextColor(getContext().getResources().getColor(R.color.colorTextGrayDark));

        //if (response.getNum_diasdirectivos() >= 1) {
        //if(isUserExecutive()){
        if(response.getEmployeeCategory()){
            diasAdicionalesNominaDirectivo.setVisibility(VISIBLE);
            diasAdicionalesNominaDirectivo.setGuideline73(0.85f);
            diasAdicionalesNominaDirectivo.setSingleLine(true);
            String daysDirectivo = String.valueOf(response.getNum_diasdirectivos());
            if (response.getNum_diasdirectivos() % 1 == 0) {
                daysDirectivo = daysDirectivo.substring(0, daysDirectivo.indexOf("."));
                daysDirectivo = String.valueOf(Integer.parseInt(daysDirectivo));
            }
            diasAdicionalesNominaDirectivo.setTexts(getContext().getString(R.string.title_days_payroll_director), String.format("%s %s", daysDirectivo, getContext().getString(R.string.title_days)));
            diasAdicionalesNominaDirectivo.setTextsSize(12, 12);
            diasAdicionalesNominaDirectivo.setStartTextColor(getContext().getResources().getColor(R.color.disable_text_color));
            diasAdicionalesNominaDirectivo.setEndTextColor(getContext().getResources().getColor(R.color.colorTextGrayDark));
        } else {
            diasAdicionalesNominaDirectivo.setVisibility(GONE);
        }

        setDataHolidayBonus(response.getFec_primavacacional());

    }

    private boolean isUserExecutive() {
        String value = AppUtilities.getStringFromSharedPreferences(
                getContext(),
                AppConstants.SHARED_PREFERENCES_HOLIDAYS_EXECUTIVE
        );
        return Boolean.parseBoolean(value);
    }

    public void setDataHolidayBonus(String date) {
        fechaPrimaVacacional.setSingleLine(true);
        fechaPrimaVacacional.setGuideline73(0.47f);
        fechaPrimaVacacional.setTexts(getContext().getString(R.string.title_bonus_date), TextUtilities.formatDateSafe(date, "yyyy-MM-dd", "dd/MM/yyyy"));
        fechaPrimaVacacional.setTextsSize(12, 12);
        fechaPrimaVacacional.setGravityValue(Gravity.CENTER);
        int color = getContext().getResources().getColor(R.color.textBlack);
        fechaPrimaVacacional.setStartTextColor(color);
        fechaPrimaVacacional.setEndTextColor(color);
        fechaPrimaVacacional.txvTitle.setPadding(24, 0, 0, 0);
        fechaPrimaVacacional.txvValue.setPadding(0, 0, 24, 0);
    }

}
