package com.example.fyp1225

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PickupListFragment : Fragment() {

    private var status: String? = null
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvEmpty: TextView

    companion object {
        fun newInstance(status: String): PickupListFragment {
            val fragment = PickupListFragment()
            val args = Bundle()
            args.putString("status", status)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            status = it.getString("status")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_pickup_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerView)
        tvEmpty = view.findViewById(R.id.tvEmpty)

        setupRecyclerView()
        loadOrders()
    }

    private fun setupRecyclerView() {
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun loadOrders() {
        // TODO: Load orders from Firebase based on status
        // For now, show empty state
        recyclerView.visibility = View.GONE
        tvEmpty.visibility = View.VISIBLE
        tvEmpty.text = "No ${status} orders"
    }
}