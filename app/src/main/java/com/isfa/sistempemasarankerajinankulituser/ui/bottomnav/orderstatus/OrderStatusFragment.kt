package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.orderstatus

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.isfa.sistempemasarankerajinankulituser.databinding.FragmentOrderStatusBinding
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.cart.OrderStatusViewModel

class OrderStatusFragment : Fragment() {

    private var _binding: FragmentOrderStatusBinding? = null
    
    // Keranjang
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val cartViewModel =
            ViewModelProvider(this).get(OrderStatusViewModel::class.java)

        _binding = FragmentOrderStatusBinding.inflate(inflater, container, false)
        val root: View = binding.root

//        val textView: TextView = binding.textNotifications
//        cartViewModel.text.observe(viewLifecycleOwner) {
//            textView.text = it
//        }
        return root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}