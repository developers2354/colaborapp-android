package com.coppel.rhconecta.dev.data.home

import com.coppel.rhconecta.dev.domain.common.Either
import com.coppel.rhconecta.dev.domain.common.UseCase.OnResultFunction
import com.coppel.rhconecta.dev.domain.common.failure.Failure
import com.coppel.rhconecta.dev.domain.home.entity.Badge
import com.coppel.rhconecta.dev.domain.home.entity.Banner
import com.coppel.rhconecta.dev.domain.home.entity.Convencion
import com.coppel.rhconecta.dev.domain.home.entity.HelpDeskAvailability
import com.coppel.rhconecta.dev.domain.home.entity.HomeInformation


/**
 *
 */
interface HomeRepository {
    /**
     *
     */
    fun getMainInformation(
        callback: OnResultFunction<Either<Failure, HomeInformation>>,
    )

    /**
     * Gets data for help desk availability.
     */
    suspend fun getHelpDeskServiceAvailability(): Either<Failure, HelpDeskAvailability>
}
