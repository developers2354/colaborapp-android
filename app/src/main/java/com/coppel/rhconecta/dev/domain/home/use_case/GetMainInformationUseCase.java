package com.coppel.rhconecta.dev.domain.home.use_case;

import com.coppel.rhconecta.dev.data.home.HomeRepository;
import com.coppel.rhconecta.dev.domain.common.Either;
import com.coppel.rhconecta.dev.domain.common.UseCase;
import com.coppel.rhconecta.dev.domain.common.failure.Failure;
import com.coppel.rhconecta.dev.domain.home.entity.HomeInformation;

import javax.inject.Inject;

public class GetMainInformationUseCase extends UseCase<HomeInformation, UseCase.None> {

    private final HomeRepository homeRepository;

    @Inject
    public GetMainInformationUseCase(HomeRepository homeRepository) {
        this.homeRepository = homeRepository;
    }

    @Override
    public void run(None none, OnResultFunction<Either<Failure, HomeInformation>> callback) {
        homeRepository.getMainInformation(callback);
    }
}
