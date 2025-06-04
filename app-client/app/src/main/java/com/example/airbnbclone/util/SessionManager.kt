import android.content.Context
import android.content.SharedPreferences

// Manages user session data using SharedPreferences
class SessionManager(context: Context) {

    // Reference to SharedPreferences storage with private access
    private val prefs: SharedPreferences = context.getSharedPreferences("airbnb_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val AUTH_TOKEN = "AUTH_TOKEN"     // Key for auth token
        private const val USERNAME = "USERNAME"         // Key for username
        private const val USER_ID = "USER_ID"           // Key for user ID
    }

    // Stores user's token, username, and ID after successful login
    fun saveUserDetails(token: String, username: String, userId: Int) {
        prefs.edit()
            .putString(AUTH_TOKEN, token)
            .putString(USERNAME, username)
            .putInt(USER_ID, userId)
            .apply()
    }

    // Retrieves stored auth token, or null if not set
    fun fetchAuthToken(): String? = prefs.getString(AUTH_TOKEN, null)

    // Retrieves stored username
    fun getUsername(): String? = prefs.getString(USERNAME, null)

    // Retrieves stored user ID, or -1 if not found
    fun getUserId(): Int = prefs.getInt(USER_ID, -1)

    // Clears all saved session data (e.g., on logout)
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
