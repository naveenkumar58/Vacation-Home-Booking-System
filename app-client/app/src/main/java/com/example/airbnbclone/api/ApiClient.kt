package com.example.airbnbclone.api

import SessionManager
import com.example.airbnbclone.App
import com.example.airbnbclone.model.*
import okhttp3.OkHttpClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Singleton object to manage API calls using Retrofit
object ApiClient {

    // Base URLs for the authentication and listing services
    private const val AUTH_BASE_URL = "http://10.0.2.2:8000/auth/"
    private const val LISTING_BASE_URL = "http://10.0.2.2:8080/"

    // Session manager to store token and user details locally
    val session = SessionManager(App.context)

    // Retrofit client for authentication API
    private val authRetrofit = Retrofit.Builder()
        .baseUrl(AUTH_BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(OkHttpClient())
        .build()

    // Retrofit client for listing service API
    private val listingRetrofit = Retrofit.Builder()
        .baseUrl(LISTING_BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(OkHttpClient())
        .build()

    // API service interfaces
    private val authService = authRetrofit.create(AuthService::class.java)
    private val listingService = listingRetrofit.create(ListingService::class.java)

    // Sends login request and saves session details on success
    fun login(username: String, password: String, callback: (Boolean) -> Unit) {
        authService.login(LoginRequest(username, password)).enqueue(object : Callback<AuthResponse> {
            override fun onResponse(call: Call<AuthResponse>, response: Response<AuthResponse>) {
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    val session = SessionManager(App.context)  // Re-initialize session manager with context
                    session.saveUserDetails(body.token, body.username, body.user_id)
                    callback(true)
                } else {
                    callback(false)
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                t.printStackTrace()
                callback(false)
            }
        })
    }

    // Sends registration request to the backend
    fun signup(username: String, email: String, password: String, callback: (Boolean) -> Unit) {
        authService.register(SignupRequest(username, email, password)).enqueue(retrofitCallback { response ->
            callback(response.isSuccessful)
        })
    }

    // Fetches paginated listings from backend
    fun getListings(page: Int, size: Int, callback: (List<Listing>) -> Unit) {
        listingService.getListings(page, size).enqueue(retrofitCallback { response ->
            callback(response.body() ?: emptyList())
        })
    }

    // Fetches sorted listings based on the specified order
    fun getSortedListings(page: Int, size: Int, order: String, callback: (List<Listing>) -> Unit) {
        listingService.getSortedListings(page, size, order).enqueue(object : Callback<SortedListingResponse> {
            override fun onResponse(call: Call<SortedListingResponse>, response: Response<SortedListingResponse>) {
                val listings = response.body()?.content ?: emptyList()
                callback(listings)
            }

            override fun onFailure(call: Call<SortedListingResponse>, t: Throwable) {
                t.printStackTrace()
                callback(emptyList())
            }
        })
    }

    // Searches for listings by name
    fun searchListingsByName(name: String, callback: (List<Listing>) -> Unit) {
        listingService.searchByName(name).enqueue(object : Callback<Listing> {
            override fun onResponse(call: Call<Listing>, response: Response<Listing>) {
                response.body()?.let {
                    callback(listOf(it))
                } ?: callback(emptyList())
            }

            override fun onFailure(call: Call<Listing>, t: Throwable) {
                t.printStackTrace()
                callback(emptyList())
            }
        })
    }

    // Sends a PUT request to submit a review for a listing
    fun postReview(listingId: String, review: Review, callback: () -> Unit) {
        listingService.postReview(listingId, review).enqueue(retrofitCallback {
            callback()
        })
    }

    // Generic Retrofit callback helper function
    private fun <T> retrofitCallback(onResponse: (Response<T>) -> Unit): Callback<T> {
        return object : Callback<T> {
            override fun onResponse(call: Call<T>, response: Response<T>) {
                onResponse(response)
            }

            override fun onFailure(call: Call<T>, t: Throwable) {
                t.printStackTrace()
            }
        }
    }
}
