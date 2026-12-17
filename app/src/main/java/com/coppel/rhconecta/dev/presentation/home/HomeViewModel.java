package com.coppel.rhconecta.dev.presentation.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.coppel.rhconecta.dev.data.home.HomeRepository;
import com.coppel.rhconecta.dev.domain.common.UseCase;
import com.coppel.rhconecta.dev.domain.common.failure.Failure;
import com.coppel.rhconecta.dev.domain.home.entity.Badge;
import com.coppel.rhconecta.dev.domain.home.entity.Banner;
import com.coppel.rhconecta.dev.domain.home.entity.Convencion;
import com.coppel.rhconecta.dev.domain.home.entity.HomeInformation;
import com.coppel.rhconecta.dev.domain.home.use_case.GetMainInformationUseCase;
import com.coppel.rhconecta.dev.presentation.common.view_model.ProcessStatus;

import java.util.List;
import java.util.Map;

import javax.inject.Inject;

/* */
public class HomeViewModel {

    // Use cases
    @Inject
    GetMainInformationUseCase getMainInformationUseCase;

    // Observables
    private MutableLiveData<ProcessStatus> loadMainInformationProcessStatus = new MutableLiveData<>();
    
    // Values
    private HomeInformation homeInformation;
    public Failure failure;

    /**
     *
     *
     */
    @Inject HomeViewModel() { }

    /**
     *
     *
     */
    void loadMainInformation() {
        loadMainInformationProcessStatus.postValue(ProcessStatus.LOADING);
        getMainInformationUseCase.run(UseCase.None.getInstance(), result ->
                result.fold(this::onLoadMainInformationFailure, this::onLoadMainInformationRight)
        );
    }

    /* */
    private void onLoadMainInformationFailure(Failure failure){
        this.failure = failure;
        loadMainInformationProcessStatus.postValue(ProcessStatus.FAILURE);
    }

    /* */
    private void onLoadMainInformationRight(HomeInformation homeInformation){
        this.homeInformation = homeInformation;
        loadMainInformationProcessStatus.postValue(ProcessStatus.COMPLETED);
    }

    /**
     *
     *
     */
    LiveData<ProcessStatus> getLoadMainInformationProcessStatus() {
        return loadMainInformationProcessStatus;
    }

    /**
     *
     * @return
     */
    List<Banner> getBanners() {
        return homeInformation != null ? homeInformation.getBanners() : null;
    }

    /**
     *
     * @return
     */
    Map<Badge.Type, Badge> getBadges() {
        return homeInformation != null ? homeInformation.getBadges() : null;
    }

    /**
     *
     * @return
     */
    public List<Convencion> getConvenciones() {
        return homeInformation != null ? homeInformation.getConvenciones() : null;
    }

    /**
     *
     * @return
     */
    Failure getFailure() {
        return failure;
    }

}
