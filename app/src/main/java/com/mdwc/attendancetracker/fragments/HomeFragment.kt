package com.mdwc.attendancetracker.fragments

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.mdwc.attendancetracker.R
import com.mdwc.attendancetracker.activities.AddSubjectActivity
import com.mdwc.attendancetracker.activities.CalendarActivity
import com.mdwc.attendancetracker.adapters.SubjectAdapter
import com.mdwc.attendancetracker.databinding.FragmentHomeBinding
import com.mdwc.attendancetracker.helpers.OverallStatus
import com.mdwc.attendancetracker.helpers.OverallUiState
import com.mdwc.attendancetracker.helpers.colorRes
import com.mdwc.attendancetracker.models.HomeViewModel
import com.mdwc.attendancetracker.models.SubjectWithStats
import kotlinx.coroutines.launch
import kotlin.math.ceil

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val binding = FragmentHomeBinding.bind(view)

        val adapter = SubjectAdapter(
            onClick = { subject -> openCalendar(subject) },
            onLongClick = { subject, anchor -> showSubjectMenu(subject, anchor) }
        )
        binding.subjectsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.subjectsRecycler.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.subjects.collect { adapter.submitList(it) }
            }
        }

        observeOverall()
    }

    private fun openCalendar(subject: SubjectWithStats) {
        val intent = Intent(requireContext(), CalendarActivity::class.java).apply {
            putExtra("subjectId", subject.id)
            putExtra("subjectName", subject.name)
        }
        startActivity(intent)
    }

    private fun showSubjectMenu(subject: SubjectWithStats, anchor: View) {
        PopupMenu(requireContext(), anchor).apply {
            menuInflater.inflate(R.menu.subject_actions, menu)
            setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.action_edit -> {
                        startActivity(
                            Intent(
                                requireContext(),
                                AddSubjectActivity::class.java
                            ).apply {
                                putExtra(AddSubjectActivity.EXTRA_ID, subject.id)
                                putExtra(AddSubjectActivity.EXTRA_NAME, subject.name)
                                putExtra(AddSubjectActivity.EXTRA_TARGET, subject.target)
                            })
                        true
                    }

                    R.id.action_delete -> {
                        confirmDelete(subject)
                        true
                    }

                    else -> false
                }
            }
            show()
        }
    }

    private fun confirmDelete(subject: SubjectWithStats) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Delete ${subject.name}?")
            .setMessage("This also deletes all its attendance records. This can't be undone.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ -> viewModel.deleteSubject(subject.id) }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun observeOverall() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.overall.collect { renderOverall(it) }
            }
        }
    }

    private fun renderOverall(state: OverallUiState?) {
        // null = not loaded yet; zero subjects = nothing to summarise
        if (state == null || state.subjectCount == 0) {
            binding.overallCard.visibility = View.GONE
            return
        }
        binding.overallCard.visibility = View.VISIBLE

        val color = ContextCompat.getColor(requireContext(), state.status.colorRes())

        binding.overallRing.progressBarColor = color
        binding.overallRing.progress = state.percent ?: 0f
        binding.overallPercent.text = state.percent?.let { "${ceil(it).toInt()}%" } ?: "--"

        when (state.status) {
            OverallStatus.NO_DATA -> {
                binding.overallStatus.setCompoundDrawablesWithIntrinsicBounds(
                    null,
                    null,
                    null,
                    null
                ); binding.overallStatus.text = "No data"
            }

            OverallStatus.ALL_ON_TRACK -> {
                binding.overallStatus.setCompoundDrawablesWithIntrinsicBounds(
                    ContextCompat.getDrawable(requireContext(), R.drawable.on_track),
                    null,
                    null,
                    null
                )
                binding.overallStatus.text = "All on track"
            }

            OverallStatus.SOME_BELOW -> {
                binding.overallStatus.setCompoundDrawablesWithIntrinsicBounds(
                    ContextCompat.getDrawable(requireContext(), R.drawable.warning),
                    null,
                    null,
                    null
                )
                binding.overallStatus.text = "${state.belowCount} below target"
            }
        }
        binding.overallStatus.backgroundTintList = ColorStateList.valueOf(color)

        binding.overallSubtitle.text =
            if (state.subjectsWithData == 0) "No lectures recorded yet"
            else "${state.onTrackCount} of ${state.subjectsWithData} subjects on track"
    }
}
