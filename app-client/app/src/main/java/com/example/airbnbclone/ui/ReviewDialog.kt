package com.example.airbnbclone.ui

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.EditText
import androidx.fragment.app.DialogFragment
import com.example.airbnbclone.api.ApiClient
import com.example.airbnbclone.model.Listing
import com.example.airbnbclone.model.Review
import SessionManager

// Dialog fragment that allows a user to write and submit a review for a listing
class ReviewDialog(
    private val listing: Listing,
    private val onReviewAdded: (Listing) -> Unit  // Callback to update listing with new review
) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val editText = EditText(requireContext())  // Input field for user to type review comment

        return AlertDialog.Builder(requireContext())
            .setTitle("Add Review")
            .setView(editText)
            .setPositiveButton("Submit") { _, _ ->
                val comments = editText.text.toString()

                // Create Review object with current user's ID and name
                val review = Review(
                    reviewer_id = (SessionManager(requireContext()).getUserId() ?: "unknown").toString(),
                    reviewer_name = SessionManager(requireContext()).getUsername() ?: "Anonymous",
                    comments = comments
                )

                // Submit review via API and update listing object with new review
                ApiClient.postReview(listing.id, review) {
                    val updatedReviews = listing.reviews.toMutableList()
                    updatedReviews.add(review)

                    val updatedListing = listing.copy(reviews = updatedReviews)
                    onReviewAdded(updatedListing)
                }
            }
            .setNegativeButton("Cancel", null)  // Dismiss dialog without doing anything
            .create()
    }
}
