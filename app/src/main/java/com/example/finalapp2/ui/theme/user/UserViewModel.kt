package com.example.finalapp2.ui.theme.user

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class UserViewModel : ViewModel() {

    // Private mutable state to hold registered users (email -> password)
    private val _registeredUsers = MutableStateFlow<Map<String, String>>(emptyMap())

    // Public read-only state flow
    val registeredUsers: StateFlow<Map<String, String>> = _registeredUsers

    /**
     * Registers a new user with the given email and password.
     * @return true if registration is successful, false if email already exists.
     */
    fun registerUser(email: String, password: String): Boolean {
        return if (!_registeredUsers.value.containsKey(email)) {
            _registeredUsers.value = _registeredUsers.value + (email to password)
            true
        } else {
            false // email already exists
        }
    }

    /**
     * Validates user login credentials.
     * @return true if email and password match a registered user.
     */
    fun isValidLogin(email: String, password: String): Boolean {
        return _registeredUsers.value[email] == password
    }

    /**
     * Checks if the given email is already registered.
     * @return true if email exists, false otherwise.
     */
    fun isEmailRegistered(email: String): Boolean {
        return _registeredUsers.value.containsKey(email)
    }
}