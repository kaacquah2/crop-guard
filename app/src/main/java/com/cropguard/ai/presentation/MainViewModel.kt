package com.cropguard.ai.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cropguard.ai.domain.repository.AuthRepository
import com.scottyab.rootbeer.RootBeer
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _isRooted = MutableStateFlow(false)
    val isRooted = _isRooted.asStateFlow()

    init {
        checkRoot()
    }

    fun onResume() {
        viewModelScope.launch {
            authRepository.markUserActive()
        }
    }

    private fun checkRoot() {
        val rootBeer = RootBeer(context)
        _isRooted.value = rootBeer.isRooted
    }
}
