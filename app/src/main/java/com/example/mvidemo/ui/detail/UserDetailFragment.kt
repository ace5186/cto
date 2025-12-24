package com.example.mvidemo.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.mvidemo.databinding.FragmentUserDetailBinding
import kotlinx.coroutines.launch

class UserDetailFragment : Fragment() {

    private var _binding: FragmentUserDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UserDetailViewModel by viewModels()
    
    private val userId: Int by lazy {
        requireArguments().getInt("userId", -1)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeState()
        loadUserDetail()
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

    private fun renderState(state: UserDetailViewState) {
        binding.apply {
            progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
            contentLayout.visibility = if (!state.isLoading && state.error == null && state.user != null) 
                View.VISIBLE else View.GONE
            textError.visibility = if (state.error != null) View.VISIBLE else View.GONE

            state.error?.let { error ->
                textError.text = error
            }

            state.user?.let { user ->
                textAvatar.text = user.avatar
                textName.text = user.name
                textEmail.text = user.email
                textPhone.text = user.phone
                textCompany.text = user.company
                textAddress.text = user.address
            }
        }
    }

    private fun loadUserDetail() {
        viewModel.processIntent(UserDetailIntent.LoadUserDetail(userId))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
