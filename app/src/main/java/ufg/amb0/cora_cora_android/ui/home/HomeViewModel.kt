package ufg.amb0.cora_cora_android.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ufg.amb0.cora_cora_android.data.HomeRepository
import ufg.amb0.cora_cora_android.data.dto.HomeData

sealed class HomeScreenState {
    data object Loading : HomeScreenState()
    data class Success(val data: HomeData) : HomeScreenState()
    data class Error(val message: String) : HomeScreenState()
}

class HomeViewModel(
    private val repository: HomeRepository = HomeRepository()
) : ViewModel() {

    private val _state = MutableStateFlow<HomeScreenState>(HomeScreenState.Loading)
    val state: StateFlow<HomeScreenState> = _state.asStateFlow()

    fun loadHomeData(userId: String) {
        viewModelScope.launch {
            _state.value = HomeScreenState.Loading
            try {
                val data = repository.loadHomeData(userId)
                _state.value = HomeScreenState.Success(data)
            } catch (e: Exception) {
                _state.value = HomeScreenState.Error(
                    e.message ?: "No se pudieron cargar los datos"
                )
            }
        }
    }
}
