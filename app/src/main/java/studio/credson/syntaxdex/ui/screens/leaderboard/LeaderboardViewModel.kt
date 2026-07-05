package studio.credson.syntaxdex.ui.screens.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import studio.credson.syntaxdex.data.remote.firestore.DuelRepository
import studio.credson.syntaxdex.domain.model.LeaderboardEntry
import javax.inject.Inject

@HiltViewModel
class LeaderboardViewModel @Inject constructor(
    private val duelRepository: DuelRepository
) : ViewModel() {

    private val _entries = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val entries: StateFlow<List<LeaderboardEntry>> = _entries

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    val myUid: String? = FirebaseAuth.getInstance().currentUser?.uid

    init {
        viewModelScope.launch {
            try {
                _entries.value = duelRepository.getLeaderboard()
            } catch (e: Exception) {
                // Leaderboard vide si Firestore inaccessible
                _entries.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
