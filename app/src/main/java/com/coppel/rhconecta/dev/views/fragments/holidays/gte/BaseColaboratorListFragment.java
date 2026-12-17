package com.coppel.rhconecta.dev.views.fragments.holidays.gte;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.coppel.rhconecta.dev.R;
import com.coppel.rhconecta.dev.business.interfaces.IServicesContract;
import com.coppel.rhconecta.dev.business.models.CatalogueData;
import com.coppel.rhconecta.dev.business.models.Center;
import com.coppel.rhconecta.dev.business.models.CentersHolidayResponse;
import com.coppel.rhconecta.dev.business.models.ColaboratorHoliday;
import com.coppel.rhconecta.dev.business.models.HolidayRequestData;
import com.coppel.rhconecta.dev.business.models.HolidayEmployeePhotoResponse;
import com.coppel.rhconecta.dev.business.models.HolidaysColaboratorsResponse;
import com.coppel.rhconecta.dev.business.presenters.CoppelServicesPresenter;
import com.coppel.rhconecta.dev.business.utils.ServicesError;
import com.coppel.rhconecta.dev.business.utils.ServicesRequestType;
import com.coppel.rhconecta.dev.business.utils.ServicesResponse;
import com.coppel.rhconecta.dev.views.activities.VacacionesActivity;
import com.coppel.rhconecta.dev.views.adapters.ColaboratorHolidayRecyclerAdapter;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentCenter;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentEstatus;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentGetDocument;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentLoader;
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentWarning;
import com.coppel.rhconecta.dev.views.utils.AppUtilities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.GET_CENTERS;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.GET_COLABORATORS;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.SEARCH_COLABORATORS;
import static com.coppel.rhconecta.dev.business.Enums.HolidaysType.GET_COLABORATOR_PHOTO;
import static com.coppel.rhconecta.dev.views.dialogs.DialogFragmentGetDocument.MSG_HOLIDAYS_WARNING;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_ID;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_NUM_COLABORADOR;
import static com.coppel.rhconecta.dev.views.utils.AppConstants.SHARED_PREFERENCES_TOKEN;

/**
 * Base fragment that encapsulates the shared collaborator-list logic used by both
 * {@link com.coppel.rhconecta.dev.views.fragments.holidays.gte.holidaysrequest.HolidayRequestListFragment}
 * and
 * {@link com.coppel.rhconecta.dev.views.fragments.holidays.gte.aditionaldays.HolidayAditionalDayListFragment}.
 *
 * <p>Subclasses must implement:
 * <ul>
 *   <li>{@link #inflateContentView(LayoutInflater, ViewGroup)} – inflate the specific layout and
 *       return the root {@link View}.</li>
 *   <li>{@link #getToolbarTitleResId()} – return the string resource id for the toolbar title.</li>
 *   <li>{@link #onColaboratorSelected(ColaboratorHoliday)} – handle the item-click event.</li>
 * </ul>
 */
