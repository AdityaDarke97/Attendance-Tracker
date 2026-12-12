package com.mdwc.attendancetracker.activities

import android.os.Bundle
import android.widget.Toast
import com.mdwc.attendancetracker.R
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.mdwc.attendancetracker.databinding.ActivityAddSubjectBinding
import com.mdwc.attendancetracker.helpers.StartCountResult
import com.mdwc.attendancetracker.helpers.StartField
import com.mdwc.attendancetracker.helpers.parseStartCounts
import com.mdwc.attendancetracker.models.HomeViewModel
class AddSubjectActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "edit_subject_id"
        const val EXTRA_NAME = "edit_subject_name"
        const val EXTRA_TARGET = "edit_subject_target"
        const val EXTRA_START_ATTENDED = "edit_subject_start_attended"
        const val EXTRA_START_TOTAL = "edit_subject_start_total"
        const val EXTRA_COLOR = "edit_subject_color"
    }

    private lateinit var binding: ActivityAddSubjectBinding
    private val viewModel: HomeViewModel by viewModels()
    private var editId = -1L
    private val isEdit get() = editId != -1L
    private val colorChipIds = listOf(R.id.chip_blue, R.id.chip_purple, R.id.chip_orange,
        R.id.chip_pink, R.id.chip_cyan, R.id.chip_yellow)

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
                val total = intent.getIntExtra(EXTRA_START_TOTAL, 0)
                val index = intent.getIntExtra(EXTRA_COLOR, 0)
                binding.colorChipGrp.check(colorChipIds.getOrElse(index) { R.id.chip_blue })
                if (total > 0) {
                    binding.startAttendedEditText.setText(intent.getIntExtra(EXTRA_START_ATTENDED, 0).toString())
                    binding.startTotalEditText.setText(total.toString())
                }
            }
        }

        binding.submitButton.setOnClickListener { saveSubject() }
        binding.back.setOnClickListener { finish() }
    }

    private fun saveSubject() {
        val name = binding.subnameEditText.text.toString().trim()
        val target = binding.targetEditText.text.toString().toIntOrNull()
        val colorIndex = colorChipIds.indexOf(binding.colorChipGrp.checkedChipId).coerceAtLeast(0)


        binding.startAttendedTextLayout.error = null
        binding.startTotalTextLayout.error = null

        val counts = parseStartCounts(
            binding.startAttendedEditText.text.toString(),
            binding.startTotalEditText.text.toString()
        )

        val (startAttended, startTotal) = when (counts) {
            is StartCountResult.Valid -> counts
            is StartCountResult.Invalid -> {
                val layout = when (counts.field) {
                    StartField.ATTENDED -> binding.startAttendedTextLayout
                    StartField.TOTAL -> binding.startTotalTextLayout
                }
                layout.error = counts.message
                return
            }
        }

        if (name.isEmpty() || target == null) {
            Toast.makeText(this, "Both fields are required!", Toast.LENGTH_LONG).show()
            return
        }
        if (target !in 1..100) {
            Toast.makeText(this, "Target must be between 1 and 100", Toast.LENGTH_LONG).show()
            return
        }

        if (isEdit) viewModel.updateSubject(editId, name, target, startAttended, startTotal, colorIndex)
        else        viewModel.addSubject(name, target, startAttended, startTotal, colorIndex)

        Toast.makeText(this, if (isEdit) "Subject updated" else "Added Subject", Toast.LENGTH_LONG).show()
        finish()
    }
}