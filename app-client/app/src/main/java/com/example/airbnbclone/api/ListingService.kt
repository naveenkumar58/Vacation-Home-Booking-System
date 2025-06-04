package com.example.airbnbclone.api

import com.example.airbnbclone.model.Listing
import com.example.airbnbclone.model.Review
import com.example.airbnbclone.model.SortedListingResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.PUT

// Retrofit interface defining endpoints for listing-related operations
interface ListingService {

    // GET /listings?page=X&size=Y
    // Fetches a paginated list of listings
    @GET("listings")
    fun getListings(@Query("page") page: Int, @Query("size") size: Int): Call<List<Listing>>

    // GET /listings/sorted?page=X&size=Y&order=Z
    // Fetches listings sorted by specified order (e.g., price, rating)
    @GET("listings/sorted")
    fun getSortedListings(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("order") order: String
    ): Call<SortedListingResponse>

    // GET /listings/name/{name}
    // Searches for a listing by its name
    @GET("listings/name/{name}")
    fun searchByName(@Path("name") name: String): Call<Listing>

    // PUT /listings/{id}
    // Submits a review for a specific listing
    @PUT("listings/{id}")
    fun postReview(
        @Path("id") ListingId: String,
        @Body review: Review
    ): Call<Void>
}
