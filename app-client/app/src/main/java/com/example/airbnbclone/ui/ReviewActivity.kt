package com.example.airbnbclone.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.airbnbclone.R
import com.example.airbnbclone.databinding.ActivityReviewListBinding
import com.example.airbnbclone.model.Review

// Activity for displaying a list of user reviews for a selected listing
class ReviewListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReviewListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set status bar color
        window.statusBarColor = ContextCompat.getColor(this, R.color.black)

        // Inflate the layout using ViewBinding
        binding = ActivityReviewListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set up the top app bar as action bar
        setSupportActionBar(binding.topAppBar)

        // Get the list of reviews passed via intent
        val reviews = intent.getSerializableExtra("reviews") as? List<Review>
        val inflater = LayoutInflater.from(this)

        // Display each review in a separate card layout
        if (!reviews.isNullOrEmpty()) {
            reviews.forEach { review ->
                val reviewCard: View = inflater.inflate(R.layout.review_card, binding.reviewsListContainer, false)
                val nameView = reviewCard.findViewById<TextView>(R.id.reviewerName)
                val commentView = reviewCard.findViewById<TextView>(R.id.reviewComment)

                nameView.text = review.reviewer_name ?: "Anonymous"
                commentView.text = review.comments

                binding.reviewsListContainer.addView(reviewCard)
            }
        } else {
            // If no reviews are present, show a placeholder message
            val textView = TextView(this)
            textView.text = "No reviews yet."
            textView.setPadding(0, 16, 0, 0)
            binding.reviewsListContainer.addView(textView)
        }
    }

    // Inflate top-right menu (e.g., logout option)
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    // Handle logout action
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                performLogout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // Redirect to LoginActivity and clear back stack
    private fun performLogout() {
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
