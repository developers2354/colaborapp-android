package com.coppel.rhconecta.dev.views.customviews;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.ColaboratorHoliday;
import com.coppel.rhconecta.dev.business.models.HolidaysPeriodsResponse;
import com.coppel.rhconecta.dev.databinding.LayoutColaboratorHeaderHolidaysBinding;
import com.coppel.rhconecta.dev.views.utils.AppConstants;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;
import com.coppel.rhconecta.dev.views.utils.TextUtilities;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class HeaderHolidaysColaboratorGte extends RelativeLayout {

    //@BindView(R.id.imgColaborador)
    CircleImageView imgColaborador;
    //@BindView(R.id.nameColaborator)
    TextView nameColaborator;
    //@BindView(R.id.vacacionesAgendadas)
    TextViewDetail vacacionesAgendadas;
    //@BindView(R.id.vacacionesAutorizadas)
    TextViewDetail vacacionesAutorizadas;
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
    //@BindView(R.id.layoutDetail)
    LinearLayout layoutDetail;

    private LayoutColaboratorHeaderHolidaysBinding binding;

    public HeaderHolidaysColaboratorGte(Context context) {
        super(context);
        initViews();
    }

    public HeaderHolidaysColaboratorGte(Context context, AttributeSet attrs) {
        super(context, attrs);
        initViews();
    }

    private void initViews() {
        //inflate(getContext(), R.layout.layout_colaborator_header_holidays, this);
        //ButterKnife.bind(this);

        binding = LayoutColaboratorHeaderHolidaysBinding.inflate(LayoutInflater.from(getContext()), this, true);

        imgColaborador = binding.imgColaborador;
        nameColaborator = binding.nameColaborator;
        vacacionesAgendadas = binding.vacacionesAgendadas;
        vacacionesAutorizadas = binding.vacacionesAutorizadas;
        titleDetail = binding.titleDetail;
        diasDecision = binding.diasDecision;
        diasPendientesAnterior = binding.diasPendientesAnterior;
        diasAdicionalesPendientes = binding.diasAdicionalesPendientes;
        diasAdicionalesRegistrados = binding.diasAdicionalesRegistrados;
        diasAdicionalesNominaDirectivo = binding.diasAdicionalesNominaDirectivo;
        fechaPrimaVacacional = binding.fechaPrimaVacacional;
        layoutDetail = binding.layoutDetail;
        fechaPrimaVacacional.setVisibility(GONE);

        vacacionesAgendadas.hideDivider();
        vacacionesAutorizadas.hideDivider();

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


    private Integer scheduledOriginalTopMargin;

    private static String formatDays(double days) {
        String number = days % 1 == 0 ? String.valueOf((long) days) : String.valueOf(days);
        return String.format("%s %s", number, days == 1 ? "día" : "días");
    }

    public void setDetailData(ColaboratorHoliday colaborator, HolidaysPeriodsResponse detailData) {
        HolidaysPeriodsResponse.Response response = detailData.getData().getResponse();
        setColaboratorData(colaborator);

        // El header se reutiliza al recargar (ej. despues de autorizar/rechazar): cada contador se
        // actualiza o se oculta, para que no se quede el valor anterior cuando llega a 0.
        MarginLayoutParams scheduledMargins = (MarginLayoutParams) vacacionesAgendadas.getLayoutParams();
        if (scheduledOriginalTopMargin == null) {
            scheduledOriginalTopMargin = scheduledMargins.topMargin;
        }

        if (response.getNum_diasporautorizar() > 0) {
            vacacionesAutorizadas.setTexts(getContext().getString(R.string.holidays_to_authorized),
                    formatDays(response.getNum_diasporautorizar()));

            vacacionesAutorizadas.setStartTextColor(getContext().getResources().getColor(R.color.textBlack));
            vacacionesAutorizadas.setEndTextColor(getContext().getResources().getColor(R.color.textBlack));
            vacacionesAutorizadas.setGuideline73(0.79f);
            vacacionesAutorizadas.setSingleLine(true);
            vacacionesAgendadas.setGuideline73(0.79f);
            vacacionesAgendadas.setSingleLine(true);
            vacacionesAutorizadas.setVisibility(VISIBLE);

           /* RelativeLayout.LayoutParams lp = new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(20, 20, 20, 0);
            vacacionesAgendadas.setLayoutParams(lp);
*/
            scheduledMargins.setMargins(scheduledMargins.leftMargin,
                    -40,
                    scheduledMargins.rightMargin,
                    scheduledMargins.bottomMargin);
        } else {
            vacacionesAutorizadas.setVisibility(GONE);
            scheduledMargins.setMargins(scheduledMargins.leftMargin,
                    scheduledOriginalTopMargin,
                    scheduledMargins.rightMargin,
                    scheduledMargins.bottomMargin);
        }
        vacacionesAgendadas.setLayoutParams(scheduledMargins);

        if (response.getNum_diasautorizados() > 0) {
            // Antes se truncaba con el % 1 de num_diasvacaciones: 2.5 dias se mostraba como 2.
            vacacionesAgendadas.setTexts(getContext().getString(R.string.holidays_scheduled),
                    formatDays(response.getNum_diasautorizados()));
            vacacionesAgendadas.setStartTextColor(getContext().getResources().getColor(R.color.textBlack));
            vacacionesAgendadas.setEndTextColor(getContext().getResources().getColor(R.color.textBlack));
            vacacionesAgendadas.setVisibility(VISIBLE);
        } else {
            vacacionesAgendadas.setVisibility(GONE);
        }
        titleDetail.hideDivider(true);

        double holidayDaysTotal = response.getNum_diasvacaciones();

        String numHolidays = String.valueOf(holidayDaysTotal);
        if (holidayDaysTotal % 1 == 0) {
            numHolidays = numHolidays.substring(0, numHolidays.indexOf("."));
            numHolidays = String.valueOf(Integer.parseInt(numHolidays));
        }

        titleDetail.setTexts(getContext().getString(R.string.title_holidays_days), String.format("%s %s", numHolidays, getContext().getString(R.string.title_days)));

        diasDecision.setSingleLine(true);
        diasDecision.hideDivider();
        diasDecision.setGuideline73(0.79f);
        String daysDesition = String.valueOf(response.getNum_decision());
        if (response.getNum_decision() % 1 == 0) {
            daysDesition = daysDesition.substring(0, daysDesition.indexOf("."));
            daysDesition = String.valueOf(Integer.parseInt(daysDesition));
        }
        diasDecision.setTexts(getContext().getString(R.string.title_day_availables), String.format("%s %s", daysDesition, getContext().getString(R.string.title_days)));
        diasDecision.setStartTextColor(getContext().getResources().getColor(R.color.textBlack));
        diasDecision.setEndTextColor(getContext().getResources().getColor(R.color.textBlack));
        //La etiqueta “Días Pendientes Año anterior” solo se mostrara si el campo num_decisionanterior es
        //mayor a 0.
        //if (response.getNum_decisionanterior() > 0) {
            diasPendientesAnterior.setVisibility(VISIBLE);
            diasPendientesAnterior.setGuideline73(0.79f);
            diasPendientesAnterior.setSingleLine(true);
            String daysPending = String.valueOf(response.getNum_decisionanterior());
            if (response.getNum_decisionanterior() % 1 == 0) {
                daysPending = daysPending.substring(0, daysPending.indexOf("."));
                daysPending = String.valueOf(Integer.parseInt(daysPending));
            }

            diasPendientesAnterior.setTexts(getContext().getString(R.string.title_days_pending_lastyear), String.format("%s %s", daysPending, getContext().getString(R.string.title_days)));
            diasAdicionalesPendientes.setGuideline73(0.79f);
            diasPendientesAnterior.hideDivider();
            diasPendientesAnterior.setStartTextColor(getContext().getResources().getColor(R.color.textBlack));
            diasPendientesAnterior.setEndTextColor(getContext().getResources().getColor(R.color.textBlack));

        /*} else {
            diasPendientesAnterior.setVisibility(GONE);
        }*/

        diasAdicionalesPendientes.setGuideline73(0.79f);
        diasAdicionalesPendientes.setSingleLine(true);

        String daysPendingAditional = String.valueOf(response.getNum_adicionales());
        if (response.getNum_adicionales() % 1 == 0) {
            daysPendingAditional = daysPendingAditional.substring(0, daysPendingAditional.indexOf("."));
            daysPendingAditional = String.valueOf(Integer.parseInt(daysPendingAditional));
        }

        diasAdicionalesPendientes.setTexts(getContext().getString(R.string.title_days_aditionals), String.format("%s %s", daysPendingAditional, getContext().getString(R.string.title_days)));
        diasAdicionalesPendientes.hideDivider();
        diasAdicionalesPendientes.setStartTextColor(getContext().getResources().getColor(R.color.textBlack));
        diasAdicionalesPendientes.setEndTextColor(getContext().getResources().getColor(R.color.textBlack));

        diasAdicionalesRegistrados.setGuideline73(0.60f);
        diasAdicionalesRegistrados.setSingleLine(false);
        String daysRegisteredAditional = String.valueOf(response.getNum_adicionalesagregadas());
        if (response.getNum_adicionalesagregadas() % 1 == 0) {
            daysRegisteredAditional = daysRegisteredAditional.substring(0, daysRegisteredAditional.indexOf("."));
            daysRegisteredAditional = String.valueOf(Integer.parseInt(daysRegisteredAditional));
        }

        diasAdicionalesRegistrados.setTexts(getContext().getString(R.string.title_days_aditionals_register), String.format("%s %s", daysRegisteredAditional, getContext().getString(R.string.title_days)));
        diasAdicionalesRegistrados.hideDivider();
        diasAdicionalesRegistrados.setStartTextColor(getContext().getResources().getColor(R.color.textBlack));
        diasAdicionalesRegistrados.setEndTextColor(getContext().getResources().getColor(R.color.textBlack));




        //if (response.getNum_diasdirectivos() >= 1) {
        //if(isUserExecutive()){
        if(response.getEmployeeCategory()){
            diasAdicionalesNominaDirectivo.setVisibility(VISIBLE);
            String daysDirectivo = String.valueOf(response.getNum_diasdirectivos());
            if (response.getNum_diasdirectivos() % 1 == 0) {
                daysDirectivo = daysDirectivo.substring(0, daysDirectivo.indexOf("."));
                daysDirectivo = String.valueOf(Integer.parseInt(daysDirectivo));
            }
            diasAdicionalesNominaDirectivo.setGuideline73(0.60f);
            diasAdicionalesNominaDirectivo.setSingleLine(false);
            diasAdicionalesNominaDirectivo.setTexts(getContext().getString(R.string.title_days_payroll_director), String.format("%s %s", daysDirectivo, getContext().getString(R.string.title_days)));
            diasAdicionalesNominaDirectivo.hideDivider();
            diasAdicionalesNominaDirectivo.setStartTextColor(getContext().getResources().getColor(R.color.textBlack));
            diasAdicionalesNominaDirectivo.setEndTextColor(getContext().getResources().getColor(R.color.textBlack));
        } else {
            diasAdicionalesNominaDirectivo.setVisibility(GONE);
        }

    }

    private boolean isUserExecutive() {
        String value = AppUtilities.getStringFromSharedPreferences(
                getContext(),
                AppConstants.SHARED_PREFERENCES_HOLIDAYS_EXECUTIVE
        );
        return Boolean.parseBoolean(value);
    }

    public void setColaboratorData(ColaboratorHoliday colaborator) {
        if (colaborator == null) {
            return;
        }

        nameColaborator.setText(TextUtilities.capitalizeText(getContext(), colaborator.getNom_empleado()));
        AppUtilities.loadDynamicProfileImage(getContext(), colaborator.getFotoperfil(), imgColaborador);
    }


}
