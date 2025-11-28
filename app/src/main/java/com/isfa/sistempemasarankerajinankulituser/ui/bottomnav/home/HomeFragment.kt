package com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.home

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.isfa.sistempemasarankerajinankulituser.R
import com.isfa.sistempemasarankerajinankulituser.data.category.Category
import com.isfa.sistempemasarankerajinankulituser.databinding.FragmentHomeBinding
import com.isfa.sistempemasarankerajinankulituser.ui.bottomnav.catalog.SharedCatalogViewModel
import com.isfa.sistempemasarankerajinankulituser.ui.livechat.LivechatActivity

class HomeFragment : Fragment(), View.OnClickListener {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var rvCategory: RecyclerView
    private val sharedViewModel: SharedCatalogViewModel by activityViewModels()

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

        val list = getListCategory()
        showRecyclerList(list)

        binding.btnExploreProduk.setOnClickListener(this)
        binding.userProfileSection2.btnLihatSemuaProduk.setOnClickListener(this)
        binding.userProfileSection3.btnLivechat.setOnClickListener(this)
        binding.userProfileSection3.btnFacebook.setOnClickListener(this)
        binding.userProfileSection3.btnInstagram.setOnClickListener(this)
        binding.userProfileSection3.btnYoutube.setOnClickListener(this)
    }

    private fun getListCategory(): ArrayList<Category> {
        val dataCategoryName = resources.getStringArray(R.array.data_category_name)
        val dataPhoto = resources.obtainTypedArray(R.array.data_photo)
        val dataCategoryId = resources.getIntArray(R.array.data_catagory_id)
        val listCategory = ArrayList<Category>()

        val size = minOf(dataCategoryName.size, dataPhoto.length())

        for (i in 0 until size) {
            val oneCategory = Category(dataCategoryName[i], dataPhoto.getResourceId(i, -1), dataCategoryId[i])
            listCategory.add(oneCategory)
        }

        dataPhoto.recycle()
        return listCategory
    }

    private fun showRecyclerList(list: ArrayList<Category>) {
        rvCategory.layoutManager = LinearLayoutManager(requireActivity())
        val listCategoryAdapter = ListCategoryAdapter(list) { categoryId ->
            // Simpan category ID ke SharedViewModel
            sharedViewModel.setCategoryId(categoryId)
            Log.d("HomeFragment", "Category ID yang dipilih: $categoryId")

            // Navigate ke CatalogFragment
            val bottomNavView = requireActivity()
                .findViewById<BottomNavigationView>(R.id.nav_view)
            bottomNavView.selectedItemId = R.id.navigation_catalog
        }
        rvCategory.adapter = listCategoryAdapter
    }

    override fun onClick(v: View?) {
        if (v != null) {
            when (v.id){
                R.id.btn_explore_produk, R.id.btn_lihat_semua_produk -> {
                    sharedViewModel.clearCategoryId()
                    val bottomNavView = requireActivity()
                        .findViewById<BottomNavigationView>(R.id.nav_view)
                    bottomNavView.selectedItemId = R.id.navigation_catalog
                }
                R.id.btn_livechat -> {
                    val intent = Intent(requireActivity(), LivechatActivity::class.java)
                    intent.putExtra(LivechatActivity.EXTRA_ROOM_ID, 1234)
                    startActivity(intent)
                }
                R.id.btn_facebook -> {

                }
                R.id.btn_instagram -> {

                }
                R.id.btn_youtube -> {

                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}