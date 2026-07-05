package studio.credson.syntaxdex.ui.screens.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import studio.credson.syntaxdex.data.repository.CreatureRepository
import studio.credson.syntaxdex.data.repository.UserRepository
import studio.credson.syntaxdex.domain.model.Creature
import javax.inject.Inject

data class QCMOption(val text: String, val isCorrect: Boolean)

enum class SessionStep { FLASHCARD, QCM, RESULT }

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val creatureRepository: CreatureRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _creatures = MutableStateFlow<List<Creature>>(emptyList())
    private var allCreatureNames: List<String> = emptyList()
    
    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex

    private val _currentStep = MutableStateFlow(SessionStep.FLASHCARD)
    val currentStep: StateFlow<SessionStep> = _currentStep

    private val _currentOptions = MutableStateFlow<List<QCMOption>>(emptyList())
    val currentOptions: StateFlow<List<QCMOption>> = _currentOptions

    private val _lastAnswerCorrect = MutableStateFlow(false)
    val lastAnswerCorrect: StateFlow<Boolean> = _lastAnswerCorrect

    private val _sessionComplete = MutableStateFlow(false)
    val sessionComplete: StateFlow<Boolean> = _sessionComplete

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    val totalCreatures: Int
        get() = _creatures.value.size

    val currentCreature: StateFlow<Creature?> =
        combine(_creatures, _currentIndex) { list, index ->
            list.getOrNull(index)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    init {
        viewModelScope.launch {
            _creatures.value = creatureRepository.getTodaySession()
            allCreatureNames = creatureRepository.getAllCreatures().first().map { it.name }
            generateOptions()
            _isLoading.value = false
        }
    }

    private fun generateOptions() {
        val current = currentCreature.value ?: return
        
        val correct = current.name
        val wrongPool = allCreatureNames
            .filter { it != correct }
            .shuffled()
            .take(3)
            
        _currentOptions.value = (wrongPool + listOf(correct))
            .shuffled()
            .map { name ->
                QCMOption(
                    text = name,
                    isCorrect = name == correct
                )
            }
    }

    fun onFlashcardRevealed() {
        _currentStep.value = SessionStep.QCM
    }

    fun onAnswerSelected(option: QCMOption) {
        _lastAnswerCorrect.value = option.isCorrect
        viewModelScope.launch {
            currentCreature.value?.let { creature ->
                creatureRepository.recordAnswer(
                    creature = creature,
                    wasCorrect = option.isCorrect,
                    stepType = "QCM"
                )
                userRepository.updateStreak()
            }
        }
        _currentStep.value = SessionStep.RESULT
    }

    fun onNextCreature() {
        if (_currentIndex.value + 1 >= _creatures.value.size) {
            _sessionComplete.value = true
        } else {
            _currentIndex.value++
            _currentStep.value = SessionStep.FLASHCARD
            generateOptions()
        }
    }
}
