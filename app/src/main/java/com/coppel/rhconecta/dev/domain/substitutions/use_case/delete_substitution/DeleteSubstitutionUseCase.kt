package com.coppel.rhconecta.dev.domain.substitutions.use_case.delete_substitution

import com.coppel.rhconecta.dev.business.utils.HolidaysEndpoints
import com.coppel.rhconecta.dev.domain.common.Either
import com.coppel.rhconecta.dev.domain.substitutions.SubstitutionsRepository

class DeleteSubstitutionUseCase(
    private val substitutionsRepository: SubstitutionsRepository
) {

    companion object {
        private val DELETE_SUBSTITUTION_URL: String
            get() = HolidaysEndpoints.get(HolidaysEndpoints.SUBSTITUTES)
    }

    suspend operator fun invoke(
        token: String,
        substitutionId: Int
    ): Either<Exception, String> {
        // Sin configuracion de vacaciones en Firebase se regresa el error en lugar de cerrar la app.
        HolidaysEndpoints.checkConfigured(HolidaysEndpoints.SUBSTITUTES)?.let {
            return Either<Exception, String>().left(it)
        }
        return substitutionsRepository.deleteSubstitution(
            url = "$DELETE_SUBSTITUTION_URL/$substitutionId",
            token = token
        )
    }
}
