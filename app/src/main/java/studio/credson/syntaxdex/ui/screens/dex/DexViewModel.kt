package studio.credson.syntaxdex.ui.screens.dex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import studio.credson.syntaxdex.data.repository.CreatureRepository
import studio.credson.syntaxdex.domain.model.Creature
import javax.inject.Inject

enum class DexFilter { ALL, NETZONE, AISECTOR, DEVCORE, CLOUDVAULT }
enum class RarityFilter { ALL, COMMON, RARE, EPIC, LEGENDARY }

@HiltViewModel
class DexViewModel @Inject constructor(
    private val creatureRepository: CreatureRepository
) : ViewModel() {

    private val _allCreatures = MutableStateFlow<List<Creature>>(emptyList())
    private val _activeWorldFilter = MutableStateFlow(DexFilter.ALL)
    private val _activeRarityFilter = MutableStateFlow(RarityFilter.ALL)

    val activeWorldFilter: StateFlow<DexFilter> = _activeWorldFilter
    val activeRarityFilter: StateFlow<RarityFilter> = _activeRarityFilter

    private val _filteredCreatures = MutableStateFlow<List<Creature>>(emptyList())
    val filteredCreatures: StateFlow<List<Creature>> = _filteredCreatures

    init {
        viewModelScope.launch {
            combine(
                _allCreatures,
                _activeWorldFilter,
                _activeRarityFilter
            ) { creatures, worldFilter, rarityFilter ->
                creatures.filter { c ->
                    val worldMatch = when (worldFilter) {
                        DexFilter.ALL -> true
                        DexFilter.NETZONE -> c.worldId == "netzone"
                        DexFilter.AISECTOR -> c.worldId == "aisector"
                        DexFilter.DEVCORE -> c.worldId == "devcore"
                        DexFilter.CLOUDVAULT -> c.worldId == "cloudvault"
                    }
                    val rarityMatch = when (rarityFilter) {
                        RarityFilter.ALL -> true
                        RarityFilter.COMMON -> c.rarity.ordinal == 0
                        RarityFilter.RARE -> c.rarity.ordinal == 1
                        RarityFilter.EPIC -> c.rarity.ordinal == 2
                        RarityFilter.LEGENDARY -> c.rarity.ordinal == 3
                    }
                    worldMatch && rarityMatch
                }
            }.collect {
                _filteredCreatures.value = it
            }
        }

        viewModelScope.launch {
            creatureRepository.getAllCreatures().collect {
                _allCreatures.value = it
            }
        }
    }

    fun setWorldFilter(filter: DexFilter) {
        _activeWorldFilter.value = filter
    }

    fun setRarityFilter(filter: RarityFilter) {
        _activeRarityFilter.value = filter
    }
}
