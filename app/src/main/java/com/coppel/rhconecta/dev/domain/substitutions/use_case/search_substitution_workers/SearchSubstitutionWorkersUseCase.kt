package com.coppel.rhconecta.dev.domain.substitutions.use_case.search_substitution_workers

import com.coppel.rhconecta.dev.business.utils.HolidaysEndpoints
import android.net.Uri
import com.coppel.rhconecta.dev.domain.common.Either
import com.coppel.rhconecta.dev.domain.substitutions.SubstitutionsRepository
import com.coppel.rhconecta.dev.domain.substitutions.entity.SubstitutionWorker

class SearchSubstitutionWorkersUseCase(
    private val substitutionsRepository: SubstitutionsRepository
) {

    companion object {
        private val SEARCH_SUBSTITUTION_WORKERS_URL: String
            get() = HolidaysEndpoints.get(HolidaysEndpoints.WORKERS_SEARCH)
    }

    suspend operator fun invoke(
        token: String,
        departmentId: String,
        employeeNumber: String,
        displayName: String,
        personId: String,
        assignmentId: String
    ): Either<Exception, List<SubstitutionWorker>> {
        // Sin configuracion de vacaciones en Firebase se regresa el error en lugar de cerrar la app.
        HolidaysEndpoints.checkConfigured(HolidaysEndpoints.WORKERS_SEARCH)?.let {
            return Either<Exception, List<SubstitutionWorker>>().left(it)
        }
        return substitutionsRepository.searchWorkers(
            url = buildUrl(departmentId, employeeNumber, displayName, personId, assignmentId),
            token = token
        )
    }

    private fun buildUrl(
        departmentId: String,
        employeeNumber: String,
        displayName: String,
        personId: String,
        assignmentId: String
    ): String {
        val uriBuilder = Uri.parse(SEARCH_SUBSTITUTION_WORKERS_URL).buildUpon()
            .appendQueryParameter("departmentId", departmentId)
            .appendQueryParameter("personId", personId)
            .appendQueryParameter("assignmentId", assignmentId)

        if (employeeNumber.isNotBlank()) {
            uriBuilder.appendQueryParameter("personNumber", employeeNumber)
        }

        if (displayName.isNotBlank()) {
            uriBuilder.appendQueryParameter("displayName", displayName)
        }

        return uriBuilder.build().toString()
    }
}
