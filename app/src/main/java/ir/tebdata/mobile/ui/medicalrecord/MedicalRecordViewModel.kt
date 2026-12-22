package ir.tebdata.mobile.ui.medicalrecord

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.tebdata.mobile.data.local.SecureConfigStore
import ir.tebdata.mobile.data.repository.MedicalRecordRepository
import ir.tebdata.mobile.domain.model.*
import ir.tebdata.mobile.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class MedicalRecordUiState(
    val isLoading: Boolean = false,
    val records: List<MedicalRecordDto> = emptyList(),

    // Pagination & Filtering
    val currentPage: Int = 1,
    val pageSize: Int = 10,
    val totalCount: Int = 0,
    val totalPages: Int = 0,
    val searchQuery: String = "",
    val selectedCategory: MedicalRecordCategory? = null,
    val filterDateQuery: String = "",
    val selectedTab: Int = 0, // 0: History, 1: New/Edit Record

    // Form fields
    val editingRecordId: String? = null,
    val formTitle: String = "",
    val formCategory: MedicalRecordCategory = MedicalRecordCategory.VISIT,
    val formRecordDate: String = "",
    val formDescription: String = "",
    val formDoctorName: String = "",
    val formCenterName: String = "",
    val existingFiles: List<MedicalRecordFileDto> = emptyList(),
    val selectedFileUris: List<Uri> = emptyList(),

    // Detail & AI Interpretation
    val selectedRecordDetail: MedicalRecordDto? = null,
    val interpretationLoading: Boolean = false,
    val activeFileInterpretation: String? = null,
    val activeFileId: String? = null,
    val showInterpretationModal: Boolean = false,
    val modalFileId: String? = null,
    val modalFileName: String? = null,

    // Feedback messages
    val message: String? = null,
    val isSuccessMessage: Boolean = false
)

