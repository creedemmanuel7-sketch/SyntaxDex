package studio.credson.syntaxdex.ui.screens.duel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import studio.credson.syntaxdex.data.remote.firestore.DuelRepository
import studio.credson.syntaxdex.data.repository.CreatureRepository
import studio.credson.syntaxdex.data.repository.UserRepository
import studio.credson.syntaxdex.domain.model.Duel
import studio.credson.syntaxdex.domain.model.DuelQuestion
import javax.inject.Inject

@HiltViewModel
class DuelViewModel @Inject constructor(
    private val duelRepository: DuelRepository,
    private val creatureRepository: CreatureRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _activeDuels = MutableStateFlow<List<Duel>>(emptyList())
    val activeDuels: StateFlow<List<Duel>> = _activeDuels

    private val _currentDuel = MutableStateFlow<Duel?>(null)
    val currentDuel: StateFlow<Duel?> = _currentDuel

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex

    private val _myAnswers = MutableStateFlow<List<Boolean>>(emptyList())
    val myAnswers: StateFlow<List<Boolean>> = _myAnswers

    private val _duelComplete = MutableStateFlow(false)
    val duelComplete: StateFlow<Boolean> = _duelComplete

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val mutableAnswers = mutableListOf<Boolean>()

    init {
        loadMyDuels()
    }

    fun loadMyDuels() {
        viewModelScope.launch {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
            try {
                _activeDuels.value = duelRepository.getMyActiveDuels(uid)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun createDuel(opponentId: String, opponentPseudo: String) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val captured = creatureRepository.getTodaySession()
                    .filter { it.isCaptured }
                
                val allCreatures = creatureRepository.getTodaySession()

                val questions = captured.take(10).map { c ->
                    val wrongOptions = allCreatures
                        .filter { it.id != c.id }
                        .shuffled()
                        .take(3)
                        .map { it.name }
                    DuelQuestion(
                        creatureId = c.id,
                        creatureName = c.name,
                        correctAnswer = c.name,
                        options = (wrongOptions + c.name).shuffled()
                    )
                }

                duelRepository.createDuel(opponentId, opponentPseudo, questions)
                loadMyDuels()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun selectDuel(duel: Duel) {
        _currentDuel.value = duel
        _currentQuestionIndex.value = 0
        _duelComplete.value = false
        mutableAnswers.clear()
        _myAnswers.value = emptyList()
    }

    fun answerQuestion(selectedOption: String) {
        val duel = _currentDuel.value ?: return
        val q = duel.questions.getOrNull(_currentQuestionIndex.value) ?: return
        val isCorrect = selectedOption == q.correctAnswer
        mutableAnswers.add(isCorrect)
        _myAnswers.value = mutableAnswers.toList()

        if (_currentQuestionIndex.value + 1 >= duel.questions.size) {
            submitMyAnswers()
        } else {
            _currentQuestionIndex.value++
        }
    }

    private fun submitMyAnswers() {
        viewModelScope.launch {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
            val duel = _currentDuel.value ?: return@launch
            val isChallenger = duel.challengerId == uid
            try {
                duelRepository.submitAnswers(duel.id, mutableAnswers.toList(), isChallenger)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _duelComplete.value = true
            }
        }
    }
}
