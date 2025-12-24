package com.example.mvidemo.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mvidemo.R
import com.example.mvidemo.databinding.FragmentUserListBinding
import kotlinx.coroutines.launch

class UserListFragment : Fragment() {

    private var _binding: FragmentUserListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UserListViewModel by viewModels()
    private lateinit var userAdapter: UserAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearchView()
        observeState()
        loadUsers()
    }

    private fun setupRecyclerView() {
        userAdapter = UserAdapter { user ->
            viewModel.processIntent(UserListIntent.UserClicked(user.id))
            navigateToUserDetail(user.id)
        }

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = userAdapter
        }
    }

    private fun setupSearchView() {
        binding.searchEditText.addTextChangedListener { text ->
            viewModel.processIntent(UserListIntent.SearchUsers(text.toString()))
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collect { state ->
                    renderState(state)
                }
            }
        }
    }

    private fun renderState(state: UserListViewState) {
        binding.apply {
            progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
            recyclerView.visibility = if (!state.isLoading && state.error == null) View.VISIBLE else View.GONE
            textError.visibility = if (state.error != null) View.VISIBLE else View.GONE

            state.error?.let { error ->
                textError.text = error
            }

            userAdapter.submitList(state.users)

            textEmptyState.visibility = if (
                !state.isLoading &&
                state.error == null &&
                state.users.isEmpty()
            ) View.VISIBLE else View.GONE
        }
    }

    private fun loadUsers() {
        viewModel.processIntent(UserListIntent.LoadUsers)
    }

    private fun navigateToUserDetail(userId: Int) {
        val action = UserListFragmentDirections.actionUserListToUserDetail(userId)
        findNavController().navigate(action)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
