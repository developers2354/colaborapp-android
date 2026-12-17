package com.coppel.rhconecta.dev.domain.substitutions.use_case.save_substitution

import com.coppel.rhconecta.dev.business.utils.HolidaysEndpoints
import com.coppel.rhconecta.dev.domain.common.Either
import com.coppel.rhconecta.dev.domain.substitutions.SubstitutionsRepository
import com.coppel.rhconecta.dev.domain.substitutions.entity.Substitution

class SaveSubstitutionUseCase(
    private val substitutionsRepository: SubstitutionsRepository
) {

    companion object {
        private val SAVE_SUBSTITUTION_URL: String
            get() = HolidaysEndpoints.get(HolidaysEndpoints.SUBSTITUTES)
    }

    suspend operator fun invoke(substitution: Substitution, token: String): Either<Exception, Unit> {
        // Sin configuracion de vacaciones en Firebase se regresa el error en lugar de cerrar la app.
        HolidaysEndpoints.checkConfigured(HolidaysEndpoints.SUBSTITUTES)?.let {
            return Either<Exception, Unit>().left(it)
        }
        return substitutionsRepository.saveSubstitution(
            url = SAVE_SUBSTITUTION_URL,
            token = token,
            substitution = substitution
        )
    }
}
