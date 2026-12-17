package com.coppel.rhconecta.dev.views.fragments.holidays.gte.substitutions

import android.app.DatePickerDialog
import android.content.DialogInterface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.widget.Filter
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.coppel.rhconecta.dev.R
import com.coppel.rhconecta.dev.data.common.messageOrClassName
import com.coppel.rhconecta.dev.data.substitutions.SubstitutionsRepositoryImpl
import com.coppel.rhconecta.dev.databinding.FragmentHolidaySubstitutionsBinding
import com.coppel.rhconecta.dev.domain.substitutions.entity.SubstitutionDepartment
import com.coppel.rhconecta.dev.domain.substitutions.entity.CurrentSubstitution
import com.coppel.rhconecta.dev.domain.substitutions.entity.Substitution
import com.coppel.rhconecta.dev.domain.substitutions.entity.SubstitutionWorker
import com.coppel.rhconecta.dev.domain.substitutions.use_case.delete_substitution.DeleteSubstitutionUseCase
import com.coppel.rhconecta.dev.domain.substitutions.use_case.get_current_substitution.GetCurrentSubstitutionUseCase
import com.coppel.rhconecta.dev.domain.substitutions.use_case.get_substitution_departments.GetSubstitutionDepartmentsUseCase
import com.coppel.rhconecta.dev.domain.substitutions.use_case.save_substitution.SaveSubstitutionUseCase
import com.coppel.rhconecta.dev.domain.substitutions.use_case.search_substitution_workers.SearchSubstitutionWorkersUseCase
import com.coppel.rhconecta.dev.domain.substitutions.use_case.update_substitution_expiration.UpdateSubstitutionExpirationUseCase
import com.coppel.rhconecta.dev.views.activities.VacacionesActivity
import com.coppel.rhconecta.dev.views.dialogs.DialogFragmentLoader
import com.coppel.rhconecta.dev.views.utils.AppConstants
import com.coppel.rhconecta.dev.views.utils.AppUtilities
import com.coppel.rhconecta.dev.views.utils.HolidayRoleUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class HolidaySubstitutionsFragment : Fragment() {

    companion object {
        const val TAG = "HolidaySubstitutionsFragment"
        private const val SEARCH_DEBOUNCE_MS = 500L
        private const val MIN_WORKER_SEARCH_LENGTH = 3

        // Estado que se conserva si Android recrea la pantalla (ej. cambio de modo claro/oscuro)
        private const val STATE_WORKER_NUMBER = "substitution_worker_number"
        private const val STATE_WORKER_NAME = "substitution_worker_name"
        private const val STATE_WORKER_DEPARTMENT = "substitution_worker_department"
        private const val STATE_WORKER_POSITION = "substitution_worker_position"
        private const val STATE_WORKER_PERSON_ID = "substitution_worker_person_id"
        private const val STATE_DEPARTMENT_ID = "substitution_department_id"
        private const val STATE_DATE_MILLIS = "substitution_date_millis"
    }

    private var restoredWorker: SubstitutionWorker? = null
    private var restoredDepartmentId: String? = null

    private var _binding: FragmentHolidaySubstitutionsBinding? = null
    private val binding get() = _binding!!

    private var parent: VacacionesActivity? = null
    private val selectedDate = Calendar.getInstance()
    private var hasSelectedDate = false
    private var dialogFragmentLoader: DialogFragmentLoader? = null
    private var selectedDepartment: SubstitutionDepartment? = null
    private var selectedWorker: SubstitutionWorker? = null
    private var availableDepartments: List<SubstitutionDepartment> = emptyList()
    private var availableWorkers: List<SubstitutionWorker> = emptyList()
    private lateinit var teamAdapter: ArrayAdapter<String>
    private lateinit var employeeNameAdapter: ArrayAdapter<String>
    private val searchHandler = Handler(Looper.getMainLooper())
    private var pendingWorkerSearch: Runnable? = null
    private var suppressWorkerSearch = false
    private var workerSearchRequestId = 0
    private var currentSubstitution: CurrentSubstitution? = null

    private val saveSubstitutionUseCase by lazy {
        SaveSubstitutionUseCase(SubstitutionsRepositoryImpl())
    }
    private val getSubstitutionDepartmentsUseCase by lazy {
        GetSubstitutionDepartmentsUseCase(SubstitutionsRepositoryImpl())
    }
    private val searchSubstitutionWorkersUseCase by lazy {
        SearchSubstitutionWorkersUseCase(SubstitutionsRepositoryImpl())
    }
    private val getCurrentSubstitutionUseCase by lazy {
        GetCurrentSubstitutionUseCase(SubstitutionsRepositoryImpl())
    }
    private val deleteSubstitutionUseCase by lazy {
        DeleteSubstitutionUseCase(SubstitutionsRepositoryImpl())
    }
    private val updateSubstitutionExpirationUseCase by lazy {
        UpdateSubstitutionExpirationUseCase(SubstitutionsRepositoryImpl())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHolidaySubstitutionsBinding.inflate(inflater, container, false)
        setHasOptionsMenu(true)

        if (activity is VacacionesActivity) {
            parent = activity as VacacionesActivity
            parent?.setToolbarTitle(getString(R.string.title_substitutions_toolbar))
        }

        readSavedState(savedInstanceState)
        setupTeamDropdown()
        setupWorkerDropdowns()
        setupPositionField()
        setupDateField()
        setupActions()
        loadInitialData()

        return binding.root
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        (selectedWorker ?: restoredWorker)?.let { worker ->
            outState.putString(STATE_WORKER_NUMBER, worker.employeeNumber)
            outState.putString(STATE_WORKER_NAME, worker.employeeName)
            outState.putString(STATE_WORKER_DEPARTMENT, worker.departmentId)
            outState.putString(STATE_WORKER_POSITION, worker.position)
            outState.putString(STATE_WORKER_PERSON_ID, worker.PersonId)
        }
        (selectedDepartment?.id ?: restoredDepartmentId)?.let { outState.putString(STATE_DEPARTMENT_ID, it) }
        if (hasSelectedDate) {
            outState.putLong(STATE_DATE_MILLIS, selectedDate.timeInMillis)
        }
    }

    /**
     * Al recrearse la pantalla Android restaura el texto de los campos, pero no el colaborador
     * seleccionado (personId) ni la fecha elegida; se guardaba con personId vacio (error 500)
     * y con la fecha de hoy aunque el campo mostrara otra.
     */
    private fun readSavedState(savedInstanceState: Bundle?) {
        if (savedInstanceState == null) {
            return
        }
        val personId = savedInstanceState.getString(STATE_WORKER_PERSON_ID)
        if (!personId.isNullOrBlank()) {
            restoredWorker = SubstitutionWorker(
                employeeNumber = savedInstanceState.getString(STATE_WORKER_NUMBER).orEmpty(),
                employeeName = savedInstanceState.getString(STATE_WORKER_NAME).orEmpty(),
                departmentId = savedInstanceState.getString(STATE_WORKER_DEPARTMENT).orEmpty(),
                position = savedInstanceState.getString(STATE_WORKER_POSITION).orEmpty(),
                PersonId = personId
            )
        }
        restoredDepartmentId = savedInstanceState.getString(STATE_DEPARTMENT_ID)
        if (savedInstanceState.containsKey(STATE_DATE_MILLIS)) {
            selectedDate.timeInMillis = savedInstanceState.getLong(STATE_DATE_MILLIS)
            hasSelectedDate = true
        }
    }

    private fun applyRestoredState() {
        restoredDepartmentId?.let { departmentId ->
            availableDepartments.firstOrNull { it.id == departmentId }?.let { department ->
                selectedDepartment = department
                binding.teamDropdown.setText(department.name, false)
            }
        }
        restoredDepartmentId = null

        val worker = restoredWorker ?: return
        restoredWorker = null
        // Se descarta cualquier busqueda disparada por el texto restaurado
        pendingWorkerSearch?.let(searchHandler::removeCallbacks)
        workerSearchRequestId += 1
        selectedWorker = worker
        suppressWorkerSearch = true
        binding.employeeNumberInput.setText(worker.employeeNumber)
        binding.nameInput.setText(worker.employeeName, false)
        binding.positionInput.setText(worker.position)
        suppressWorkerSearch = false
        binding.nameInput.dismissDropDown()
    }

    private fun setupTeamDropdown() {
        teamAdapter = ArrayAdapter(
            requireContext(),
            R.layout.item_substitution_dropdown,
            mutableListOf()
        )
        teamAdapter.setDropDownViewResource(R.layout.item_substitution_dropdown)

        binding.teamDropdown.setAdapter(teamAdapter)
        binding.teamDropdown.keyListener = null
        binding.teamDropdown.setOnClickListener { binding.teamDropdown.showDropDown() }
        binding.teamFieldContainer.setOnClickListener { binding.teamDropdown.showDropDown() }
        binding.teamDropdown.setOnItemClickListener { _, _, position, _ ->
            selectedDepartment = availableDepartments.getOrNull(position)
            binding.teamDropdown.error = null
            selectedWorker = null
            binding.employeeNumberInput.setText("")
            binding.positionInput.setText("")
            scheduleWorkerSearch()
        }
    }

    private fun setupWorkerDropdowns() {
        employeeNameAdapter = ArrayAdapter(
            requireContext(),
            R.layout.item_substitution_dropdown,
            mutableListOf()
        )
        employeeNameAdapter.setDropDownViewResource(R.layout.item_substitution_dropdown)

        binding.nameInput.setAdapter(employeeNameAdapter)
        binding.nameInput.addTextChangedListener(createWorkerTextWatcher())
        binding.nameInput.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                binding.nameInput.dismissDropDown()
            }
        }

        binding.nameInput.setOnItemClickListener { _, _, position, _ ->
            selectWorkerFromResults(position)
        }
    }

    private fun setupPositionField() {
        binding.positionInput.keyListener = null
        binding.positionInput.isFocusable = false
        binding.positionInput.isFocusableInTouchMode = false
        binding.positionInput.isCursorVisible = false
        binding.positionInput.isClickable = false
        binding.positionInput.isLongClickable = false
    }

    private fun createWorkerTextWatcher(): TextWatcher {
        return object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit

            override fun afterTextChanged(s: Editable?) {
                if (suppressWorkerSearch) {
                    return
                }

                selectedWorker = null
                binding.employeeNumberInput.setText("")
                binding.employeeNumberInput.error = null
                binding.nameInput.error = null
                scheduleWorkerSearch()
            }
        }
    }

    private fun loadInitialData() {
        viewLifecycleOwner.lifecycleScope.launch {
            showProgress()
            val token = getToken()
            val managerPersonId = getManagerPersonId()
            val managerAssignmentId = getManagerAssignmentId()
            val departmentsResult = withContext(Dispatchers.IO) {
                getSubstitutionDepartmentsUseCase(
                    token = token,
                    personId = managerPersonId,
                    assignmentId = managerAssignmentId
                )
            }

            if (!isAdded) {
                return@launch
            }

            var departmentsLoaded = false
            departmentsResult.fold(
                { exception ->
                    hideProgress()
                    showDepartmentsError(exception)
                },
                { departments ->
                    bindDepartments(departments)
                    departmentsLoaded = true
                }
            )

            if (!departmentsLoaded) {
                return@launch
            }

            val currentSubstitutionResult = withContext(Dispatchers.IO) {
                getCurrentSubstitutionUseCase(
                    token = token,
                    managerPersonId = managerPersonId
                )
            }
            hideProgress()

            if (!isAdded) {
                return@launch
            }

            currentSubstitutionResult.fold(
                { exception -> showCurrentSubstitutionError(exception) },
                { substitution -> bindCurrentSubstitution(substitution) }
            )
        }
    }

    private fun bindDepartments(departments: List<SubstitutionDepartment>) {
        availableDepartments = departments
        selectedDepartment = null

        teamAdapter.clear()
        teamAdapter.addAll(departments.map { it.name })
        teamAdapter.notifyDataSetChanged()

        // Con varios departamentos se preselecciona "TODOS LOS DEPARTAMENTOS" (id -1): sin un
        // departamento seleccionado la busqueda por nombre no se ejecutaba hasta escoger un centro.
        val defaultDepartment = if (departments.size == 1) {
            departments.first()
        } else {
            departments.firstOrNull { it.id == "-1" }
        }
        selectedDepartment = defaultDepartment
        binding.teamDropdown.setText(defaultDepartment?.name.orEmpty(), false)

        clearWorkerSelection(false)
        applyRestoredState()
    }

    private fun scheduleWorkerSearch() {
        pendingWorkerSearch?.let(searchHandler::removeCallbacks)
        pendingWorkerSearch = Runnable {
            loadWorkers()
        }
        searchHandler.postDelayed(pendingWorkerSearch!!, SEARCH_DEBOUNCE_MS)
    }

    private fun loadWorkers() {
        val departmentId = selectedDepartment?.id.orEmpty()
        val displayName = binding.nameInput.text?.toString()?.trim().orEmpty()
        val hasDisplayNameToSearch = displayName.length >= MIN_WORKER_SEARCH_LENGTH

        if (departmentId.isEmpty() || !hasDisplayNameToSearch) {
            workerSearchRequestId += 1
            clearWorkerSuggestions()
            return
        }

        workerSearchRequestId += 1
        val currentRequestId = workerSearchRequestId
        viewLifecycleOwner.lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                searchSubstitutionWorkersUseCase(
                    token = getToken(),
                    departmentId = if (departmentId == "-1") "" else departmentId,
                    employeeNumber = "",
                    displayName = if (hasDisplayNameToSearch) displayName else "",
                    personId = getCurrentSessionPersonId(),
                    assignmentId = getCurrentSessionAssignmentId()
                )
            }

            if (!isAdded) {
                return@launch
            }

            if (currentRequestId != workerSearchRequestId) {
                return@launch
            }

            result.fold(
                { exception -> showWorkersError(exception) },
                { workers -> bindWorkers(workers) }
            )
        }
    }

    private fun bindWorkers(workers: List<SubstitutionWorker>) {
        availableWorkers = workers

        employeeNameAdapter.clear()
        employeeNameAdapter.addAll(workers.map { it.employeeName })
        employeeNameAdapter.notifyDataSetChanged()

        refreshWorkerDropdown(
            query = binding.nameInput.text?.toString().orEmpty(),
            adapter = employeeNameAdapter,
            onShow = {
                binding.nameInput.post {
                    if (availableWorkers.isNotEmpty()) {
                        binding.nameInput.showDropDown()
                    }
                }
            }
        )
    }

    private fun bindCurrentSubstitution(substitution: CurrentSubstitution?) {
        currentSubstitution = substitution
        updateActionButtons()
        if (substitution == null) {
            return
        }

        val allDepartmentsOption = availableDepartments.firstOrNull { it.id == "-1" }
        if (allDepartmentsOption != null) {
            selectedDepartment = allDepartmentsOption
            binding.teamDropdown.setText(allDepartmentsOption.name, false)
        }

        suppressWorkerSearch = true
        binding.employeeNumberInput.setText(substitution.employeeNumber)
        binding.nameInput.setText(substitution.employeeName, false)
        binding.positionInput.setText(substitution.position)
        suppressWorkerSearch = false

        selectedWorker = SubstitutionWorker(
            employeeNumber = substitution.employeeNumber,
            employeeName = substitution.employeeName,
            departmentId = selectedDepartment?.id.orEmpty(),
            position = substitution.position,
            PersonId = substitution.PersonId
        )

        if (substitution.endDate.isNotBlank()) {
            setSelectedDateFromApi(substitution.endDate)
        }
    }

    private fun updateActionButtons() {
        val hasCurrentSubstitution = currentSubstitution != null
        binding.saveButton.visibility = if (hasCurrentSubstitution) View.GONE else View.VISIBLE
        binding.activeSubstitutionActions.visibility = if (hasCurrentSubstitution) View.VISIBLE else View.GONE
        updateFormLockState(hasCurrentSubstitution)
    }

    private fun updateFormLockState(hasCurrentSubstitution: Boolean) {
        binding.teamFieldContainer.isEnabled = !hasCurrentSubstitution
        binding.teamDropdown.isEnabled = !hasCurrentSubstitution
        binding.nameInput.isEnabled = !hasCurrentSubstitution
        binding.employeeNumberInput.isEnabled = !hasCurrentSubstitution
    }

    private fun refreshWorkerDropdown(
        query: String,
        adapter: ArrayAdapter<String>,
        onShow: () -> Unit
    ) {
        adapter.filter.filter(query, Filter.FilterListener { count ->
            if (count > 0) {
                onShow()
            }
        })
    }

    private fun clearWorkerSuggestions() {
        availableWorkers = emptyList()
        employeeNameAdapter.clear()
        employeeNameAdapter.notifyDataSetChanged()
        binding.nameInput.dismissDropDown()
    }

    private fun selectWorkerFromResults(position: Int) {
        val worker = availableWorkers.getOrNull(position) ?: return
        selectedWorker = worker
        suppressWorkerSearch = true
        binding.employeeNumberInput.setText(worker.employeeNumber)
        binding.nameInput.setText(worker.employeeName, false)
        binding.positionInput.setText(worker.position)
        suppressWorkerSearch = false
        binding.nameInput.dismissDropDown()
    }

    private fun getToken(): String {
        return AppUtilities.getStringFromSharedPreferences(
            requireContext(),
            AppConstants.SHARED_PREFERENCES_TOKEN
        ) ?: ""
    }

    // Los IDs del gerente suplido (HOLIDAYS_MANAGER_*) solo aplican cuando el rol activo es SUPLENCIA.
    // Un gerente que tambien es suplente y entra como "Gerente" debe usar sus propios IDs; de lo contrario
    // registraria suplentes y consultaria departamentos sobre el equipo del otro gerente.
    private fun getManagerPersonId(): String {
        if (!HolidayRoleUtils.isSubstituteRoleActive(requireContext())) {
            return getCurrentSessionPersonId()
        }
        return AppUtilities.getStringFromSharedPreferences(
            requireContext(),
            AppConstants.SHARED_PREFERENCES_HOLIDAYS_MANAGER_PERSON_ID
        )?.takeIf { it.isNotBlank() }
            ?: getCurrentSessionPersonId()
    }

    private fun getManagerAssignmentId(): String {
        if (!HolidayRoleUtils.isSubstituteRoleActive(requireContext())) {
            return getCurrentSessionAssignmentId()
        }
        return AppUtilities.getStringFromSharedPreferences(
            requireContext(),
            AppConstants.SHARED_PREFERENCES_HOLIDAYS_MANAGER_ASSIGNMENT_ID
        )?.takeIf { it.isNotBlank() }
            ?: getCurrentSessionAssignmentId()
    }

    private fun getCurrentSessionPersonId(): String {
        return AppUtilities.getStringFromSharedPreferences(
            requireContext(),
            AppConstants.SHARED_PREFERENCES_HOLIDAYS_PERSON_ID
        ) ?: ""
    }

    private fun getCurrentSessionAssignmentId(): String {
        return AppUtilities.getStringFromSharedPreferences(
            requireContext(),
            AppConstants.SHARED_PREFERENCES_HOLIDAYS_ASSIGNMENT_ID
        ) ?: ""
    }

    private fun showDepartmentsError(exception: Exception) {
        val message = if (exception is HttpException) {
            getString(R.string.substitution_departments_error_message, exception.code())
        } else {
            getString(
                R.string.substitution_departments_network_error_message,
                exception.messageOrClassName()
            )
        }

        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun showWorkersError(exception: Exception) {
        clearWorkerSuggestions()
        val message = if (exception is HttpException) {
            getString(R.string.substitution_workers_error_message, exception.code())
        } else {
            getString(
                R.string.substitution_workers_network_error_message,
                exception.messageOrClassName()
            )
        }

        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun showCurrentSubstitutionError(exception: Exception) {
        if (exception is HttpException && exception.code() == 404) {
            return
        }

        val message = if (exception is HttpException) {
            getString(R.string.substitution_current_error_message, exception.code())
        } else {
            getString(
                R.string.substitution_current_network_error_message,
                exception.messageOrClassName()
            )
        }

        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun setupDateField() {
        val openDatePickerListener = View.OnClickListener { showDatePicker() }
        binding.timeInput.setOnClickListener(openDatePickerListener)
        binding.dateFieldContainer.setOnClickListener(openDatePickerListener)
        binding.timeInput.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.timeInput.clearFocus()
                showDatePicker()
            }
        }
    }

    private fun showDatePicker() {
        val calendar = if (hasSelectedDate) selectedDate.clone() as Calendar else Calendar.getInstance()

        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                selectedDate.set(year, month, dayOfMonth)
                hasSelectedDate = true
                val formatter = SimpleDateFormat("dd/MM/yyyy", Locale("es", "MX"))
                binding.timeInput.setText(formatter.format(selectedDate.time))
                binding.timeInput.error = null
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun setSelectedDateFromApi(apiDate: String) {
        runCatching {
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsedDate = formatter.parse(apiDate) ?: return
            selectedDate.time = parsedDate
            hasSelectedDate = true
            val displayFormatter = SimpleDateFormat("dd/MM/yyyy", Locale("es", "MX"))
            binding.timeInput.setText(displayFormatter.format(parsedDate))
            binding.timeInput.error = null
        }
    }

    private fun setupActions() {
        binding.saveButton.setOnClickListener { saveSubstitution() }
        binding.updateExpirationButton.setOnClickListener { confirmUpdateCurrentSubstitutionExpiration() }
        binding.deletePermissionsButton.setOnClickListener { confirmDeleteCurrentSubstitution() }
    }

    private fun saveSubstitution() {
        if (!validateForm()) {
            return
        }

        val substitution = buildSubstitution()
        val token = getToken()
        viewLifecycleOwner.lifecycleScope.launch {
            showProgress()
            val result = withContext(Dispatchers.IO) {
                saveSubstitutionUseCase(substitution, token)
            }
            hideProgress()

            if (!isAdded) {
                return@launch
            }

            result.fold(
                { exception -> showSaveError(exception) },
                {
                    Toast.makeText(
                        requireContext(),
                        R.string.substitution_saved_message,
                        Toast.LENGTH_SHORT
                    ).show()
                    clearForm()
                    requireActivity().finish()
                }
            )
        }
    }

    private fun validateForm(): Boolean {
        if (selectedDepartment == null || isEmpty(binding.teamDropdown)) {
            binding.teamDropdown.error = getString(R.string.substitution_team_error)
            binding.teamDropdown.requestFocus()
            return false
        }

        if (isEmpty(binding.employeeNumberInput)) {
            binding.employeeNumberInput.error = getString(R.string.substitution_employee_number_error)
            binding.employeeNumberInput.requestFocus()
            return false
        }

        if (isEmpty(binding.nameInput)) {
            binding.nameInput.error = getString(R.string.substitution_name_error)
            binding.nameInput.requestFocus()
            return false
        }

        // Sin colaborador elegido de la lista no hay personId y la API responde error 500
        if (selectedWorker?.PersonId.isNullOrBlank()) {
            binding.nameInput.error = getString(R.string.substitution_select_worker_error)
            binding.nameInput.requestFocus()
            return false
        }

        if (isEmpty(binding.positionInput)) {
            binding.positionInput.error = getString(R.string.substitution_position_error)
            binding.positionInput.requestFocus()
            return false
        }

        if (isEmpty(binding.timeInput)) {
            binding.timeInput.error = getString(R.string.substitution_date_error)
            binding.timeInput.requestFocus()
            return false
        }

        return true
    }

    private fun buildSubstitution(): Substitution {
        val personIdValue = selectedWorker?.PersonId ?: ""
        // assignmentIdGerente debe ser el AssignmentId de Oracle del gerente (se usa despues en
        // /employee/departments y /workers/search). NO usar el departmentId del colaborador seleccionado.
        val managerAssignmentId = getManagerAssignmentId()
        return Substitution(
            numEmpleado = binding.employeeNumberInput.text.toString().trim(),
            PersonId = personIdValue,
            nombrePersona = binding.nameInput.text.toString().trim(),
            fechaAlta = getTodayDate(),
            fechaFin = getSelectedEndDate(),
            assignmentIdGerente = managerAssignmentId,
            personIdGerente = getManagerPersonId(),
            puesto = binding.positionInput.text.toString().trim()
        )
    }

    private fun getTodayDate(): String = formatApiDate(Calendar.getInstance())

    private fun getSelectedEndDate(): String = formatApiDate(selectedDate)

    private fun formatApiDate(calendar: Calendar): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)
    }

    private fun showSaveError(exception: Exception) {
        val message = if (exception is HttpException && exception.code() == 409) {
            // La API responde 409 cuando la persona ya es suplente activo de este gerente
            getString(R.string.substitution_duplicate_error_message)
        } else if (exception is HttpException) {
            getString(R.string.substitution_save_error_message, exception.code())
        } else {
            getString(
                R.string.substitution_network_error_message,
                exception.messageOrClassName()
            )
        }

        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun confirmDeleteCurrentSubstitution() {
        val substitution = currentSubstitution ?: return
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.substitution_delete_confirm_title)
            .setMessage(getString(R.string.substitution_delete_confirm_message, substitution.employeeName))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.accept) { _: DialogInterface, _: Int ->
                deleteCurrentSubstitution(substitution.id)
            }
            .show()
    }

    private fun confirmUpdateCurrentSubstitutionExpiration() {
        val substitution = currentSubstitution ?: return
        if (isEmpty(binding.timeInput)) {
            binding.timeInput.error = getString(R.string.substitution_date_error)
            binding.timeInput.requestFocus()
            return
        }

        AlertDialog.Builder(requireContext())
            .setTitle(R.string.substitution_update_confirm_title)
            .setMessage(getString(R.string.substitution_update_confirm_message, substitution.employeeName))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.accept) { _: DialogInterface, _: Int ->
                updateCurrentSubstitutionExpiration()
            }
            .show()
    }

    private fun deleteCurrentSubstitution(substitutionId: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            showProgress()
            val result = withContext(Dispatchers.IO) {
                deleteSubstitutionUseCase(
                    token = getToken(),
                    substitutionId = substitutionId
                )
            }
            hideProgress()

            if (!isAdded) {
                return@launch
            }

            result.fold(
                { exception -> showDeleteSubstitutionError(exception) },
                { message ->
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                    clearForm()
                    updateActionButtons()
                }
            )
        }
    }

    private fun updateCurrentSubstitutionExpiration() {
        val substitution = currentSubstitution ?: return
        if (isEmpty(binding.timeInput)) {
            binding.timeInput.error = getString(R.string.substitution_date_error)
            binding.timeInput.requestFocus()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            showProgress()
            val result = withContext(Dispatchers.IO) {
                updateSubstitutionExpirationUseCase(
                    token = getToken(),
                    substitutionId = substitution.id,
                    endDate = getSelectedEndDate()
                )
            }
            hideProgress()

            if (!isAdded) {
                return@launch
            }

            result.fold(
                { exception -> showUpdateSubstitutionError(exception) },
                { message ->
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                    currentSubstitution = substitution.copy(endDate = getSelectedEndDate())
                    updateActionButtons()
                }
            )
        }
    }

    private fun showDeleteSubstitutionError(exception: Exception) {
        val message = if (exception is HttpException) {
            getString(R.string.substitution_delete_error_message, exception.code())
        } else {
            getString(
                R.string.substitution_delete_network_error_message,
                exception.messageOrClassName()
            )
        }

        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun showUpdateSubstitutionError(exception: Exception) {
        val message = if (exception is HttpException) {
            getString(R.string.substitution_update_error_message, exception.code())
        } else {
            getString(
                R.string.substitution_update_network_error_message,
                exception.messageOrClassName()
            )
        }

        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun isEmpty(view: TextView): Boolean {
        return view.text?.toString()?.trim().isNullOrEmpty()
    }

    private fun showProgress() {
        if (parent == null || !isAdded) {
            return
        }

        dialogFragmentLoader = DialogFragmentLoader().also {
            it.show(parent!!.supportFragmentManager, DialogFragmentLoader.TAG)
        }
    }

    private fun hideProgress() {
        dialogFragmentLoader?.close()
        dialogFragmentLoader = null
    }

    private fun clearForm() {
        pendingWorkerSearch?.let(searchHandler::removeCallbacks)
        selectedDepartment = null
        selectedWorker = null
        currentSubstitution = null
        binding.teamDropdown.setText("", false)
        binding.teamDropdown.error = null
        clearWorkerSelection()
        binding.positionInput.setText("")
        binding.positionInput.error = null
        binding.timeInput.setText("")
        binding.timeInput.error = null
        hasSelectedDate = false
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            parent?.onBackPressed() ?: requireActivity().onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onDestroyView() {
        pendingWorkerSearch?.let(searchHandler::removeCallbacks)
        hideProgress()
        _binding = null
        super.onDestroyView()
    }

    private fun clearWorkerSelection(clearInputs: Boolean = true) {
        workerSearchRequestId += 1
        selectedWorker = null
        clearWorkerSuggestions()
        suppressWorkerSearch = true
        if (clearInputs) {
            binding.employeeNumberInput.setText("")
            binding.nameInput.setText("", false)
        }
        suppressWorkerSearch = false
        binding.employeeNumberInput.error = null
        binding.nameInput.error = null
    }
}
