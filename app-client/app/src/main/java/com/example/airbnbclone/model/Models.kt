package com.example.airbnbclone.model

import java.io.Serializable

// Request body for login API
data class LoginRequest(
    val username: String,
    val password: String
)

// Request body for signup API
data class SignupRequest(
    val username: String,
    val email: String,
    val password: String
)

// Core data model representing a vacation listing
data class Listing(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val address: Address,
    val images: ImageData,
    val reviews: List<Review>,
    val review_scores: ReviewScores
) : Serializable  // Serializable to allow intent-based data transfer

// Sub-model for a listing's address
data class Address(
    val street: String,
    val country: String
) : Serializable

// Contains image URL of a listing
data class ImageData(
    val picture_url: String
) : Serializable

// User-generated review for a listing
data class Review(
    val reviewer_id: String,
    val reviewer_name: String,
    val comments: String
) : Serializable

// Response wrapper for sorted listings
data class SortedListingResponse(
    val content: List<Listing>
)

// Numerical scores users assign to various aspects of a listing
data class ReviewScores(
    val review_scores_accuracy: Int,
    val review_scores_cleanliness: Int,
    val review_scores_checkin: Int,
    val review_scores_communication: Int,
    val review_scores_location: Int,
    val review_scores_value: Int,
    val review_scores_rating: Int
) : Serializable

// Response body for login API
data class AuthResponse(
    val token: String,
    val user_id: Int,
    val username: String,
    val is_staff: Boolean
)
