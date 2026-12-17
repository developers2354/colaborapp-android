package com.coppel.rhconecta.dev.data.substitutions

import com.coppel.rhconecta.dev.business.utils.ServicesRetrofitManager
import com.coppel.rhconecta.dev.data.substitutions.model.GetCurrentSubstitutionResponse
import com.coppel.rhconecta.dev.data.substitutions.model.GetSubstitutionDepartmentsResponse
import com.coppel.rhconecta.dev.data.substitutions.model.SaveSubstitutionRequest
import com.coppel.rhconecta.dev.data.substitutions.model.SearchSubstitutionWorkersResponse
import com.coppel.rhconecta.dev.data.substitutions.model.UpdateSubstitutionRequest
import com.coppel.rhconecta.dev.domain.common.Either
import com.coppel.rhconecta.dev.domain.substitutions.SubstitutionsRepository
import com.coppel.rhconecta.dev.domain.substitutions.entity.CurrentSubstitution
import com.coppel.rhconecta.dev.domain.substitutions.entity.Substitution
import com.coppel.rhconecta.dev.domain.substitutions.entity.SubstitutionDepartment
import com.coppel.rhconecta.dev.domain.substitutions.entity.SubstitutionWorker
import retrofit2.HttpException

class SubstitutionsRepositoryImpl(
    private val apiService: SubstitutionsApiService = ServicesRetrofitManager
        .getInstance()
        .getRetrofitAPI()
        .create(SubstitutionsApiService::class.java)
) : SubstitutionsRepository {

    override suspend fun getDepartments(
        url: String,
        token: String
    ): Either<Exception, List<SubstitutionDepartment>> {
        return try {
            val response = apiService.getDepartments(
                url = url,
                token = token,
                dateRequest = "2024-09-30T17:38:35.244Z",
                latitude = "-99.985171",
                longitude = "20.270460",
                transactionId = "fs9999c7q86c33cdfd5f55"
            )

            if (!response.isSuccessful) {
                return Either<Exception, List<SubstitutionDepartment>>().left(HttpException(response))
            }

            val responseBody = response.body()
                ?: return Either<Exception, List<SubstitutionDepartment>>().left(
                    IllegalStateException("No se recibieron equipos")
                )

            if (responseBody.meta?.status != "SUCCESS") {
                return Either<Exception, List<SubstitutionDepartment>>().left(
                    IllegalStateException(responseBody.data?.response?.des_mensaje ?: "No fue posible obtener los equipos")
                )
            }

            val payload = responseBody.data?.response
            if (payload?.clv_mensaje != null && payload.clv_mensaje != "0") {
                return Either<Exception, List<SubstitutionDepartment>>().left(
                    IllegalStateException(payload.des_mensaje ?: "No fue posible obtener los equipos")
                )
            }

            Either<Exception, List<SubstitutionDepartment>>().right(
                payload?.centros.orEmpty().mapNotNull { department ->
                    department.toDomain()
                }
            )
        } catch (exception: Exception) {
            Either<Exception, List<SubstitutionDepartment>>().left(exception)
        }
    }

    override suspend fun searchWorkers(
        url: String,
        token: String
    ): Either<Exception, List<SubstitutionWorker>> {
        return try {
            val response = apiService.searchWorkers(
                url = url,
                token = token,
                dateRequest = "2024-09-30T17:38:35.244Z",
                latitude = "-99.985171",
                longitude = "20.270460",
                transactionId = "fs9999c7q86c33cdfd5f55"
            )

            if (!response.isSuccessful) {
                return Either<Exception, List<SubstitutionWorker>>().left(HttpException(response))
            }

            val responseBody = response.body()
                ?: return Either<Exception, List<SubstitutionWorker>>().left(
                    IllegalStateException("No se recibieron empleados")
                )

            if (responseBody.meta?.status != "SUCCESS") {
                return Either<Exception, List<SubstitutionWorker>>().left(
                    IllegalStateException(responseBody.data?.response?.des_mensaje ?: "No fue posible obtener los empleados")
                )
            }

            val payload = responseBody.data?.response
            if (payload?.clv_mensaje != null && payload.clv_mensaje != "0") {
                return Either<Exception, List<SubstitutionWorker>>().left(
                    IllegalStateException(payload.des_mensaje ?: "No fue posible obtener los empleados")
                )
            }

            Either<Exception, List<SubstitutionWorker>>().right(
                payload?.empleados.orEmpty().mapNotNull { employee ->
                    employee.toDomain()
                }
            )
        } catch (exception: Exception) {
            Either<Exception, List<SubstitutionWorker>>().left(exception)
        }
    }

    override suspend fun getCurrentSubstitution(
        url: String,
        token: String
    ): Either<Exception, CurrentSubstitution?> {
        return try {
            val response = apiService.getCurrentSubstitution(
                url = url,
                token = token,
                dateRequest = "2024-09-30T17:38:35.244Z",
                latitude = "-99.985171",
                longitude = "20.270460",
                transactionId = "fs9999c7q86c33cdfd5f55"
            )

            if (!response.isSuccessful) {
                return Either<Exception, CurrentSubstitution?>().left(HttpException(response))
            }

            val responseBody = response.body()
                ?: return Either<Exception, CurrentSubstitution?>().left(
                    IllegalStateException("No se recibieron suplencias")
                )

            if (responseBody.meta?.status != "SUCCESS") {
                return Either<Exception, CurrentSubstitution?>().left(
                    IllegalStateException("No fue posible obtener la suplencia actual")
                )
            }

            val currentSubstitution = responseBody.data?.response?.data
                .orEmpty()
                .firstOrNull { it.status == true }
                ?.toDomain()

            Either<Exception, CurrentSubstitution?>().right(currentSubstitution)
        } catch (exception: Exception) {
            Either<Exception, CurrentSubstitution?>().left(exception)
        }
    }

    override suspend fun deleteSubstitution(
        url: String,
        token: String
    ): Either<Exception, String> {
        return try {
            val response = apiService.deleteSubstitution(
                url = url,
                token = token,
                dateRequest = "2024-09-30T17:38:35.244Z",
                latitude = "-99.985171",
                longitude = "20.270460",
                transactionId = "fs9999c7q86c33cdfd5f55"
            )

            if (!response.isSuccessful) {
                return Either<Exception, String>().left(HttpException(response))
            }

            val responseBody = response.body()
                ?: return Either<Exception, String>().left(
                    IllegalStateException("No se recibió respuesta al eliminar la suplencia")
                )

            val payload = responseBody.data?.response
            if (responseBody.meta?.status != "SUCCESS" || payload?.status != "200") {
                return Either<Exception, String>().left(
                    IllegalStateException(payload?.message ?: "No fue posible eliminar la suplencia")
                )
            }

            Either<Exception, String>().right(payload.message ?: "Suplente eliminado correctamente")
        } catch (exception: Exception) {
            Either<Exception, String>().left(exception)
        }
    }

    override suspend fun updateSubstitutionExpiration(
        url: String,
        token: String,
        endDate: String
    ): Either<Exception, String> {
        return try {
            val response = apiService.updateSubstitutionExpiration(
                url = url,
                token = token,
                request = UpdateSubstitutionRequest(
                    fecha_fin = endDate,
                    status = true
                )
            )

            if (!response.isSuccessful) {
                return Either<Exception, String>().left(HttpException(response))
            }

            val responseBody = response.body()
                ?: return Either<Exception, String>().left(
                    IllegalStateException("No se recibió respuesta al actualizar la suplencia")
                )

            val payload = responseBody.data?.response
            if (responseBody.meta?.status != "SUCCESS" || payload?.status != "200") {
                return Either<Exception, String>().left(
                    IllegalStateException(payload?.message ?: "No fue posible actualizar la suplencia")
                )
            }

            Either<Exception, String>().right(payload.message ?: "Suplente actualizado correctamente")
        } catch (exception: Exception) {
            Either<Exception, String>().left(exception)
        }
    }

    override suspend fun saveSubstitution(
        url: String,
        token: String,
        substitution: Substitution
    ): Either<Exception, Unit> {
        return try {
            val response = apiService.saveSubstitution(
                url = url,
                token = token,
                request = SaveSubstitutionRequest(
                    numEmpleado = substitution.numEmpleado,
                    personId = substitution.PersonId,
                    nombrePersona = substitution.nombrePersona,
                    fechaAlta = substitution.fechaAlta,
                    fechaFin = substitution.fechaFin,
                    assignmentIdGerente = substitution.assignmentIdGerente,
                    personIdGerente = substitution.personIdGerente,
                    puesto = substitution.puesto
                )
            )

            if (response.isSuccessful) {
                Either<Exception, Unit>().right(Unit)
            } else {
                Either<Exception, Unit>().left(HttpException(response))
            }
        } catch (exception: Exception) {
            Either<Exception, Unit>().left(exception)
        }
    }

    private fun GetSubstitutionDepartmentsResponse.Department.toDomain(): SubstitutionDepartment? {
        val departmentId = num_centro?.trim().orEmpty()
        val departmentName = nom_centro?.trim().orEmpty()

        if (departmentId.isEmpty() || departmentName.isEmpty()) {
            return null
        }

        return SubstitutionDepartment(
            id = departmentId,
            name = departmentName
        )
    }

    private fun SearchSubstitutionWorkersResponse.Employee.toDomain(): SubstitutionWorker? {
        val employeeNumberValue = num_empleado?.trim().orEmpty()
        val employeeNameValue = nom_empleado?.trim().orEmpty()
        val departmentIdValue = num_centro?.takeIf { !it.isJsonNull }?.asString?.trim().orEmpty()
        val positionValue = puesto?.trim().orEmpty()
        val PersonIdEmployee = PersonId?.trim().orEmpty()
        if (employeeNumberValue.isEmpty() || employeeNameValue.isEmpty()) {
            return null
        }

        return SubstitutionWorker(
            employeeNumber = employeeNumberValue,
            employeeName = employeeNameValue,
            departmentId = departmentIdValue,
            position = positionValue,
            PersonId = PersonIdEmployee
        )
    }

    private fun GetCurrentSubstitutionResponse.SubstitutionItem.toDomain(): CurrentSubstitution? {
        val employeeNumberValue = numEmpleado?.trim().orEmpty()
        val PersonIdEmployee = PersonId?.trim().orEmpty()
        val employeeNameValue = nombrePersona?.trim().orEmpty()
        val startDateValue = fechaAlta?.trim().orEmpty()
        val endDateValue = fechaFin?.trim().orEmpty()
        val managerAssignmentIdValue = assignmentIdGerente?.trim().orEmpty()
        val managerPersonIdValue = personIdGerente?.trim().orEmpty()

        if (employeeNumberValue.isEmpty() || employeeNameValue.isEmpty() || endDateValue.isEmpty()) {
            return null
        }

        return CurrentSubstitution(
            id = id ?: 0,
            employeeNumber = employeeNumberValue,
            employeeName = employeeNameValue,
            startDate = startDateValue,
            endDate = endDateValue,
            managerAssignmentId = managerAssignmentIdValue,
            managerPersonId = managerPersonIdValue,
            position = puesto?.trim().orEmpty(),
            status = status == true,
            PersonId = PersonIdEmployee
        )
    }
}
