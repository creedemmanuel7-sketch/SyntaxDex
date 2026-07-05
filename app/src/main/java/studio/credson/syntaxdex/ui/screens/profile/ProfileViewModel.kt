package studio.credson.syntaxdex.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import studio.credson.syntaxdex.data.local.entity.UserProgressEntity
import studio.credson.syntaxdex.data.repository.CreatureRepository
import studio.credson.syntaxdex.data.repository.UserRepository
import studio.credson.syntaxdex.domain.model.Badge
import studio.credson.syntaxdex.domain.model.Creature
import studio.credson.syntaxdex.domain.model.Rarity
import studio.credson.syntaxdex.domain.usecase.BadgeEngine
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val creatureRepository: CreatureRepository
) : ViewModel() {

    private val _progress = MutableStateFlow<UserProgressEntity?>(null)
    val progress: StateFlow<UserProgressEntity?> = _progress

    private val _badges = MutableStateFlow<List<Badge>>(emptyList())
    val badges: StateFlow<List<Badge>> = _badges

    private val _totalCaptured = MutableStateFlow(0)
    val totalCaptured: StateFlow<Int> = _totalCaptured

    private val _totalCreatures = MutableStateFlow(0)
    val totalCreatures: StateFlow<Int> = _totalCreatures

    private val _capturedByRarity = MutableStateFlow<Map<Rarity, Int>>(emptyMap())
    val capturedByRarity: StateFlow<Map<Rarity, Int>> = _capturedByRarity

    init {
        viewModelScope.launch {
            combine(
                userRepository.getProgress(),
                creatureRepository.getAllCreatures()
            ) { prog, creatures ->
                Pair(prog, creatures)
            }.collect { (prog, creatures) ->
                _progress.value = prog
                _totalCaptured.value = creatures.count { it.isCaptured }
                _totalCreatures.value = creatures.size
                _capturedByRarity.value = Rarity.values().associateWith { rarity ->
                    creatures.count { it.isCaptured && it.rarity == rarity }
                }
                _badges.value = BadgeEngine.computeUnlockedBadges(prog, creatures)
            }
        }
    }

    fun logout() {
        FirebaseAuth.getInstance().signOut()
    }
}
