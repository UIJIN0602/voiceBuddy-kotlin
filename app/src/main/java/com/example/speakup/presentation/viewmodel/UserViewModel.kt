package com.example.speakup.presentation.viewmodel

import androidx.lifecycle.ViewModel
import com.example.speakup.data.model.UserLevel
import com.example.speakup.data.model.UserModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class UserViewModel : ViewModel() {

    private val _user = MutableStateFlow(UserModel())
    val user: StateFlow<UserModel> = _user.asStateFlow()

    fun setLevel(level: UserLevel) {
        _user.update { it.copy(level = level) }
    }

    fun addXp(amount: Int) {
        _user.update { it.copy(xp = it.xp + amount) }
    }

    fun incrementStreak() {
        _user.update { it.copy(streak = it.streak + 1) }
    }
}
