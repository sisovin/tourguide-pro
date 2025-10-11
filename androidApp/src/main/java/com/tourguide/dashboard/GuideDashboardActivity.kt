package com.tourguide.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.tourguide.R
import com.tourguide.shared.models.Tour
import kotlinx.coroutines.launch

class GuideDashboardActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var fabCreateTour: FloatingActionButton
    private lateinit var textViewTotalTours: TextView
    private lateinit var textViewActiveTours: TextView
    private lateinit var textViewAvgPrice: TextView
    private lateinit var textViewAvgDuration: TextView

    private val viewModel: GuideDashboardViewModel by viewModels()
    private lateinit var toursAdapter: ToursAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_guide_dashboard)

        initializeViews()
        setupRecyclerView()
        setupFab()
        observeViewModel()
        loadTours()
    }

    private fun initializeViews() {
        recyclerView = findViewById(R.id.recyclerViewTours)
        fabCreateTour = findViewById(R.id.fabCreateTour)
        textViewTotalTours = findViewById(R.id.textViewTotalTours)
        textViewActiveTours = findViewById(R.id.textViewActiveTours)
        textViewAvgPrice = findViewById(R.id.textViewAvgPrice)
        textViewAvgDuration = findViewById(R.id.textViewAvgDuration)
    }

    private fun setupRecyclerView() {
        toursAdapter = ToursAdapter { tour ->
            // Handle tour click - navigate to tour detail
            val intent = Intent(this, TourDetailActivity::class.java).apply {
                putExtra("tourId", tour.id)
            }
            startActivity(intent)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = toursAdapter
    }

    private fun setupFab() {
        fabCreateTour.setOnClickListener {
            val intent = Intent(this, CreateTourActivity::class.java)
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.tours.collect { tours ->
                toursAdapter.submitList(tours)
                updateStats(tours)
            }
        }

        lifecycleScope.launch {
            viewModel.error.collect { error ->
                error?.let {
                    Toast.makeText(this@GuideDashboardActivity, it, Toast.LENGTH_LONG).show()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                // Show/hide loading indicator
                findViewById<View>(R.id.progressBar)?.visibility =
                    if (isLoading) View.VISIBLE else View.GONE
            }
        }
    }

    private fun loadTours() {
        viewModel.loadGuideTours()
    }

    private fun updateStats(tours: List<Tour>) {
        textViewTotalTours.text = tours.size.toString()
        textViewActiveTours.text = tours.count { it.isActive }.toString()

        if (tours.isNotEmpty()) {
            val avgPrice = tours.map { it.price }.average()
            val avgDuration = tours.map { it.duration }.average()

            textViewAvgPrice.text = String.format("$%.2f", avgPrice)
            textViewAvgDuration.text = String.format("%.1fh", avgDuration)
        } else {
            textViewAvgPrice.text = "$0.00"
            textViewAvgDuration.text = "0h"
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh tours when returning to this activity
        loadTours()
    }
}

class ToursAdapter(private val onTourClick: (Tour) -> Unit) :
    RecyclerView.Adapter<ToursAdapter.TourViewHolder>() {

    private var tours: List<Tour> = emptyList()

    fun submitList(newTours: List<Tour>) {
        tours = newTours
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TourViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_tour_guide, parent, false)
        return TourViewHolder(view)
    }

    override fun onBindViewHolder(holder: TourViewHolder, position: Int) {
        holder.bind(tours[position])
    }

    override fun getItemCount(): Int = tours.size

    inner class TourViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textViewTitle: TextView = itemView.findViewById(R.id.textViewTitle)
        private val textViewLocation: TextView = itemView.findViewById(R.id.textViewLocation)
        private val textViewPrice: TextView = itemView.findViewById(R.id.textViewPrice)
        private val textViewStatus: TextView = itemView.findViewById(R.id.textViewStatus)

        fun bind(tour: Tour) {
            textViewTitle.text = tour.title
            textViewLocation.text = tour.location
            textViewPrice.text = String.format("$%.2f", tour.price)
            textViewStatus.text = if (tour.isActive) "Active" else "Inactive"
            textViewStatus.setTextColor(
                itemView.context.getColor(
                    if (tour.isActive) R.color.green else R.color.red
                )
            )

            itemView.setOnClickListener { onTourClick(tour) }
        }
    }
}
