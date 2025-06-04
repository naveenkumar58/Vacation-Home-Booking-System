package com.example.airbnbclone.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.example.airbnbclone.R
import com.example.airbnbclone.databinding.ActivityDetailBinding
import com.example.airbnbclone.model.Listing

// Activity for displaying detailed information about a selected listing
class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private var currentListing: Listing? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set custom status bar color
        window.statusBarColor = ContextCompat.getColor(this, R.color.black)

        // Initialize view binding
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set up the toolbar
        setSupportActionBar(binding.topAppBar)

        // Retrieve listing object and review scores from intent
        currentListing = intent.getSerializableExtra("listing") as? Listing

        val rating = intent.getIntExtra("review_score_rating", 0)
        val accuracy = intent.getIntExtra("review_score_accuracy", 0)
        val cleanliness = intent.getIntExtra("review_score_cleanliness", 0)
        val checkin = intent.getIntExtra("review_score_checkin", 0)
        val communication = intent.getIntExtra("review_score_communication", 0)
        val location = intent.getIntExtra("review_score_location", 0)
        val value = intent.getIntExtra("review_score_value", 0)

        // Format review scores into a readable string
        val reviewScoresText = """
            Rating: $rating
            Accuracy: $accuracy
            Cleanliness: $cleanliness
            Check-in: $checkin
            Communication: $communication
            Location: $location
            Value: $value
        """.trimIndent()
        binding.reviewScoresText.text = reviewScoresText

        // If listing is available, populate UI with its data
        currentListing?.let { listing ->
            binding.title.text = listing.name
            binding.price.text = "Price: \$${listing.price}"
            binding.address.text = listing.address.street
            binding.description.text = listing.description

            // Load listing image using Glide
            Glide.with(this)
                .load(listing.images.picture_url)
                .placeholder(R.drawable.placeholder_listing)
                .error(R.drawable.placeholder_listing)
                .into(binding.imageView)

            // Show review submission dialog
            binding.reviewButton.setOnClickListener {
                val dialog = ReviewDialog(listing) { updatedListing ->
                    currentListing = updatedListing
                    Toast.makeText(this, "Review submitted!", Toast.LENGTH_SHORT).show()
                }
                dialog.show(supportFragmentManager, "reviewDialog")
            }

            // Navigate to review list screen
            binding.showReviewsButton.setOnClickListener {
                val intent = Intent(this, ReviewListActivity::class.java)
                intent.putExtra("reviews", ArrayList(currentListing?.reviews))
                startActivity(intent)
            }
        }
    }

    // Inflate top-right menu (e.g. logout button)
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    // Handle menu item clicks
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                performLogout()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    // Handle logout and redirect to login screen
    private fun performLogout() {
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
