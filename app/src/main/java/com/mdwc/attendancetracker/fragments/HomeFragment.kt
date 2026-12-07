package com.mdwc.attendancetracker.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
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
import com.mdwc.attendancetracker.models.HomeViewModel
import com.mdwc.attendancetracker.models.SubjectWithStats
import kotlinx.coroutines.launch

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
}
