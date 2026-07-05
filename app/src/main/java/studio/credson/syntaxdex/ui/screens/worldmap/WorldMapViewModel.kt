package studio.credson.syntaxdex.ui.screens.worldmap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import studio.credson.syntaxdex.data.repository.CreatureRepository
import studio.credson.syntaxdex.domain.model.World
import studio.credson.syntaxdex.domain.model.Worlds
import javax.inject.Inject

data class WorldProgress(
    val world: World,
    val captured: Int,
    val total: Int,
    val percentage: Float
)

@HiltViewModel
class WorldMapViewModel @Inject constructor(
    private val creatureRepository: CreatureRepository
) : ViewModel() {

    private val _worldProgresses = MutableStateFlow<List<WorldProgress>>(emptyList())
    val worldProgresses: StateFlow<List<WorldProgress>> = _worldProgresses

    init {
        viewModelScope.launch {
            // Combine flows for all worlds
            val flows = Worlds.all.map { world ->
                combine(
                    creatureRepository.getCapturedCountByWorld(world.id),
                    creatureRepository.getTotalCountByWorld(world.id)
                ) { captured, total ->
                    WorldProgress(
                        world = world,
                        captured = captured,
                        total = total,
                        percentage = if (total == 0) 0f else captured.toFloat() / total
                    )
                }
            }

            combine(flows) { array ->
                array.toList()
            }.collect { list ->
                _worldProgresses.value = list
            }
        }
    }
}
