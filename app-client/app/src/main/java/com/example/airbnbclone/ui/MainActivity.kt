package com.example.airbnbclone.ui

import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.airbnbclone.R
import com.example.airbnbclone.api.ApiClient
import com.example.airbnbclone.databinding.ActivityMainBinding

// Main screen that displays listings, supports search, sorting, and infinite scroll
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var listingAdapter: ListingAdapter

    private var currentPage = 0
    private val pageSize = 10
    private var isLoading = false
    private var isFiltered = false
    private var currentSortOrder: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set status bar color
        window.statusBarColor = ContextCompat.getColor(this, R.color.black)

        // Initialize view binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set the toolbar as the app bar
        setSupportActionBar(binding.topAppBar)

        // Set up RecyclerView, search, sort, and load initial listings
        setupRecyclerView()
        setupSearch()
        setupSortSpinner()
        fetchListings(currentPage)
    }

    // Inflate top-right options menu (logout)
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

    // Navigate back to login screen and clear activity stack
    private fun performLogout() {
        Toast.makeText(this, "Logging out...", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    // Setup listing list with infinite scroll and a scroll-to-top button
    private fun setupRecyclerView() {
        listingAdapter = ListingAdapter { listing ->
            // Navigate to listing detail when clicked
            val intent = Intent(this, DetailActivity::class.java)
            intent.putExtra("listing", listing)
            startActivity(intent)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = listingAdapter
        }

        // Handle scroll events for infinite loading and scroll button visibility
        binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val lastVisibleItem = layoutManager.findLastVisibleItemPosition()
                val totalItemCount = layoutManager.itemCount

                // Trigger next page load when scrolled to bottom
                if (!isLoading && lastVisibleItem == totalItemCount - 1) {
                    if (currentSortOrder != null) {
                        fetchSortedListings(currentPage, currentSortOrder!!)
                    } else if (!isFiltered) {
                        fetchListings(currentPage)
                    }
                }

                // Toggle scroll-to-top button visibility
                if (dy > 10) {
                    binding.scrollToTopButton.visibility = View.VISIBLE
                } else if (dy < -10) {
                    binding.scrollToTopButton.visibility = View.GONE
                }
            }
        })

        // Scroll to top when button is clicked
        binding.scrollToTopButton.setOnClickListener {
            binding.recyclerView.smoothScrollToPosition(0)
            binding.scrollToTopButton.visibility = View.GONE
        }
    }

    // Fetch unfiltered listings (paginated)
    private fun fetchListings(page: Int) {
        isLoading = true
        listingAdapter.showLoadingFooter(true)

        ApiClient.getListings(page, pageSize) { listings ->
            runOnUiThread {
                listingAdapter.appendList(listings)
                isLoading = false
                listingAdapter.showLoadingFooter(false)
                if (page == 0) {
                    binding.recyclerView.scrollToPosition(0)
                }
                currentPage++
            }
        }
    }

    // Fetch listings sorted by user-selected criteria (asc or desc)
    private fun fetchSortedListings(page: Int, sortOrder: String) {
        isLoading = true
        listingAdapter.showLoadingFooter(true)

        ApiClient.getSortedListings(page, pageSize, sortOrder) { listings ->
            runOnUiThread {
                listingAdapter.appendList(listings)
                isLoading = false
                listingAdapter.showLoadingFooter(false)
                if (page == 0) {
                    binding.recyclerView.scrollToPosition(0)
                }
                currentPage++
            }
        }
    }

    // Set up search functionality to find listings by name
    private fun setupSearch() {
        binding.searchButton.setOnClickListener {
            val query = binding.searchInput.text.toString().trim()
            if (query.isNotEmpty()) {
                isFiltered = true
                currentPage = 0
                listingAdapter.submitList(emptyList())

                ApiClient.searchListingsByName(query) { result ->
                    runOnUiThread {
                        listingAdapter.submitList(result)
                        isLoading = false
                        binding.recyclerView.scrollToPosition(0)
                    }
                }
            } else {
                Toast.makeText(this, "Enter a search term", Toast.LENGTH_SHORT).show()
            }
        }

        // Handle clear icon click inside the search bar
        binding.searchInput.setOnTouchListener { v, event ->
            val DRAWABLE_END = 2
            if (event.action == MotionEvent.ACTION_UP) {
                val clearIcon = binding.searchInput.compoundDrawables[DRAWABLE_END]
                if (clearIcon != null &&
                    event.rawX >= (binding.searchInput.right - clearIcon.bounds.width() - binding.searchInput.paddingEnd)
                ) {
                    binding.searchInput.text?.clear()
                    binding.searchInput.clearFocus()
                    resetToDefault()
                    v.performClick()
                    return@setOnTouchListener true
                }
            }
            false
        }
    }

    // Reset state to show unfiltered, unsorted listings
    private fun resetToDefault() {
        isFiltered = false
        currentSortOrder = null
        currentPage = 0
        listingAdapter.submitList(emptyList())
        fetchListings(currentPage)
    }

    // Set up spinner to sort listings by price (asc or desc)
    private fun setupSortSpinner() {
        val items = listOf("Sort by Price", "Price: Low to High", "Price: High to Low")
        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            items
        ) {
            override fun getView(position: Int, convertView: View?, parent: android.view.ViewGroup): View {
                val view = super.getView(position, convertView, parent) as TextView
                view.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_sort, 0, 0, 0)
                view.compoundDrawablePadding = 8
                return view
            }
        }

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.sortSpinner.adapter = adapter

        binding.sortSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            var isFirst = true

            override fun onItemSelected(parent: AdapterView<*>, view: View?, pos: Int, id: Long) {
                if (isFirst) {
                    isFirst = false
                    return
                }

                currentPage = 0
                isLoading = false
                listingAdapter.submitList(emptyList())

                currentSortOrder = when (pos) {
                    1 -> "asc"
                    2 -> "desc"
                    else -> null
                }

                if (currentSortOrder != null) {
                    isFiltered = true
                    fetchSortedListings(currentPage, currentSortOrder!!)
                } else {
                    resetToDefault()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Required override - no implementation needed
            }
        }
    }
}
