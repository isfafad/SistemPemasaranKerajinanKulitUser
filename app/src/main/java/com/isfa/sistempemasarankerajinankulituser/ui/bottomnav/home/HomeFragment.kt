package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.data.category.Category
import com.isfa.sistempemasarankerajinankulituser.databinding.FragmentHomeBinding

class HomeFragment : Fragment(), View.OnClickListener {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var rvCategory: RecyclerView
    private val list = ArrayList<Category>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val homeViewModel = ViewModelProvider(this).get(HomeViewModel::class.java)

        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCategory = binding.userProfileSection2.rvProdukKami
        rvCategory.setHasFixedSize(true)

        list.addAll(getListCategory())
        showRecyclerList()

        binding.btnExploreProduk.setOnClickListener(this)
        binding.userProfileSection3.btnLivechat.setOnClickListener(this)
        binding.userProfileSection3.btnFacebook.setOnClickListener(this)
        binding.userProfileSection3.btnInstagram.setOnClickListener(this)
        binding.userProfileSection3.btnYoutube.setOnClickListener(this)
        binding.btnExploreProduk.setOnClickListener(this)
    }

    private fun getListCategory(): ArrayList<Category> {
        val dataCategoryName = resources.getStringArray(R.array.data_category_name)
        val dataPhoto = resources.obtainTypedArray(R.array.data_photo)
        val listCategory = ArrayList<Category>()
        for (i in dataCategoryName.indices) {
            val oneCategory = Category(dataCategoryName[i], dataPhoto.getResourceId(i, -1))
            listCategory.add(oneCategory)
        }
        return listCategory
    }

    override fun onClick(v: View?) {
        if (v != null) {
            when (v.id){
                R.id.btn_explore_produk -> {
    //                val moveStatistik = Intent(this@MainActivity, StatistikActivity::class.java)
    //                startActivity(moveStatistik)
                }
                R.id.btn_livechat -> {
    //                val moveProdi = Intent(this@MainActivity, ProdiActivity::class.java)
    //                startActivity(moveProdi)
                }
                R.id.btn_facebook -> {

                }
                R.id.btn_instagram -> {
    //                val moveProfile = Intent (this@MainActivity, ProfileActivity::class.java)
    //                startActivity(moveProfile)
                }
                R.id.btn_youtube -> {

                }
                R.id.btn_explore_produk -> {
                    val bottomNavView = requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.nav_view)
                    bottomNavView.selectedItemId = R.id.navigation_catalog
                }
            }
        }
    }

    private fun showRecyclerList() {
        rvCategory.layoutManager = LinearLayoutManager(requireActivity())
        val listCategoryAdapter = ListCategoryAdapter(list)
        rvCategory.adapter = listCategoryAdapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}