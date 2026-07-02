package com.aniketproduction.apiintegrationtodo.presentation.view


import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.aniketproduction.apiintegrationtodo.databinding.DialogTodoDetailsBinding
import com.aniketproduction.apiintegrationtodo.presentation.viewmodel.TodoViewModel

class TodoDetailsDialog : DialogFragment() {

    private var _binding: DialogTodoDetailsBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: TodoViewModel
    private var todoId: Int? = null

    companion object {
        private const val ARG_TODO_ID = "todo_id"

        fun newInstance(id: Int?): TodoDetailsDialog {
            val fragment = TodoDetailsDialog()
            val args = Bundle()
            if (id != null) args.putInt(ARG_TODO_ID, id)
            fragment.arguments = args
            return fragment
        }
    }

    fun setViewModel(todoViewModel: TodoViewModel) {
        this.viewModel = todoViewModel
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogTodoDetailsBinding.inflate(LayoutInflater.from(context))
        val builder = AlertDialog.Builder(requireActivity())
        builder.setView(binding.root)

        if (arguments?.containsKey(ARG_TODO_ID) == true) {
            todoId = arguments?.getInt(ARG_TODO_ID)
        }

        setupUI()
        observeData()

        return builder.create()
    }

    private fun setupUI() {
        if (todoId == null) {
            binding.tvDialogTitle.text = "Create Task Node"
            binding.btnDelete.visibility = View.GONE
            binding.progressBarDialog.visibility = View.GONE
            binding.cbDialogCompleted.visibility = View.GONE
        } else {
            binding.tvDialogTitle.text = "Fetch Server Resource..."
            binding.btnDelete.visibility = View.VISIBLE
            binding.progressBarDialog.visibility = View.VISIBLE
            todoId?.let { viewModel.getTodoById(it) }
        }

        binding.btnSave.setOnClickListener {
            val title = binding.etTodoTitle.text.toString().trim()
            if (title.isEmpty()) {
                Toast.makeText(context, "Input cannot match empty values.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (todoId == null) {
                viewModel.addTodo(title)
            } else {
                viewModel.updateTodo(todoId!!, title, binding.cbDialogCompleted.isChecked)
            }
            dismiss()
        }

        binding.btnDelete.setOnClickListener {
            todoId?.let { id -> viewModel.deleteTodo(id) }
            dismiss()
        }

        binding.btnCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun observeData() {
        if (todoId != null) {
            viewModel.singleTodo.observe(this) { todo ->
                todo?.let {
                    binding.tvDialogTitle.text = "Modify Task Identifier"
                    binding.etTodoTitle.setText(it.title)
                    binding.cbDialogCompleted.isChecked = it.isCompleted
                    binding.progressBarDialog.visibility = View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.clearSingleTodoState()
        _binding = null
    }
}


