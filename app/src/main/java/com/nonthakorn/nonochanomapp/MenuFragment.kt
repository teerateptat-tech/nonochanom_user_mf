package com.nonthakorn.nonochanomapp

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nonthakorn.nonochanomapp.adapters.ProductAdapter
import com.nonthakorn.nonochanomapp.models.Product
import androidx.lifecycle.lifecycleScope
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch

class MenuFragment : Fragment() {

    private lateinit var recyclerViewProducts: RecyclerView
    private lateinit var productAdapter: ProductAdapter
    private lateinit var iconFlag: ImageView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_menu, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.setBottomNavigationVisibility(true)

        initViews(view)
        setupRecyclerView()
        fetchMenuFromSupabase()
        setupClickListeners()
    }

    private fun initViews(view: View) {
        recyclerViewProducts = view.findViewById(R.id.recyclerViewProducts)
        iconFlag = view.findViewById(R.id.icon_flag)
        updateFlagIcon()
    }

    private fun fetchMenuFromSupabase() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val results = SupabaseConfig.client.from("menus").select().decodeList<Menu>()

                val products = results.map { menu ->
                    val imageName = menu.menupicture?.trim() ?: "product01"
                    val imageResId = resources.getIdentifier(
                        imageName,
                        "drawable",
                        requireContext().packageName
                    )
                    val finalImageRes = if (imageResId != 0) imageResId else R.drawable.product01

                    // ⭐ เลือกชื่อตามภาษา
                    val isEnglish = LocaleHelper.isEnglishLanguage(requireContext())
                    val displayName = if (isEnglish) {
                        menu.namemenu_en ?: menu.namemenu // ถ้าไม่มีภาษาอังกฤษใช้ภาษาไทย
                    } else {
                        menu.namemenu
                    }

                    Product(
                        id = menu.menuid.toString(),
                        nameEn = menu.namemenu_en ?: menu.namemenu,
                        nameTh = menu.namemenu,
                        price = menu.pricestart,
                        descriptionEn = "",
                        descriptionTh = "",
                        imageResource = finalImageRes,
                        isAvailable = true
                    )
                }

                if (isAdded) {
                    productAdapter.updateProducts(products)
                }

            } catch (e: Exception) {
                Log.e("Supabase", "Error fetching menus: ${e.message}")
            }
        }
    }

    private fun updateFlagIcon() {
        iconFlag.setImageResource(R.drawable.ic_thailand)
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(emptyList()) { product ->
            onProductClick(product)
        }

        recyclerViewProducts.apply {
            adapter = productAdapter
            layoutManager = GridLayoutManager(requireContext(), 2)
        }
    }

    private fun onProductClick(product: Product) {
        if (!product.isAvailable) {
            Toast.makeText(requireContext(), "ไม่พร้อมให้บริการ", Toast.LENGTH_SHORT).show()
            return
        }

        val detailFragment = MenuDetailFragment.newInstance(
            product.id,
            product.nameEn,
            product.nameTh,
            product.price
        )
        (activity as? MainActivity)?.navigateToFragment(detailFragment)
    }

    private fun setupClickListeners() {
        iconFlag.setOnClickListener {
            val languageFragment = LanguageSwitchFragment()
            (activity as? MainActivity)?.navigateToFragment(languageFragment)
        }
    }

    override fun onResume() {
        super.onResume()
        productAdapter.updateLanguage(requireContext())
        updateFlagIcon()
    }
}