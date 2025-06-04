package com.example.airbnbclone.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.airbnbclone.databinding.ActivityAboutBinding
import androidx.core.content.ContextCompat
import com.example.airbnbclone.R

// Activity to display static "About" information about the app and developers
class AboutActivity : AppCompatActivity() {

    // View binding instance for accessing views in activity_about.xml
    private lateinit var binding: ActivityAboutBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set the status bar color to match the app's theme
        window.statusBarColor = ContextCompat.getColor(this, R.color.black)

        // Inflate the layout using ViewBinding
        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set up the Material Toolbar as the activity's action bar
        setSupportActionBar(binding.topAppBar)
    }
}
