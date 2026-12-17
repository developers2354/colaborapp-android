package com.coppel.rhconecta.dev.domain.substitutions.use_case.get_substitution_departments

import com.coppel.rhconecta.dev.business.utils.HolidaysEndpoints
import android.net.Uri
import com.coppel.rhconecta.dev.domain.common.Either
import com.coppel.rhconecta.dev.domain.substitutions.SubstitutionsRepository
import com.coppel.rhconecta.dev.domain.substitutions.entity.SubstitutionDepartment

class GetSubstitutionDepartmentsUseCase(
    private val substitutionsRepository: SubstitutionsRepository
) {

    companion object {
        private val GET_SUBSTITUTION_DEPARTMENTS_URL: String
            get() = HolidaysEndpoints.get(HolidaysEndpoints.DEPARTMENTS)
    }

    suspend operator fun invoke(
        token: String,
        personId: String,
        assignmentId: String
    ): Either<Exception, List<SubstitutionDepartment>> {
        // Sin configuracion de vacaciones en Firebase se regresa el error en lugar de cerrar la app.
        HolidaysEndpoints.checkConfigured(HolidaysEndpoints.DEPARTMENTS)?.let {
            return Either<Exception, List<SubstitutionDepartment>>().left(it)
        }
        return substitutionsRepository.getDepartments(
            url = Uri.parse(GET_SUBSTITUTION_DEPARTMENTS_URL).buildUpon()
                .appendQueryParameter("assignmentId", assignmentId)
                .appendQueryParameter("personId", personId)
                .build()
                .toString(),
            token = token
        )
    }
}
