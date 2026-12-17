package com.coppel.rhconecta.dev.domain.substitutions.use_case.update_substitution_expiration

import com.coppel.rhconecta.dev.business.utils.HolidaysEndpoints
import com.coppel.rhconecta.dev.domain.common.Either
import com.coppel.rhconecta.dev.domain.substitutions.SubstitutionsRepository

class UpdateSubstitutionExpirationUseCase(
    private val substitutionsRepository: SubstitutionsRepository
) {

    companion object {
        private val UPDATE_SUBSTITUTION_URL: String
            get() = HolidaysEndpoints.get(HolidaysEndpoints.SUBSTITUTES)
    }

    suspend operator fun invoke(
        token: String,
        substitutionId: Int,
        endDate: String
    ): Either<Exception, String> {
        // Sin configuracion de vacaciones en Firebase se regresa el error en lugar de cerrar la app.
        HolidaysEndpoints.checkConfigured(HolidaysEndpoints.SUBSTITUTES)?.let {
            return Either<Exception, String>().left(it)
        }
        return substitutionsRepository.updateSubstitutionExpiration(
            url = "$UPDATE_SUBSTITUTION_URL/$substitutionId",
            token = token,
            endDate = endDate
        )
    }
}