public abstract class BaseColaboratorListFragment extends Fragment
        implements View.OnClickListener,
        IServicesContract.View,
        ColaboratorHolidayRecyclerAdapter.OnRequestSelectedClickListener,
        ColaboratorHolidayRecyclerAdapter.OnEmployeePhotoRequestListener,
        DialogFragmentCenter.OnButonOptionClick,
        DialogFragmentWarning.OnOptionClick,
        DialogFragmentGetDocument.OnButtonClickListener {

    // ── Views ────────────────────────────────────────────────────────────────
    protected EditText edtSearch;
    protected RelativeLayout seleccionCentroLayout;
    protected TextView centro;
    protected RecyclerView rcvSolicitudes;

    // ── State ────────────────────────────────────────────────────────────────
    protected AppCompatActivity parent;
    protected CoppelServicesPresenter coppelServicesPresenter;
    protected List<ColaboratorHoliday> colaboratorHolidays;
    private final Map<String, ColaboratorHoliday> collaboratorIdentityByNumber = new HashMap<>();
    protected ColaboratorHolidayRecyclerAdapter colaboratorHolidayRecyclerAdapter;
    protected CentersHolidayResponse centersResponse;
    protected Center centerSelected;
    protected String searchName = "";
    protected boolean doSearch;
    protected boolean EXPIRED_SESSION;
    protected long mLastClickTime = 0;

    // ── Dialogs ──────────────────────────────────────────────────────────────
    private DialogFragmentGetDocument dialogFragmentGetDocument;
    private DialogFragmentCenter dialogFragmentCenter;
    private DialogFragmentEstatus dialogFragmentEstatus;
    private DialogFragmentLoader dialogFragmentLoader;
    private DialogFragmentWarning dialogFragmentWarning;

    // ── Abstract hooks ───────────────────────────────────────────────────────

    /**
     * Inflate the fragment-specific layout and bind the shared view references
     * ({@link #edtSearch}, {@link #seleccionCentroLayout}, {@link #centro},
     * {@link #rcvSolicitudes}) before returning the root view.
     */
    protected abstract View inflateContentView(LayoutInflater inflater, ViewGroup container);

    /** String resource id for the toolbar title shown when this fragment is active. */
    protected abstract int getToolbarTitleResId();

    /**
     * Called when the user taps a collaborator row.
     * Subclasses forward the event to the host activity with the appropriate bundle key.
     */
    protected abstract void onColaboratorSelected(ColaboratorHoliday colaboratorHoliday);

    /**
     * true: la búsqueda por nombre usa GET /team/data (query), con las reglas de Solicitudes:
     * incluye las escaladas al N+2 y excluye al propio usuario (RF27). false: /workers/search.
     */
    protected boolean usesTeamDataSearch() {
        return false;
    }

    // ── Fragment lifecycle ───────────────────────────────────────────────────

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflateContentView(inflater, container);

        setHasOptionsMenu(true);
        seleccionCentroLayout.setOnClickListener(this);

        if (getActivity() instanceof VacacionesActivity) {
            parent = (VacacionesActivity) getActivity();
            ((VacacionesActivity) parent).setToolbarTitle(getString(getToolbarTitleResId()));
        }

        coppelServicesPresenter = new CoppelServicesPresenter(this, parent);
        rcvSolicitudes.setHasFixedSize(true);
        rcvSolicitudes.setLayoutManager(new LinearLayoutManager(getContext()));
        colaboratorHolidays = new ArrayList<>();
        colaboratorHolidayRecyclerAdapter =
                new ColaboratorHolidayRecyclerAdapter(getActivity(), colaboratorHolidays);
        colaboratorHolidayRecyclerAdapter.setOnRequestSelectedClickListener(this);
        colaboratorHolidayRecyclerAdapter.setOnEmployeePhotoRequestListener(this);
        rcvSolicitudes.setAdapter(colaboratorHolidayRecyclerAdapter);

        edtSearch.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        edtSearch.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    performSearch(edtSearch.getText().toString());
                    return true;
                }
                return false;
            }
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().length() == 0) {
                    // Al borrar el texto se limpia el filtro y se recarga la lista del centro, aunque se
                    // venga de consultar a un colaborador (antes el filtro anterior quedaba pegado).
                    if (doSearch || !isEmpty(searchName)) {
                        searchName = "";
                        getColaborators(centerSelected != null ? centerSelected.getDepartmentId() : -1, searchName);
                    }
                } else {
                    doSearch = true;
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        getCenters();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            parent.onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ── Click handling ───────────────────────────────────────────────────────

    @Override
    public void onClick(View view) {
        if (SystemClock.elapsedRealtime() - mLastClickTime < 1200) return;
        mLastClickTime = SystemClock.elapsedRealtime();

        if (view == seleccionCentroLayout) {
            if (centersResponse == null) {
                getCenters();
            } else {
                showCenters(centersResponse.getData().getResponse().getCentros());
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
    }

    // ── IServicesContract.View ───────────────────────────────────────────────

    @Override
    public void showResponse(ServicesResponse response) {
        switch (response.getType()) {
            case ServicesRequestType.HOLIDAYS:
                if (response.getResponse() instanceof CentersHolidayResponse) {
                    centersResponse = (CentersHolidayResponse) response.getResponse();
                    if (centersResponse.getData().getResponse().getCentros() != null
                            && !centersResponse.getData().getResponse().getCentros().isEmpty()) {
                        centerSelected = centersResponse.getData().getResponse().getCentros().get(0);
                        centro.setText(centersResponse.getData().getResponse().getCentros().get(0).getNom_centro());
                        if (centersResponse.getData().getResponse().getCentros().size() == 1) {
                            seleccionCentroLayout.setEnabled(false);
                            seleccionCentroLayout.setClickable(false);
                        }
                    }
                    if (centersResponse.getData().getResponse().getClv_mensaje() == 1) {
                        showWarningDialog(centersResponse.getData().getResponse().getDes_mensaje());
                    }
                    getColaborators(centerSelected != null ? centerSelected.getDepartmentId() : -1, searchName);
                }
                if (response.getResponse() instanceof HolidaysColaboratorsResponse) {
                    HolidaysColaboratorsResponse colaboratorsResponse =
                            (HolidaysColaboratorsResponse) response.getResponse();
                    colaboratorHolidays.clear();
                    if (colaboratorsResponse.getData().getResponse().getClv_mensaje() == 1) {
                        showSuccessDialog(MSG_HOLIDAYS_WARNING,
                                colaboratorsResponse.getData().getResponse().getDes_mensaje(), "");
                    } else if (colaboratorsResponse.getData().getResponse().getClv_mensaje() == 0) {
                        // RF27: nadie ve (ni autoriza) su propia solicitud; la de un suplente se escala al N+2.
                        String ownPersonId = usesTeamDataSearch()
                                ? AppUtilities.getStringFromSharedPreferences(getActivity(), SHARED_PREFERENCES_HOLIDAYS_PERSON_ID)
                                : null;
                        for (ColaboratorHoliday collaborator : colaboratorsResponse.getData().getResponse().getEmpleados()) {
                            if (!isEmpty(ownPersonId) && ownPersonId.trim().equals(collaborator.getPersonId())) {
                                continue;
                            }
                            restoreAndCacheCollaboratorIdentity(collaborator);
                            colaboratorHolidays.add(collaborator);
                        }
                    }
                    colaboratorHolidayRecyclerAdapter.notifyDataSetChanged();
                } else if (response.getResponse() instanceof HolidayEmployeePhotoResponse) {
                    HolidayEmployeePhotoResponse photo = (HolidayEmployeePhotoResponse) response.getResponse();
                    if (photo.getData() != null && photo.getData().getResponse() != null) {
                        colaboratorHolidayRecyclerAdapter.updatePhotoForPerson(
                                photo.getData().getResponse().getPersonId(), photo.getData().getResponse().getPhoto());
                    }
                }
                break;
        }
    }

    @Override
    public void showError(ServicesError coppelServicesError) {
        if (coppelServicesError.getMessage() != null) {
            switch (coppelServicesError.getType()) {
                case ServicesRequestType.HOLIDAYS:
                    showWarningDialog(coppelServicesError.getMessage());
                    break;
                case ServicesRequestType.INVALID_TOKEN:
                    EXPIRED_SESSION = true;
                    showWarningDialog(getString(R.string.expired_session));
                    break;
            }
        }
    }

    @Override
    public void showProgress() {
        dialogFragmentLoader = new DialogFragmentLoader();
        dialogFragmentLoader.show(parent.getSupportFragmentManager(), DialogFragmentLoader.TAG);
    }

    @Override
    public void hideProgress() {
        if (dialogFragmentLoader != null) dialogFragmentLoader.close();
    }

    // ── DialogFragmentGetDocument.OnButtonClickListener ──────────────────────

    @Override
    public void onSend(String email) {
    }

    @Override
    public void onAccept() {
        dialogFragmentGetDocument.close();
    }

    // ── DialogFragmentWarning.OnOptionClick ──────────────────────────────────

    @Override
    public void onLeftOptionClick() {
        dialogFragmentWarning.close();
    }

    @Override
    public void onRightOptionClick() {
        if (EXPIRED_SESSION) {
            AppUtilities.closeApp(parent);
        } else {
            dialogFragmentWarning.close();
            getActivity().onBackPressed();
        }
    }

    // ── DialogFragmentCenter.OnButonOptionClick ──────────────────────────────

    @Override
    public void onLeftOptionStateClick() {
        if (dialogFragmentCenter != null && dialogFragmentCenter.isVisible())
            dialogFragmentCenter.close();
        else if (dialogFragmentEstatus != null && dialogFragmentEstatus.isVisible())
            dialogFragmentEstatus.close();
    }

    @Override
    public void onRightOptionStateClick(Center data) {
        if (data != null) {
            centerSelected = data;
            dialogFragmentCenter.close();
            centro.setText(centerSelected.getNom_centro());
            getColaborators(centerSelected.getDepartmentId(), searchName);
        }
    }

    // ── ColaboratorHolidayRecyclerAdapter.OnRequestSelectedClickListener ─────

    @Override
    public void onRequestSelectedClick(ColaboratorHoliday colaboratorHoliday) {
        doSearch = false;
        restoreAndCacheCollaboratorIdentity(colaboratorHoliday);
        onColaboratorSelected(colaboratorHoliday);
    }

    private void restoreAndCacheCollaboratorIdentity(ColaboratorHoliday collaborator) {
        if (collaborator == null || isEmpty(collaborator.getNum_empleado())) {
            return;
        }

        String employeeNumber = collaborator.getNum_empleado().trim();
        ColaboratorHoliday cachedCollaborator = collaboratorIdentityByNumber.get(employeeNumber);
        if (cachedCollaborator != null) {
            if (isEmpty(collaborator.getPersonId())) {
                collaborator.setPersonId(cachedCollaborator.getPersonId());
            }
            if (isEmpty(collaborator.getAssignmentId())) {
                collaborator.setAssignmentId(cachedCollaborator.getAssignmentId());
            }
            if (isEmpty(collaborator.getAssignmentNumber())) {
                collaborator.setAssignmentNumber(cachedCollaborator.getAssignmentNumber());
            }
            if (isEmpty(collaborator.getLegalEntityId())) {
                collaborator.setLegalEntityId(cachedCollaborator.getLegalEntityId());
            }
        }

        if (!isEmpty(collaborator.getPersonId())) {
            collaboratorIdentityByNumber.put(employeeNumber, collaborator);
        }
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    @Override
    public void onEmployeePhotoRequest(ColaboratorHoliday colaboratorHoliday) {
        if (colaboratorHoliday == null || colaboratorHoliday.getPersonId() == null || colaboratorHoliday.getPersonId().isEmpty()) {
            return;
        }

        String token = AppUtilities.getStringFromSharedPreferences(getActivity(),SHARED_PREFERENCES_TOKEN);
        HolidayRequestData holidayRequestData = new HolidayRequestData(GET_COLABORATOR_PHOTO, 20);
        holidayRequestData.setPersonId(colaboratorHoliday.getPersonId());
        coppelServicesPresenter.getHolidaysSilently(holidayRequestData,token);
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private void performSearch(String search) {
        if (SystemClock.elapsedRealtime() - mLastClickTime < 1000) return;
        mLastClickTime = SystemClock.elapsedRealtime();

        if (search != null && !search.isEmpty()) {
            edtSearch.clearFocus();
            InputMethodManager in =
                    (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
            in.hideSoftInputFromWindow(edtSearch.getWindowToken(), 0);
            searchName = search;
            getColaborators(centerSelected != null ? centerSelected.getDepartmentId() : -1, searchName);
        }
    }

    private void showCenters(List<Center> centers) {
        CatalogueData statesData = new CatalogueData();
        statesData.setData(centers);
        dialogFragmentCenter = DialogFragmentCenter.newInstance(
                statesData, R.layout.dialog_fragment_scheduledata);
        dialogFragmentCenter.setOnButtonClickListener(this);
        dialogFragmentCenter.show(parent.getSupportFragmentManager(), DialogFragmentCenter.TAG);
    }

    private void showSuccessDialog(int type, String title, String content) {
        dialogFragmentGetDocument = new DialogFragmentGetDocument();
        dialogFragmentGetDocument.setContentText(title);
        dialogFragmentGetDocument.setMsgText(content);
        dialogFragmentGetDocument.setType(type, parent);
        dialogFragmentGetDocument.setOnButtonClickListener(this);
        dialogFragmentGetDocument.show(
                parent.getSupportFragmentManager(), DialogFragmentGetDocument.TAG);
    }

    private void showWarningDialog(String message) {
        dialogFragmentWarning = new DialogFragmentWarning();
        dialogFragmentWarning.setSinlgeOptionData(
                getString(R.string.attention), message, getString(R.string.accept));
        dialogFragmentWarning.setOnOptionClick(this);
        dialogFragmentWarning.show(parent.getSupportFragmentManager(), DialogFragmentWarning.TAG);
    }

    protected void getCenters() {
        String numGte = AppUtilities.getStringFromSharedPreferences(
                getActivity(), SHARED_PREFERENCES_NUM_COLABORADOR);
        String token = AppUtilities.getStringFromSharedPreferences(
                getActivity(), SHARED_PREFERENCES_TOKEN);
        HolidayRequestData holidayRequestData = new HolidayRequestData(GET_CENTERS, 6);
        holidayRequestData.setNum_gerente(Integer.parseInt(numGte));
        coppelServicesPresenter.getHolidays(holidayRequestData, token);
    }

    protected void getColaborators(long centerSelectedId, String search) {
        String numGte = AppUtilities.getStringFromSharedPreferences(
                getActivity(), SHARED_PREFERENCES_NUM_COLABORADOR);
        String token = AppUtilities.getStringFromSharedPreferences(
                getActivity(), SHARED_PREFERENCES_TOKEN);
        boolean searchByWorkers = !usesTeamDataSearch() && search != null && !search.trim().isEmpty();
        HolidayRequestData holidayRequestData = new HolidayRequestData(
                searchByWorkers ? SEARCH_COLABORATORS : GET_COLABORATORS, 7);
        holidayRequestData.setNum_gerente(Integer.parseInt(numGte));
        holidayRequestData.setClv_estatus(-1);
        holidayRequestData.setNum_centro(centerSelectedId);
        holidayRequestData.setNom_empleado(search);
        holidayRequestData.setIncludeEscalated(usesTeamDataSearch());
        coppelServicesPresenter.getHolidays(holidayRequestData, token);
    }
}
