package com.coppel.rhconecta.dev.domain.substitutions

import com.coppel.rhconecta.dev.domain.common.Either
import com.coppel.rhconecta.dev.domain.substitutions.entity.CurrentSubstitution
import com.coppel.rhconecta.dev.domain.substitutions.entity.SubstitutionDepartment
import com.coppel.rhconecta.dev.domain.substitutions.entity.Substitution
import com.coppel.rhconecta.dev.domain.substitutions.entity.SubstitutionWorker

interface SubstitutionsRepository {
    suspend fun getDepartments(
        url: String,
        token: String
    ): Either<Exception, List<SubstitutionDepartment>>

    suspend fun searchWorkers(
        url: String,
        token: String
    ): Either<Exception, List<SubstitutionWorker>>

    suspend fun getCurrentSubstitution(
        url: String,
        token: String
    ): Either<Exception, CurrentSubstitution?>

    suspend fun deleteSubstitution(
        url: String,
        token: String
    ): Either<Exception, String>

    suspend fun updateSubstitutionExpiration(
        url: String,
        token: String,
        endDate: String
    ): Either<Exception, String>

    suspend fun saveSubstitution(
        url: String,
        token: String,
        substitution: Substitution
    ): Either<Exception, Unit>
}
