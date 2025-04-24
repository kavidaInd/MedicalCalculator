package com.vikasbhardwaj.medicalcalculator.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vikasbhardwaj.medicalcalculator.data.remote.dto.Calculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    private val _mostUsedCalculators = MutableStateFlow<List<Calculator>>(emptyList())
    val mostUsedCalculators: StateFlow<List<Calculator>> = _mostUsedCalculators.asStateFlow()

    init {
        loadMostUsedCalculators()
    }

    private fun loadMostUsedCalculators() {
        val mockCalculators = listOf(
            Calculator(
                id = "101",
                name = "BMI Calculator",
                description = ""
            ),
            Calculator(
                id = "1407",
                name = "GFR Calculator",
                description = ""
            ),
            Calculator(
                id = "105",
                name = "MAP Calculator",
                description = ""
            ),
            Calculator(
                id = "1303",
                name = "BSA Calculator",
                description = ""
            )
        )
        viewModelScope.launch {
            _mostUsedCalculators.emit(mockCalculators)
        }
    }
}
