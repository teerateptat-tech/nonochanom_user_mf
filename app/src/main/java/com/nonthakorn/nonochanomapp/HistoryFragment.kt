package com.nonthakorn.nonochanomapp

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nonthakorn.nonochanomapp.adapters.OrderAdapter
import com.nonthakorn.nonochanomapp.models.Order
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order as QueryOrder
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.*
import java.util.TimeZone



class HistoryFragment : Fragment() {

    private lateinit var recyclerViewHistory: RecyclerView
    private lateinit var orderAdapter: OrderAdapter
    private lateinit var iconFlag: ImageView
    private lateinit var emptyStateText: TextView
    private lateinit var btnSelectDate: Button  
    private lateinit var btnClearDate: Button

    private val menuCache = mutableMapOf<Int, Pair<String, Int>>()
    private var allOrders = listOf<Order>()
    private var selectedDate: String? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_history, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.setBottomNavigationVisibility(true)

        initViews(view)
        setupRecyclerView()
        updateFlagIcon()
        setupClickListeners()

        if (!UserSession.isLoggedIn(requireContext())) {
            Toast.makeText(requireContext(), "กรุณา Login ก่อนดูประวัติ", Toast.LENGTH_SHORT).show()
            (activity as? MainActivity)?.loadFragment(LoginFragment())
            return
        }

