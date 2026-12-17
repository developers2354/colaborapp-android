package com.coppel.rhconecta.dev.views.customviews;

import android.content.Context;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.widget.RelativeLayout;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.models.ExpenseAuthorizedDetail;
import com.coppel.rhconecta.dev.business.models.ExpenseAuthorizedResume;
import com.coppel.rhconecta.dev.databinding.LayoutGastosComrpobarBinding;
import com.coppel.rhconecta.dev.views.adapters.ExpenseCheckRecyclerAdapter;
import com.coppel.rhconecta.dev.views.utils.TextUtilities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

//import butterknife.BindView;
//import butterknife.ButterKnife;

public class GastosComprobar extends RelativeLayout {

    //@BindView(R.id.headerExpenses)
    HeaderTitlesExpensesList headerExpenses;
    //@BindView(R.id.rcvGastosComprobar)
    RecyclerView rcvGastosComprobar;
    //@BindView(R.id.totales)
    HeaderTitlesExpensesList totales;

    private boolean checkedIsNull;
    private boolean missingIsNull;

    private ExpenseAuthorizedDetail[] orderedExpenses = new ExpenseAuthorizedDetail[7];
    private HashMap<String,Integer> orderList = new HashMap<>();

    private LayoutGastosComrpobarBinding binding;

    public GastosComprobar(Context context) {
        super(context);
        initViews();
    }

    public GastosComprobar(Context context, AttributeSet attrs) {
        super(context, attrs);
        initViews();
    }

    private void initViews() {
        //inflate(getContext(), R.layout.layout_gastos_comrpobar, this);
        //ButterKnife.bind(this);
        binding = LayoutGastosComrpobarBinding.inflate(LayoutInflater.from(getContext()), this, true);
        headerExpenses = binding.headerExpenses;
        rcvGastosComprobar = binding.rcvGastosComprobar;
        totales = binding.totales;

        headerExpenses.setTitle1("Conceptos");
        headerExpenses.setTitle2("Autorizado");
        headerExpenses.setTitle3("Comprobado");
        headerExpenses.setTitle4("Faltante");

        headerExpenses.setWeightTitle(1,1f);
        headerExpenses.setWeightTitle(2,1f);
        headerExpenses.setWeightTitle(3,1f);
        headerExpenses.setWeightTitle(4,1f);

        headerExpenses.setGravityTitle1(Gravity.LEFT);
        headerExpenses.setGravityTitle2(Gravity.CENTER);
        headerExpenses.setGravityTitle3(Gravity.CENTER);
        headerExpenses.setGravityTitle4(Gravity.CENTER);

        initOrder();

        headerExpenses.setPaddingTitle4();
    }


    public void setTotales(ExpenseAuthorizedResume expenseAuthorizedResume) {
        totales.setTitle1("Total");
        totales.setTitle2(TextUtilities.getNumberInCurrencyFormat(
                Double.parseDouble( String.valueOf(expenseAuthorizedResume.getTotalAutorizado()))));

        //Comprobados
        totales.setTitle3(checkedIsNull ? "-" : TextUtilities.getNumberInCurrencyFormat(
                Double.parseDouble( String.valueOf(expenseAuthorizedResume.getTotalComprobado()))));

        if(checkedIsNull){
            totales.setGravityTitle3(Gravity.CENTER);
            headerExpenses.setGravityTitle3(Gravity.CENTER);
        }

        //Faltantes
        totales.setTitle4(missingIsNull ? "-" : TextUtilities.getNumberInCurrencyFormat(
                Double.parseDouble( String.valueOf(expenseAuthorizedResume.getImp_totalFaltante()))));

        if(missingIsNull){
            totales.setGravityTitle4(Gravity.CENTER);
            headerExpenses.setGravityTitle4(Gravity.CENTER);
        }

        totales.setFontTitle1(ResourcesCompat.getFont(getContext(), R.font.lineto_circular_pro_bold));
        totales.setFontTitle2(ResourcesCompat.getFont(getContext(), R.font.lineto_circular_pro_bold));
        totales.setFontTitle3(ResourcesCompat.getFont(getContext(), R.font.lineto_circular_pro_bold));
        totales.setFontTitle4(ResourcesCompat.getFont(getContext(), R.font.lineto_circular_pro_bold));

        totales.setSizeTitle1(10);
        totales.setSizeTitle2(10);
        totales.setSizeTitle3(10);
        totales.setSizeTitle4(10);

        totales.setWeightTitle(1,1f);
        totales.setWeightTitle(2,1f);
        totales.setWeightTitle(3,1f);
        totales.setWeightTitle(4,1f);
        totales.setPaddingTitle4(18);

        totales.setColorTitle1(R.color.colorBackgroundCoppelNegro);
        totales.setColorTitle2(R.color.colorBackgroundCoppelNegro);
        totales.setColorTitle3(R.color.colorBackgroundCoppelNegro);
        totales.setColorTitle4(R.color.colorBackgroundCoppelNegro);

        totales.setGravityTitle1(Gravity.LEFT);
        totales.setGravityTitle2(Gravity.CENTER);
        totales.setGravityTitle3(Gravity.CENTER);
        totales.setGravityTitle4(Gravity.CENTER);
    }

    public void setDataRecyclerView(List<ExpenseAuthorizedDetail> expenseAuthorizedDetails){

        rcvGastosComprobar.setHasFixedSize(true);
        rcvGastosComprobar.setLayoutManager(new LinearLayoutManager(getContext()));

        List<ExpenseAuthorizedDetail> expenseAuthorizedSorted = new ArrayList<>();

        for(ExpenseAuthorizedDetail expense : expenseAuthorizedDetails){

            if(orderList.containsKey(expense.getDes_tipoGasto().toUpperCase())){
                orderedExpenses[orderList.get(expense.getDes_tipoGasto().toUpperCase())] = expense;
            }
        }

        for(ExpenseAuthorizedDetail expense : orderedExpenses){

            if(expense !=null){
                expenseAuthorizedSorted.add(expense);
            }

        }



        ExpenseCheckRecyclerAdapter expenseCheckRecyclerAdapter = new ExpenseCheckRecyclerAdapter(expenseAuthorizedSorted,checkedIsNull,missingIsNull);
        rcvGastosComprobar.setAdapter(expenseCheckRecyclerAdapter);

    }

    private void initOrder(){
        orderList.put("AVION",0);
        orderList.put("TRANSPORTE",1);
        orderList.put("HOSPEDAJE",2);
        orderList.put("ALIMENTACION",3);
        orderList.put("TAXIS",4);
        orderList.put("LAVANDERIA",5);
        orderList.put("OTROS",6 );
    }

    public void setCheckedIsNull(boolean checkedIsNull) {
        this.checkedIsNull = checkedIsNull;
    }

    public void setMissingIsNull(boolean missingIsNull) {
        this.missingIsNull = missingIsNull;
    }
}
