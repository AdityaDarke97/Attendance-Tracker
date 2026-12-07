package com.mdwc.attendancetracker.activities

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.mdwc.attendancetracker.databinding.ActivityAddSubjectBinding
import com.mdwc.attendancetracker.models.HomeViewModel
class AddSubjectActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "edit_subject_id"
        const val EXTRA_NAME = "edit_subject_name"
        const val EXTRA_TARGET = "edit_subject_target"
    }

    private lateinit var binding: ActivityAddSubjectBinding
    private val viewModel: HomeViewModel by viewModels()
    private var editId = -1L
    private val isEdit get() = editId != -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddSubjectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editId = intent.getLongExtra(EXTRA_ID, -1L)

        if (isEdit) {
            binding.submitButton.text = "Save changes"
            binding.subjectTv.text="Edit Subject"
            if (savedInstanceState == null) {
                binding.subnameEditText.setText(intent.getStringExtra(EXTRA_NAME))
                binding.targetEditText.setText(intent.getIntExtra(EXTRA_TARGET, 75).toString())
            }
        }

        binding.submitButton.setOnClickListener { saveSubject() }
        binding.back.setOnClickListener { finish() }
    }

    private fun saveSubject() {
        val name = binding.subnameEditText.text.toString().trim()
        val target = binding.targetEditText.text.toString().toIntOrNull()

        if (name.isEmpty() || target == null) {
            Toast.makeText(this, "Both fields are required!", Toast.LENGTH_LONG).show()
            return
        }
        if (target !in 1..100) {
            Toast.makeText(this, "Target must be between 1 and 100", Toast.LENGTH_LONG).show()
            return
        }

        if (isEdit) viewModel.updateSubject(editId, name, target)
        else        viewModel.addSubject(name, target)

        Toast.makeText(this, if (isEdit) "Subject updated" else "Added Subject", Toast.LENGTH_LONG).show()
        finish()
    }
}