        loadMenusAndOrders()
    }

    private fun initViews(view: View) {
        recyclerViewHistory = view.findViewById(R.id.recyclerViewOrders)
        iconFlag = view.findViewById(R.id.icon_flag)
        btnSelectDate = view.findViewById(R.id.btnSelectDate)
        btnClearDate = view.findViewById(R.id.btnClearDate)
        emptyStateText = view.findViewById(R.id.empty_state_text)
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(emptyList())
        recyclerViewHistory.apply {
            adapter = orderAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupClickListeners() {
        iconFlag.setOnClickListener {
            val languageFragment = LanguageSwitchFragment()
            (activity as? MainActivity)?.navigateToFragment(languageFragment)
        }

        btnSelectDate.setOnClickListener {
            showDatePicker()
        }

        btnClearDate.setOnClickListener {
            selectedDate = null
            btnSelectDate.text = "เลือกวันที่"
            filterOrdersByDate()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
            selectedDate = String.format("%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)

            val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale("th", "TH"))
            val dateToShow = Calendar.getInstance().apply {
                set(selectedYear, selectedMonth, selectedDay)
            }.time
            btnSelectDate.text = displayFormat.format(dateToShow)

            filterOrdersByDate()

        }, year, month, day).show()
    }

    private fun filterOrdersByDate() {
        if (selectedDate == null) {
            orderAdapter.updateOrders(allOrders)
            emptyStateText.visibility = if (allOrders.isEmpty()) View.VISIBLE else View.GONE
        } else {
            Log.d("History", "=== เริ่มกรองออเดอร์ ===")
            Log.d("History", "วันที่ที่เลือก: $selectedDate")
            Log.d("History", "จำนวนออเดอร์ทั้งหมด: ${allOrders.size}")

            val filtered = allOrders.filter { order ->
                val convertedDate = convertDateTimeToYMD(order.dateTime)
                Log.d("History", "Order #${order.id}: dateTime='${order.dateTime}' -> convertedDate='$convertedDate'")

                val isMatch = convertedDate == selectedDate
                if (isMatch) {
                    Log.d("History", "✅ ตรงกัน: Order #${order.id}")
                }
                isMatch
            }

            Log.d("History", "จำนวนที่กรองได้: ${filtered.size}")
            Log.d("History", "=== จบการกรอง ===")

            orderAdapter.updateOrders(filtered)

            if (filtered.isEmpty()) {
                emptyStateText.visibility = View.VISIBLE
                emptyStateText.text = "ไม่พบออเดอร์ในวันที่เลือก\n(เลือก: $selectedDate)"
            } else {
                emptyStateText.visibility = View.GONE
            }
        }
    }

    private fun convertDateTimeToYMD(dateTime: String): String {
        return try {
            Log.d("History", "กำลังแปลง dateTime: '$dateTime'")

            val patterns = listOf(
                SimpleDateFormat("d MMM yyyy HH:mm", Locale("th", "TH")),
                SimpleDateFormat("dd MMM yyyy HH:mm", Locale("th", "TH")),
                SimpleDateFormat("MMM d, yyyy h:mm a", Locale.ENGLISH),
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()),
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            )

            for (pattern in patterns) {
                try {
                    val date = pattern.parse(dateTime)
                    if (date != null) {
                        val outputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        val result = outputFormat.format(date)
                        Log.d("History", "✅ แปลงสำเร็จ: '$dateTime' -> '$result'")
                        return result
                    }
                } catch (e: Exception) {
                    continue
                }
            }

            Log.w("History", "❌ แปลงไม่ได้: '$dateTime'")
            ""
        } catch (e: Exception) {
            Log.e("History", "❌ Error แปลงวันที่: $dateTime", e)
            ""
        }
    }

    private fun loadMenusAndOrders() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                Log.d("History", "กำลังโหลดข้อมูลเมนู...")
                val menus = SupabaseConfig.client.from("menus")
                    .select()
                    .decodeList<MenuHistoryData>()

                menus.forEach { menu ->
                    val imageName = menu.menupicture?.trim() ?: "product01"
                    val imageResId = resources.getIdentifier(imageName, "drawable", requireContext().packageName)
                    val finalImageRes = if (imageResId != 0) imageResId else R.drawable.product01

                    menuCache[menu.menuid] = Pair(menu.namemenu, finalImageRes)
                }

                fetchUserOrders()

            } catch (e: Exception) {
                Log.e("History", "โหลดเมนูล้มเหลว: ${e.message}", e)
                activity?.runOnUiThread {
                    Toast.makeText(requireContext(), "โหลดข้อมูลล้มเหลว", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun fetchUserOrders() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val currentUserId = UserSession.getCurrentUserId(requireContext())
                Log.d("History", "กำลังดึงประวัติของ userid: $currentUserId")

                val orders = SupabaseConfig.client.from("orders")
                    .select {
                        filter {
                            eq("userid", currentUserId)
                        }
                        order("orderdatecreate", order = QueryOrder.DESCENDING)
                    }
                    .decodeList<OrderHistoryData>()

                Log.d("History", "พบประวัติ ${orders.size} รายการ")

                if (orders.isEmpty()) {
                    activity?.runOnUiThread {
                        showEmptyState()
                    }
                    return@launch
                }

                val orderItems = orders.map { orderData ->
                    convertToOrderItem(orderData)
                }

                activity?.runOnUiThread {
                    allOrders = orderItems
                    filterOrdersByDate()
                    hideEmptyState()
                }

            } catch (e: Exception) {
                Log.e("History", "ดึงประวัติล้มเหลว: ${e.message}", e)
                activity?.runOnUiThread {
                    Toast.makeText(requireContext(), "โหลดประวัติล้มเหลว: ${e.message}", Toast.LENGTH_LONG).show()
                    showEmptyState()
                }
            }
        }
    }

    private fun convertToOrderItem(orderData: OrderHistoryData): Order {
        val isEnglish = LocaleHelper.isEnglishLanguage(requireContext())

        val menuInfo = menuCache[orderData.menuid] ?: Pair("เมนู #${orderData.menuid}", R.drawable.product01)

        val (statusEn, statusTh, statusColor) = when (orderData.status.lowercase().trim()) {
            "pending" -> Triple("Pending", "รอดำเนินการ", ContextCompat.getColor(requireContext(), R.color.status_pending))
            "processing" -> Triple("Processing", "กำลังทำ", ContextCompat.getColor(requireContext(), R.color.status_processing))
            "ready" -> Triple("Ready", "พร้อมรับ", ContextCompat.getColor(requireContext(), R.color.status_ready))
            "success", "completed" -> Triple("Completed", "เสร็จสิ้น", ContextCompat.getColor(requireContext(), R.color.status_completed))
            "cancel", "cancelled" -> Triple("Cancelled", "ยกเลิก", ContextCompat.getColor(requireContext(), R.color.status_cancelled))
            else -> {
                Log.w("History", "ไม่รู้จักสถานะ: ${orderData.status}")
                Triple("Unknown", "ไม่ทราบสถานะ", ContextCompat.getColor(requireContext(), R.color.status_pending))
            }
        }

        val (sizeEn, sizeTh) = when (orderData.cupsize.lowercase()) {
            "small" -> Pair("Small", "เล็ก")
            "medium" -> Pair("Medium", "กลาง")
            "large" -> Pair("Large", "ใหญ่")
            else -> {
                Log.w("History", "ไม่รู้จักขนาด: ${orderData.cupsize}, ใช้ค่าเริ่มต้น Medium")
                Pair("Medium", "กลาง")
            }
        }

        val (toppingEn, toppingTh) = when (orderData.topping.lowercase()) {
            "none" -> Pair("Toppings: None", "ท็อปปิ้ง: ไม่มี")
            "bubble", "pearl" -> Pair("Toppings: Bubble", "ท็อปปิ้ง: ไข่มุก")
            "jelly" -> Pair("Toppings: Jelly", "ท็อปปิ้ง: เยลลี่")
            else -> Pair("Toppings: None", "ท็อปปิ้ง: ไม่มี")
        }

        val dateTime = try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")

            val date = inputFormat.parse(orderData.orderdatecreate.substringBefore("."))

            if (date != null) {
                val outputFormatEn = SimpleDateFormat("MMM d, yyyy h:mm a", Locale.ENGLISH)
                val outputFormatTh = SimpleDateFormat("d MMM yyyy HH:mm", Locale("th", "TH"))

                outputFormatEn.timeZone = TimeZone.getTimeZone("Asia/Bangkok")
                outputFormatTh.timeZone = TimeZone.getTimeZone("Asia/Bangkok")

                if (isEnglish) {
                    outputFormatEn.format(date)
                } else {
                    outputFormatTh.format(date)
                }
            } else {
                orderData.orderdatecreate.substringBefore(".").replace("T", " ")
            }
        } catch (e: Exception) {
            Log.e("History", "แปลงเวลาไม่ได้: ${orderData.orderdatecreate}", e)
            orderData.orderdatecreate.substringBefore(".").replace("T", " ")
        }

        // ⭐ Log เพื่อตรวจสอบว่ามี detailtext หรือไม่
        Log.d("History", "Order #${orderData.orderid} - detailtext: '${orderData.detailtext}'")

        return Order(
            id = orderData.orderid.toString(),
            dateTime = dateTime,
            statusEn = statusEn,
            statusTh = statusTh,
            statusColor = statusColor,
            menuEn = menuInfo.first,
            menuTh = menuInfo.first,
            menuSizeEn = sizeEn,
            menuSizeTh = sizeTh,
            toppingsEn = toppingEn,
            toppingsTh = toppingTh,
            imageResource = menuInfo.second,
            price = 0.0,
            customerNote = orderData.detailtext  // ⭐ เพิ่มบรรทัดนี้
        )
    }

    private fun showEmptyState() {
        recyclerViewHistory.visibility = View.GONE
        emptyStateText.visibility = View.VISIBLE
        emptyStateText.text = if (LocaleHelper.isEnglishLanguage(requireContext())) {
            "No order history yet"
        } else {
            "ยังไม่มีประวัติการสั่งซื้อ"
        }
    }

    private fun hideEmptyState() {
        recyclerViewHistory.visibility = View.VISIBLE
        emptyStateText.visibility = View.GONE
    }

    private fun updateFlagIcon() {
        iconFlag.setImageResource(R.drawable.ic_thailand)
    }

    override fun onResume() {
        super.onResume()
        orderAdapter.updateLanguage(requireContext())
        updateFlagIcon()

        if (UserSession.isLoggedIn(requireContext())) {
            loadMenusAndOrders()
        }
    }
}