@HiltViewModel
class MedicalRecordViewModel @Inject constructor(
    private val repository: MedicalRecordRepository,
    private val config: SecureConfigStore
) : ViewModel() {

    private val _state = MutableStateFlow(MedicalRecordUiState())
    val state = _state.asStateFlow()

    init {
        loadRecords(1)
    }

    fun selectTab(tab: Int) {
        _state.value = _state.value.copy(selectedTab = tab)
        if (tab == 0) {
            loadRecords(_state.value.currentPage)
        }
    }

    fun setSearchQuery(query: String) {
        _state.value = _state.value.copy(searchQuery = query)
    }

    fun setSelectedCategory(category: MedicalRecordCategory?) {
        _state.value = _state.value.copy(selectedCategory = category)
        loadRecords(1)
    }

    fun setFilterDateQuery(date: String) {
        _state.value = _state.value.copy(filterDateQuery = date)
    }

    fun applyFilters() {
        loadRecords(1)
    }

    fun clearFilters() {
        _state.value = _state.value.copy(
            searchQuery = "",
            selectedCategory = null,
            filterDateQuery = ""
        )
        loadRecords(1)
    }

    fun goToPage(page: Int) {
        if (page in 1..(_state.value.totalPages.coerceAtLeast(1))) {
            loadRecords(page)
        }
    }

    fun loadRecords(page: Int = _state.value.currentPage) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)

            val selectedCat = _state.value.selectedCategory
            val categoryVal = selectedCat?.value?.toString() ?: ""

            repository.getMedicalRecordsByUser(
                page = page,
                pageSize = _state.value.pageSize,
                search = _state.value.searchQuery,
                category = categoryVal,
                filterDate = _state.value.filterDateQuery
            ).onSuccess { paged ->
                val rawItems = paged.items.filterNotNull()
                val filteredItems = if (selectedCat != null) {
                    rawItems.filter { it.category == selectedCat.value }
                } else {
                    rawItems
                }
                _state.value = _state.value.copy(
                    isLoading = false,
                    records = filteredItems,
                    currentPage = paged.page.coerceAtLeast(1),
                    pageSize = paged.pageSize,
                    totalCount = paged.totalCount,
                    totalPages = paged.totalPages
                )
            }.onFailure { ex ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    message = ex.message ?: "خطا در دریافت لیست پرونده‌ها"
                )
            }
        }
    }

    // Form inputs update
    fun updateFormTitle(title: String) {
        _state.value = _state.value.copy(formTitle = title)
    }

    fun updateFormCategory(category: MedicalRecordCategory) {
        _state.value = _state.value.copy(formCategory = category)
    }

    fun updateFormRecordDate(date: String) {
        _state.value = _state.value.copy(formRecordDate = date)
    }

    fun updateFormDescription(desc: String) {
        _state.value = _state.value.copy(formDescription = desc)
    }

    fun updateFormDoctorName(doctor: String) {
        _state.value = _state.value.copy(formDoctorName = doctor)
    }

    fun updateFormCenterName(center: String) {
        _state.value = _state.value.copy(formCenterName = center)
    }

    fun addSelectedFiles(context: Context, uris: List<Uri>) {
        val maxMb = config.maxFileSizeMb
        if (maxMb <= 0) {
            val current = _state.value.selectedFileUris
            _state.value = _state.value.copy(selectedFileUris = current + uris)
            return
        }

        val maxBytes = maxMb * 1024L * 1024L
        val validUris = mutableListOf<Uri>()
        val rejectedFileNames = mutableListOf<String>()

        for (uri in uris) {
            val fileSize = getFileSize(context, uri)
            if (fileSize > maxBytes) {
                rejectedFileNames.add(getFileName(context, uri))
            } else {
                validUris.add(uri)
            }
        }

        val current = _state.value.selectedFileUris
        val updatedUris = current + validUris

        if (rejectedFileNames.isNotEmpty()) {
            val msg = if (rejectedFileNames.size == 1) {
                context.getString(
                    ir.tebdata.mobile.R.string.file_size_exceeded_single,
                    rejectedFileNames.first(),
                    maxMb
                )
            } else {
                context.getString(
                    ir.tebdata.mobile.R.string.file_size_exceeded_multiple,
                    rejectedFileNames.size,
                    maxMb
                )
            }
            _state.value = _state.value.copy(
                selectedFileUris = updatedUris,
                message = msg,
                isSuccessMessage = false
            )
        } else {
            _state.value = _state.value.copy(selectedFileUris = updatedUris)
        }
    }

    private fun getFileSize(context: Context, uri: Uri): Long {
        var size = 0L
        try {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (sizeIndex != -1 && cursor.moveToFirst()) {
                    size = cursor.getLong(sizeIndex)
                }
            }
        } catch (_: Exception) {}

        if (size <= 0L) {
            try {
                context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    size = afd.length
                }
            } catch (_: Exception) {}
        }
        return size
    }

    private fun getFileName(context: Context, uri: Uri): String {
        var name: String? = null
        if (uri.scheme == "content") {
            try {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1 && cursor.moveToFirst()) {
                        name = cursor.getString(index)
                    }
                }
            } catch (_: Exception) {}
        }
        if (name == null) {
            val path = uri.path
            val cut = path?.lastIndexOf('/')
            if (path != null && cut != null && cut != -1) {
                name = path.substring(cut + 1)
            }
        }
        return name ?: "file"
    }

    fun removeSelectedFile(uri: Uri) {
        val current = _state.value.selectedFileUris.toMutableList()
        current.remove(uri)
        _state.value = _state.value.copy(selectedFileUris = current)
    }

    fun deleteExistingFile(fileId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            repository.deleteFile(fileId).onSuccess {
                val updated = _state.value.existingFiles.filter { it.id != fileId }
                _state.value = _state.value.copy(
                    isLoading = false,
                    existingFiles = updated,
                    message = "فایل با موفقیت حذف شد.",
                    isSuccessMessage = true
                )
            }.onFailure { ex ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    message = ex.message ?: "خطا در حذف فایل.",
                    isSuccessMessage = false
                )
            }
        }
    }

    fun prepareEditForm(record: MedicalRecordDto) {
        val initialDate = formatRecordDateForForm(record.recordDate)

        _state.value = _state.value.copy(
            editingRecordId = record.id,
            formTitle = record.title,
            formCategory = MedicalRecordCategory.fromValue(record.category),
            formRecordDate = initialDate,
            formDescription = record.description ?: "",
            formDoctorName = record.doctorName ?: "",
            formCenterName = record.centerName ?: "",
            existingFiles = record.files,
            selectedFileUris = emptyList(),
            selectedTab = 1
        )

        // Fetch files from api/files/entity-id/{id} matching the web controller!
        viewModelScope.launch {
            val filesResult = repository.getFilesByEntityId(record.id)
            val recordResult = repository.getMedicalRecordById(record.id)

            val fullRecord = recordResult.getOrNull()
            val fetchedFiles = filesResult.getOrNull()
                ?: fullRecord?.files
                ?: record.files

            val apiDate = formatRecordDateForForm(fullRecord?.recordDate)

            if (_state.value.editingRecordId == record.id) {
                _state.value = _state.value.copy(
                    existingFiles = fetchedFiles,
                    formRecordDate = if (apiDate.isNotBlank()) apiDate else _state.value.formRecordDate,
                    formTitle = fullRecord?.title?.ifBlank { _state.value.formTitle } ?: _state.value.formTitle,
                    formDescription = fullRecord?.description ?: _state.value.formDescription,
                    formDoctorName = fullRecord?.doctorName ?: _state.value.formDoctorName,
                    formCenterName = fullRecord?.centerName ?: _state.value.formCenterName
                )
            }
        }
    }

    private fun formatRecordDateForForm(rawDate: String?): String {
        if (rawDate.isNullOrBlank()) return ""
        val isPersian = DateUtils.isPersianMode()
        if (rawDate.contains("/") && !rawDate.contains("-")) return rawDate
        val formatted = DateUtils.formatIsoDate(rawDate, isPersian = isPersian)
        return formatted
    }

    fun clearForm() {
        _state.value = _state.value.copy(
            editingRecordId = null,
            formTitle = "",
            formCategory = MedicalRecordCategory.VISIT,
            formRecordDate = "",
            formDescription = "",
            formDoctorName = "",
            formCenterName = "",
            existingFiles = emptyList(),
            selectedFileUris = emptyList(),
            selectedTab = 0
        )
    }

    fun submitForm() {
        val s = _state.value
        if (s.formTitle.isBlank()) {
            _state.value = s.copy(
                message = "لطفاً عنوان پرونده را وارد کنید.",
                isSuccessMessage = false
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, message = null)

            val recordDate = if (s.formRecordDate.isBlank()) {
                ZonedDateTime.now(ZoneId.of("Asia/Tehran"))
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"))
            } else {
                s.formRecordDate
            }

            val result = if (s.editingRecordId != null) {
                repository.updateMedicalRecord(
                    id = s.editingRecordId,
                    title = s.formTitle,
                    category = s.formCategory.value,
                    recordDate = recordDate,
                    description = s.formDescription.ifBlank { null },
                    doctorName = s.formDoctorName.ifBlank { null },
                    centerName = s.formCenterName.ifBlank { null },
                    fileUris = s.selectedFileUris
                )
            } else {
                repository.createMedicalRecord(
                    title = s.formTitle,
                    category = s.formCategory.value,
                    recordDate = recordDate,
                    description = s.formDescription.ifBlank { null },
                    doctorName = s.formDoctorName.ifBlank { null },
                    centerName = s.formCenterName.ifBlank { null },
                    fileUris = s.selectedFileUris
                )
            }

            result.onSuccess {
                val msg = if (s.editingRecordId != null) "پرونده با موفقیت ویرایش شد." else "پرونده با موفقیت ثبت شد."
                clearForm()
                _state.value = _state.value.copy(
                    isLoading = false,
                    selectedTab = 0,
                    message = msg,
                    isSuccessMessage = true
                )
                loadRecords(1)
            }.onFailure { ex ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    message = ex.message ?: "خطا در ذخیره‌سازی پرونده.",
                    isSuccessMessage = false
                )
            }
        }
    }

    fun deleteRecord(id: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            repository.deleteMedicalRecord(id).onSuccess {
                _state.value = _state.value.copy(
                    isLoading = false,
                    message = "پرونده پزشکی با موفقیت حذف شد.",
                    isSuccessMessage = true
                )
                loadRecords(_state.value.currentPage)
            }.onFailure { ex ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    message = ex.message ?: "خطا در حذف پرونده پزشکی.",
                    isSuccessMessage = false
                )
            }
        }
    }

    fun selectRecordDetail(record: MedicalRecordDto?) {
        _state.value = _state.value.copy(
            selectedRecordDetail = record,
            activeFileInterpretation = null,
            activeFileId = null
        )
    }

    // AI Interpretation Methods
    fun interpretUploadedFile(uri: Uri) {
        viewModelScope.launch {
            _state.value = _state.value.copy(interpretationLoading = true)
            repository.interpretUpload(uri).onSuccess { text ->
                _state.value = _state.value.copy(
                    interpretationLoading = false,
                    activeFileInterpretation = text
                )
            }.onFailure { ex ->
                _state.value = _state.value.copy(
                    interpretationLoading = false,
                    message = ex.message ?: "خطا در تحلیل هوشمند تصویر/فایل."
                )
            }
        }
    }

    fun getFileInterpretation(fileId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                interpretationLoading = true,
                activeFileId = fileId
            )
            repository.getFileInterpretation(fileId).onSuccess { text ->
                val updatedRecords = _state.value.records.map { rec ->
                    if (rec.files.any { it.id == fileId }) {
                        rec.copy(files = rec.files.map { f ->
                            if (f.id == fileId) f.copy(interpretationElement = JsonPrimitive(text)) else f
                        })
                    } else rec
                }
                _state.value = _state.value.copy(
                    interpretationLoading = false,
                    activeFileInterpretation = text,
                    records = updatedRecords
                )
            }.onFailure { ex ->
                _state.value = _state.value.copy(
                    interpretationLoading = false,
                    message = ex.message ?: "خطا در دریافت تحلیل فایل."
                )
            }
        }
    }

    fun reInterpretFile(fileId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                interpretationLoading = true,
                activeFileId = fileId
            )
            repository.interpretFile(fileId, force = true).onSuccess { text ->
                val updatedRecords = _state.value.records.map { rec ->
                    if (rec.files.any { it.id == fileId }) {
                        rec.copy(files = rec.files.map { f ->
                            if (f.id == fileId) f.copy(interpretationElement = JsonPrimitive(text)) else f
                        })
                    } else rec
                }
                _state.value = _state.value.copy(
                    interpretationLoading = false,
                    activeFileInterpretation = text,
                    records = updatedRecords
                )
            }.onFailure { ex ->
                _state.value = _state.value.copy(
                    interpretationLoading = false,
                    message = ex.message ?: "خطا در درخواست تحلیل مجدد."
                )
            }
        }
    }

    val baseUrl: String
        get() = repository.baseUrl

    fun openFileInterpretationModal(fileId: String, fileName: String) {
        val existingInterpretation = _state.value.records
            .flatMap { it.files }
            .firstOrNull { it.id == fileId }
            ?.interpretation

        if (!existingInterpretation.isNullOrBlank()) {
            _state.value = _state.value.copy(
                showInterpretationModal = true,
                modalFileId = fileId,
                modalFileName = fileName,
                activeFileId = fileId,
                activeFileInterpretation = existingInterpretation,
                interpretationLoading = false
            )
        } else {
            _state.value = _state.value.copy(
                showInterpretationModal = true,
                modalFileId = fileId,
                modalFileName = fileName,
                activeFileId = fileId,
                activeFileInterpretation = null,
                interpretationLoading = true
            )
            getFileInterpretation(fileId)
        }
    }

    fun closeFileInterpretationModal() {
        _state.value = _state.value.copy(
            showInterpretationModal = false,
            modalFileId = null,
            modalFileName = null
        )
    }

    fun reInterpretModalFile() {
        val fileId = _state.value.modalFileId ?: return
        reInterpretFile(fileId)
    }

    fun clearMessage() {
        _state.value = _state.value.copy(message = null)
    }
}
