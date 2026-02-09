package com.nonthakorn.nonochanomapp

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class OrderHistoryData(
    val orderid: Int,
    val userid: Int,
    val menuid: Int,
    val cupsize: String,
    val topping: String,
    val status: String,
    val orderdatecreate: String,
    val detailtext: String? = null
)

@Serializable
data class MenuHistoryData(
    val menuid: Int,
    val namemenu: String,
    val menupicture: String? = null,
    val pricestart: Double
)

data class FavoriteOrder(
    val menuId: Int,
    val menuName: String,
    val price: Double,
    val orderCount: Int,
    val imageResource: Int
)

class ProfileFragment : Fragment() {

    private lateinit var iconFlag: ImageView
    private lateinit var logoutButton: MaterialButton
    private lateinit var profileName: TextView
    private lateinit var profilePhone: TextView
    private lateinit var rvFavorites: RecyclerView
    private lateinit var favoriteAdapter: FavoriteAdapter
    private lateinit var emptyFavoritesText: TextView
    private lateinit var tvTotalOrders: TextView

    private val menuCache = mutableMapOf<Int, Triple<String, Int, Double>>()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        if (UserSession.isLoggedIn(requireContext())) {
            (activity as? MainActivity)?.setBottomNavigationVisibility(true)
            return inflater.inflate(R.layout.fragment_profile, container, false)
        } else {
            (activity as? MainActivity)?.setBottomNavigationVisibility(false)
            (activity as? MainActivity)?.loadFragment(LoginFragment())
            return null
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (UserSession.isLoggedIn(requireContext())) {
            initViews(view)
            setupClickListeners()
            setupRecyclerView()
            updateFlagIcon()
            loadUserProfileData()
            loadMenusAndFavorites()
        }
    }

    private fun initViews(view: View) {
        iconFlag = view.findViewById(R.id.icon_flag)
        logoutButton = view.findViewById(R.id.logout_user)
        profileName = view.findViewById(R.id.profile_name)
        profilePhone = view.findViewById(R.id.profile_phone)
        rvFavorites = view.findViewById(R.id.rv_favorites)
        emptyFavoritesText = view.findViewById(R.id.empty_favorites_text)
        tvTotalOrders = view.findViewById(R.id.tv_total_orders)
    }

    private fun setupRecyclerView() {
        rvFavorites.layoutManager = LinearLayoutManager(requireContext())
        favoriteAdapter = FavoriteAdapter(emptyList())
        rvFavorites.adapter = favoriteAdapter
    }

    private fun loadUserProfileData() {
        val user = UserSession.getCurrentUser(requireContext())
        if (user != null) {
            profileName.text = user.username
            profilePhone.text = user.phone
        }
    }

    private fun loadMenusAndFavorites() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                Log.d("Profile", "กำลังโหลดข้อมูลเมนู...")

                val menus = SupabaseConfig.client.from("menus")
                    .select()
                    .decodeList<MenuHistoryData>()

                menus.forEach { menu ->
                    val imageName = menu.menupicture?.trim() ?: "product01"
                    val imageResId = resources.getIdentifier(imageName, "drawable", requireContext().packageName)
                    val finalImageRes = if (imageResId != 0) imageResId else R.drawable.product01

                    menuCache[menu.menuid] = Triple(menu.namemenu, finalImageRes, menu.pricestart)
                }

                fetchFavoriteOrdersFromSupabase()

            } catch (e: Exception) {
                Log.e("Profile", "โหลดเมนูล้มเหลว: ${e.message}", e)
                activity?.runOnUiThread {
                    Toast.makeText(requireContext(), "โหลดข้อมูลล้มเหลว", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun fetchFavoriteOrdersFromSupabase() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val currentUserId = UserSession.getCurrentUserId(requireContext())
                Log.d("Profile", "กำลังดึงประวัติของ userid: $currentUserId")

                val orders = SupabaseConfig.client.from("orders")
                    .select {
                        filter {
                            eq("userid", currentUserId)
                        }
                    }
                    .decodeList<OrderHistoryData>()

                Log.d("Profile", "พบประวัติ ${orders.size} รายการ")

                if (orders.isEmpty()) {
                    activity?.runOnUiThread {
                        showEmptyState()
                    }
                    return@launch
                }

                val menuCountMap = mutableMapOf<Int, Int>()
                orders.forEach { order ->
                    val count = menuCountMap.getOrDefault(order.menuid, 0)
                    menuCountMap[order.menuid] = count + 1
                }

                val favoriteList = menuCountMap.entries
                    .sortedByDescending { it.value }
                    .take(5)
                    .mapNotNull { entry ->
                        val menuId = entry.key
                        val orderCount = entry.value
                        val menuInfo = menuCache[menuId]

                        if (menuInfo != null) {
                            FavoriteOrder(
                                menuId = menuId,
                                menuName = menuInfo.first,
                                price = menuInfo.third,
                                orderCount = orderCount,
                                imageResource = menuInfo.second
                            )
                        } else {
                            null
                        }
                    }

                Log.d("Profile", "เมนูยอดนิยม ${favoriteList.size} รายการ")

                activity?.runOnUiThread {
                    if (favoriteList.isEmpty()) {
                        showEmptyState()
                    } else {
                        hideEmptyState()
                        tvTotalOrders.text = "ทั้งหมด ${favoriteList.size} เมนู"
                        favoriteAdapter.updateData(favoriteList)
                    }
                }

            } catch (e: Exception) {
                Log.e("Profile", "ดึงข้อมูลล้มเหลว: ${e.message}", e)
                activity?.runOnUiThread {
                    Toast.makeText(requireContext(), "โหลดเมนูยอดนิยมล้มเหลว", Toast.LENGTH_SHORT).show()
                    showEmptyState()
                }
            }
        }
    }

    private fun showEmptyState() {
        rvFavorites.visibility = View.GONE
        emptyFavoritesText.visibility = View.VISIBLE
        tvTotalOrders.text = "ทั้งหมด 0 เมนู"
    }

    private fun hideEmptyState() {
        rvFavorites.visibility = View.VISIBLE
        emptyFavoritesText.visibility = View.GONE
    }

    private fun setupClickListeners() {
        iconFlag.setOnClickListener {
            val languageFragment = LanguageSwitchFragment()
            (activity as? MainActivity)?.navigateToFragment(languageFragment)
        }

        logoutButton.setOnClickListener {
            UserSession.logout(requireContext())
            (activity as? MainActivity)?.loadFragment(LoginFragment())
        }
    }

    private fun updateFlagIcon() {
        iconFlag.setImageResource(R.drawable.ic_thailand)
    }

    override fun onResume() {
        super.onResume()
        if (UserSession.isLoggedIn(requireContext())) {
            updateFlagIcon()
            loadUserProfileData()
            loadMenusAndFavorites()
        }
    }
}