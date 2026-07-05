package studio.credson.syntaxdex.ui.screens.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import studio.credson.syntaxdex.data.local.entity.UserProgressEntity
import studio.credson.syntaxdex.data.repository.CreatureRepository
import studio.credson.syntaxdex.data.repository.UserRepository
import studio.credson.syntaxdex.domain.model.Creature
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val creatureRepository: CreatureRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _userProgress = MutableStateFlow<UserProgressEntity?>(null)
    val userProgress: StateFlow<UserProgressEntity?> = _userProgress

    private val _todayCreatures = MutableStateFlow<List<Creature>>(emptyList())
    val todayCreatures: StateFlow<List<Creature>> = _todayCreatures

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        viewModelScope.launch {
            userRepository.getProgress().collect { progress ->
                _userProgress.value = progress
            }
        }
        refreshSession()
    }

    fun refreshSession() {
        viewModelScope.launch {
            Log.d("HOMEVM", "refreshSession() démarré")
            _isLoading.value = true
            // On s'assure que le seeder a fini de peupler la base avant de charger la session
            Log.d("HOMEVM", "En attente des créatures...")
            creatureRepository.getAllCreatures().first { it.isNotEmpty() }
            Log.d("HOMEVM", "Créatures disponibles, génération session")
            val creatures = creatureRepository.getTodaySession()
            _todayCreatures.value = creatures
            Log.d("HOMEVM", "Session générée : ${creatures.size} créatures")
            _isLoading.value = false
            Log.d("HOMEVM", "isLoading = false")
        }
    }
}
