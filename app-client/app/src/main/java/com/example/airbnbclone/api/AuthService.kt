package com.example.airbnbclone.api

import com.example.airbnbclone.model.AuthResponse
import com.example.airbnbclone.model.LoginRequest
import com.example.airbnbclone.model.SignupRequest
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

// Retrofit interface defining authentication-related API endpoints
interface AuthService {

    // Sends a POST request to /login/ with login credentials
    // Returns an AuthResponse containing the token and user info
    @POST("login/")
    fun login(@Body request: LoginRequest): Call<AuthResponse>

    // Sends a POST request to /register/ with signup details
    // Expects no response body on success (Void)
    @POST("register/")
    fun register(@Body request: SignupRequest): Call<Void>
}
