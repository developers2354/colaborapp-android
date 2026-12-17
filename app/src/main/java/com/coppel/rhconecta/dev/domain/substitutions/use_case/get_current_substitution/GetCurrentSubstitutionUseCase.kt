package com.coppel.rhconecta.dev.domain.substitutions.use_case.get_current_substitution

import com.coppel.rhconecta.dev.business.utils.HolidaysEndpoints
import com.coppel.rhconecta.dev.domain.common.Either
import com.coppel.rhconecta.dev.domain.substitutions.SubstitutionsRepository
import com.coppel.rhconecta.dev.domain.substitutions.entity.CurrentSubstitution

class GetCurrentSubstitutionUseCase(
    private val substitutionsRepository: SubstitutionsRepository
) {

    companion object {
        private val GET_CURRENT_SUBSTITUTION_URL: String
            get() = HolidaysEndpoints.get(HolidaysEndpoints.SUBSTITUTES) + "/manager"
    }

    suspend operator fun invoke(
        token: String,
        managerPersonId: String
    ): Either<Exception, CurrentSubstitution?> {
        // Sin configuracion de vacaciones en Firebase se regresa el error en lugar de cerrar la app.
        HolidaysEndpoints.checkConfigured(HolidaysEndpoints.SUBSTITUTES)?.let {
            return Either<Exception, CurrentSubstitution?>().left(it)
        }
        return substitutionsRepository.getCurrentSubstitution(
            url = "$GET_CURRENT_SUBSTITUTION_URL/$managerPersonId",
            token = token
        )
    }
}
