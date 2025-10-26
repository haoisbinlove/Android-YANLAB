package com.yanlab.app.presentation.study.exam

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yanlab.app.domain.study.model.CheckInRecord
import com.yanlab.app.domain.study.model.ExamType
import com.yanlab.app.domain.study.repository.ExamRepository
import com.yanlab.app.domain.study.usecase.ImportExamBanksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import timber.log.Timber
import java.util.Calendar
import javax.inject.Inject

/**
 * 考公考公！ViewModel
 * 
 * 负责题库管理、打卡记录、统计数据
 */
@HiltViewModel
class ExamViewModel @Inject constructor(
    private val examRepository: ExamRepository,
    private val importExamBanksUseCase: ImportExamBanksUseCase
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ExamUiState())
    val uiState: StateFlow<ExamUiState> = _uiState.asStateFlow()
    
    init {
        Timber.d("ExamViewModel initialized")
        loadData()
    }
    
    /**
     * 加载所有数据
     */
    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            try {
                // 并行加载题库、打卡记录、统计数据
                combine(
                    examRepository.getAllQuestionBanks(),
                    loadCheckInData(),
                    loadStatistics()
                ) { banks, checkInData, stats ->
                    Triple(banks, checkInData, stats)
                }.catch { e ->
                    Timber.e(e, "Failed to load exam data")
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = "数据加载失败: ${e.message}"
                        ) 
                    }
                }.collect { (banks, checkInData, stats) ->
                    Timber.d("Loaded ${banks.size} question banks")
                    updateBanksState(banks, checkInData, stats)
                }
            } catch (e: Exception) {
                Timber.e(e, "Unexpected error loading exam data")
                _uiState.update { 
                    it.copy(
                        isLoading = false, 
                        error = "数据加载失败"
                    ) 
                }
            }
        }
    }
    
    /**
     * 加载打卡数据
     */
    private suspend fun loadCheckInData(): Flow<Triple<List<CheckInRecord>, Int, Boolean>> {
        return flow {
            // 获取最近30天的打卡记录
            val endDate = System.currentTimeMillis()
            val startDate = endDate - (30L * 24 * 60 * 60 * 1000)  // 30天前
            
            val records = examRepository.getCheckInRecords(startDate, endDate).first()
            val consecutiveDays = examRepository.getConsecutiveCheckInDays()
            val hasCheckedToday = examRepository.hasCheckedInToday()
            
            emit(Triple(records, consecutiveDays, hasCheckedToday))
        }
    }
    
    /**
     * 加载统计数据
     */
    private suspend fun loadStatistics(): Flow<Triple<Int, Int, Float>> {
        return flow {
            val banks = examRepository.getAllQuestionBanks().first()
            val totalQuestions = banks.sumOf { it.totalQuestions }
            val completedQuestions = banks.sumOf { it.completedQuestions }
            val avgCorrectRate = if (banks.isNotEmpty()) {
                banks.map { it.correctRate }.average().toFloat()
            } else {
                0f
            }
            emit(Triple(totalQuestions, completedQuestions, avgCorrectRate))
        }
    }
    
    /**
     * 更新题库状态
     */
    private fun updateBanksState(
        allBanks: List<com.yanlab.app.domain.study.model.QuestionBank>,
        checkInData: Triple<List<CheckInRecord>, Int, Boolean>,
        stats: Triple<Int, Int, Float>
    ) {
        val currentType = _uiState.value.selectedType
        val filtered = allBanks.filter { it.type == currentType }
        
        val (records, consecutiveDays, hasCheckedToday) = checkInData
        val (totalQuestions, completedQuestions, avgCorrectRate) = stats
        
        _uiState.update {
            ExamUiState(
                isLoading = false,
                allBanks = allBanks,
                filteredBanks = filtered,
                selectedType = currentType,
                checkInRecords = records,
                consecutiveDays = consecutiveDays,
                hasCheckedInToday = hasCheckedToday,
                totalCheckInDays = records.size,
                totalBanks = filtered.size,
                totalQuestions = totalQuestions,
                completedQuestions = completedQuestions,
                averageCorrectRate = avgCorrectRate,
                snackbarMessage = it.snackbarMessage,
                showCheckInDialog = it.showCheckInDialog
            )
        }
    }
    
    /**
     * 选择考试类型
     */
    fun selectExamType(type: ExamType) {
        Timber.d("Selected exam type: ${type.displayName}")
        _uiState.update { 
            val filtered = it.allBanks.filter { bank -> bank.type == type }
            it.copy(
                selectedType = type,
                filteredBanks = filtered,
                totalBanks = filtered.size
            ) 
        }
    }
    
    /**
     * 打卡
     */
    fun checkIn(questionCount: Int = 0, duration: Int = 0) {
        viewModelScope.launch {
            try {
                val today = getTodayTimestamp()
                val record = CheckInRecord(
                    date = today,
                    questionCount = questionCount,
                    duration = duration
                )
                
                examRepository.addCheckInRecord(record)
                
                _uiState.update { 
                    it.copy(
                        hasCheckedInToday = true,
                        consecutiveDays = it.consecutiveDays + 1,
                        snackbarMessage = "打卡成功！已连续 ${it.consecutiveDays + 1} 天 🔥",
                        showCheckInDialog = false
                    ) 
                }
                
                Timber.d("Check-in successful")
            } catch (e: Exception) {
                Timber.e(e, "Failed to check in")
                _uiState.update { 
                    it.copy(snackbarMessage = "打卡失败: ${e.message}") 
                }
            }
        }
    }
    
    /**
     * 显示打卡对话框
     */
    fun showCheckInDialog() {
        _uiState.update { it.copy(showCheckInDialog = true) }
    }
    
    /**
     * 隐藏打卡对话框
     */
    fun dismissCheckInDialog() {
        _uiState.update { it.copy(showCheckInDialog = false) }
    }
    
    /**
     * 清除 Snackbar 消息
     */
    fun clearSnackbarMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
    
    /**
     * 刷新数据
     */
    fun refresh() {
        loadData()
    }
    
    /**
     * 导入题库数据（首次启动）
     */
    fun importQuestionBanks() {
        viewModelScope.launch {
            importExamBanksUseCase()
                .onSuccess {
                    Timber.d("Question banks imported successfully")
                    loadData()
                }
                .onFailure { e ->
                    Timber.e(e, "Failed to import question banks")
                    _uiState.update { 
                        it.copy(snackbarMessage = "题库导入失败") 
                    }
                }
        }
    }
    
    /**
     * 获取今天的时间戳（只保留日期）
     */
    private fun getTodayTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}

