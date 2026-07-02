package com.aniketproduction.apiintegrationtodo.presentation.view

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.aniketproduction.apiintegrationtodo.presentation.viewmodel.TodoViewModel
import com.aniketproduction.apiintegrationtodo.data.remote.RetrofitInstance
import com.aniketproduction.apiintegrationtodo.data.repository.TodoRepositoryImpl
import com.aniketproduction.apiintegrationtodo.databinding.ActivityMainBinding
import com.aniketproduction.apiintegrationtodo.presentation.adapter.TodoAdapter
 import com.aniketproduction.apiintegrationtodo.presentation.viewmodel.TodoViewModelFactory
import com.aniketproduction.apiintegrationtodo.utils.NetworkUtils

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: TodoViewModel
    private lateinit var adapter: TodoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val repository = TodoRepositoryImpl(RetrofitInstance.api)
        val factory = TodoViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[TodoViewModel::class.java]

        setupRecyclerView()
        setupObservers()
        setupClickListeners()

        loadInitialData()
    }

    private fun setupRecyclerView() {
        adapter = TodoAdapter { todoItem ->
            if (NetworkUtils.isInternetAvailable(this)) {
                val dialog = TodoDetailsDialog.newInstance(todoItem.id)
                dialog.setViewModel(viewModel)
                dialog.show(supportFragmentManager, "TodoDetailsDialog")
            } else {
                Toast.makeText(this, "Network connection unavailable.", Toast.LENGTH_SHORT).show()
            }
        }
        binding.rvTodos.layoutManager = LinearLayoutManager(this)
        binding.rvTodos.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.todoList.observe(this) { list ->
            adapter.submitList(list) // DiffUtil handles the UI thread safely
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(this) { error ->
            error?.let {
                Toast.makeText(this, "API Error: $it", Toast.LENGTH_LONG).show()
                Log.e("TodoAPI_Error", "Network/Parsing Failure: $it")
                viewModel.clearErrorState()
            }
        }
    }

    private fun setupClickListeners() {
        binding.fabAddTodo.setOnClickListener {
            if (NetworkUtils.isInternetAvailable(this)) {
                val dialog = TodoDetailsDialog.newInstance(null)
                dialog.setViewModel(viewModel)
                dialog.show(supportFragmentManager, "TodoDetailsDialog")
            } else {
                Toast.makeText(this, "Active data link required.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadInitialData() {
        if (NetworkUtils.isInternetAvailable(this)) {
            viewModel.getTodos()
        } else {
            Toast.makeText(this, "Offline condition detected. Check device parameters.", Toast.LENGTH_LONG).show()
        }
    }
}

