package com.example.demoapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.demoapp.databinding.FragmentViewpagerBinding
import com.google.android.material.tabs.TabLayoutMediator

class ViewPagerFragment : Fragment() {
    private var _binding: FragmentViewpagerBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentViewpagerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Prepare your list of fragments
        val fragments = listOf(
            TabFragment.newInstance("Tab 1", "This is the first tab"),
            TabFragment.newInstance("Tab 2", "This is the second tab"),
            TabFragment.newInstance("Tab 3", "This is the third tab")
        )

        // 2. Initialize the adapter
        // We pass 'this' (the Fragment) which is exactly what the fixed Adapter expects
        val adapter = ViewPagerAdapter(this, fragments)
        binding.viewPager.adapter = adapter

        // 3. Link the TabLayout and ViewPager2
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = "Tab ${position + 1}"
        }.attach()
    }

    override fun onDestroyView() {
        // Important: Nullify adapter to avoid memory leaks when the view is destroyed
        binding.viewPager.adapter = null
        _binding = null
        super.onDestroyView()
    }
}