package com.nonthakorn.nonochanomapp

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.nonthakorn.nonochanomapp.models.Order
import com.nonthakorn.nonochanomapp.models.OrderRequest
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MenuDetailFragment : Fragment() {

    private lateinit var drinkNameTh: TextView
    private lateinit var drinkNameEn: TextView
    private lateinit var drinkDescription: TextView
    private lateinit var sizeTitle: TextView
    private lateinit var sizeSubtitle: TextView
    private lateinit var toppingTitle: TextView
    private lateinit var toppingSubtitle: TextView
    private lateinit var notesTitle: TextView
    private lateinit var notesEdittext: EditText
    private lateinit var orderButton: Button
    private lateinit var productImage: ImageView
    private lateinit var backButton: ImageButton

    private lateinit var radioSmall: RadioButton
    private lateinit var radioMedium: RadioButton
    private lateinit var radioLarge: RadioButton
    private lateinit var priceSmall: TextView
    private lateinit var priceMedium: TextView
    private lateinit var priceLarge: TextView

    private lateinit var radioBubble: RadioButton
    private lateinit var radioJelly: RadioButton

    private var productId: String = ""
    private var productNameEn: String = ""
    private var productNameTh: String = ""
    private var productPrice: Double = 0.0

    companion object {
        private const val ARG_PRODUCT_ID = "product_id"
        private const val ARG_PRODUCT_NAME_EN = "product_name_en"
        private const val ARG_PRODUCT_NAME_TH = "product_name_th"
        private const val ARG_PRODUCT_PRICE = "product_price"

        fun newInstance(
            productId: String,
            productNameEn: String,
            productNameTh: String,
            productPrice: Double
        ): MenuDetailFragment {
            val fragment = MenuDetailFragment()
            val args = Bundle()
            args.putString(ARG_PRODUCT_ID, productId)
            args.putString(ARG_PRODUCT_NAME_EN, productNameEn)
            args.putString(ARG_PRODUCT_NAME_TH, productNameTh)
            args.putDouble(ARG_PRODUCT_PRICE, productPrice)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_menu_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.setBottomNavigationVisibility(false)

        initViews(view)
        loadProductData()
        updateContentByLanguage()
        setupClickListeners()
        setupRadioButtons() // ← เพิ่มบรรทัดนี้
    }

    private fun initViews(view: View) {
        drinkNameTh = view.findViewById(R.id.drink_name_th)
        drinkNameEn = view.findViewById(R.id.drink_name_en)
        drinkDescription = view.findViewById(R.id.drink_description)
        sizeTitle = view.findViewById(R.id.size_title)
        sizeSubtitle = view.findViewById(R.id.size_subtitle)
        toppingTitle = view.findViewById(R.id.topping_title)
        toppingSubtitle = view.findViewById(R.id.topping_subtitle)
        notesTitle = view.findViewById(R.id.notes_title)
        notesEdittext = view.findViewById(R.id.notes_edittext)
        orderButton = view.findViewById(R.id.order_button)
        productImage = view.findViewById(R.id.product_image)
        backButton = view.findViewById(R.id.back_button)

        radioSmall = view.findViewById(R.id.radio_small)
        radioMedium = view.findViewById(R.id.radio_medium)
        radioLarge = view.findViewById(R.id.radio_large)
        priceSmall = view.findViewById(R.id.price_small)
        priceMedium = view.findViewById(R.id.price_medium)
        priceLarge = view.findViewById(R.id.price_large)

        radioBubble = view.findViewById(R.id.radio_bubble)
        radioJelly = view.findViewById(R.id.radio_jelly)

        // Default selection
        radioMedium.isChecked = true
    }

    private fun loadProductData() {
        arguments?.let {
            productId = it.getString(ARG_PRODUCT_ID, "1")
            productNameEn = it.getString(ARG_PRODUCT_NAME_EN, "Coconut")
            productNameTh = it.getString(ARG_PRODUCT_NAME_TH, "มะพร้าว")
            productPrice = it.getDouble(ARG_PRODUCT_PRICE, 20.0)
        }

        val imageResource = getImageResourceFromProductId(productId)
        productImage.setImageResource(imageResource)

        if (LocaleHelper.isEnglishLanguage(requireContext())) {
            drinkNameTh.text = productNameEn
            drinkNameEn.text = productNameEn.lowercase()
        } else {
            drinkNameTh.text = productNameTh
            drinkNameEn.text = productNameEn
        }
    }

    private fun getImageResourceFromProductId(productId: String): Int {
        return when (productId) {
            "1" -> R.drawable.product01
            "2" -> R.drawable.product02
            "3" -> R.drawable.product03
            "4" -> R.drawable.product04
            "5" -> R.drawable.product05
            "6" -> R.drawable.product06
            "7" -> R.drawable.product07
            "8" -> R.drawable.product08
            "9" -> R.drawable.product09
            "10" -> R.drawable.product10
            else -> R.drawable.product01
        }
    }

    private fun getMenuIdFromProductId(productId: String): Int {
        return when (productId) {
            "1" -> 1
            "2" -> 2
            "3" -> 3
            "4" -> 4
            "5" -> 5
            "6" -> 6
            "7" -> 7
            "8" -> 8
            "9" -> 9
            "10" -> 10
            else -> 1
        }
    }

    private fun setupRadioButtons() {
        // บังคับให้เลือกได้แค่อันเดียว
        radioSmall.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                radioMedium.isChecked = false
                radioLarge.isChecked = false
            }
        }

        radioMedium.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                radioSmall.isChecked = false
                radioLarge.isChecked = false
            }
        }

        radioLarge.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                radioSmall.isChecked = false
                radioMedium.isChecked = false
            }
        }
    }

    private fun updateContentByLanguage() {
        val isEnglish = LocaleHelper.isEnglishLanguage(requireContext())

        if (isEnglish) {
            drinkDescription.text = "You can choose the style"
            sizeTitle.text = "Cup Size"
            sizeSubtitle.text = "Please select 1 option"
            toppingTitle.text = "Toppings"
            toppingSubtitle.text = "Select maximum 1 option"
            notesTitle.text = "Additional Notes"
            notesEdittext.hint = "Please specify additional information"
            orderButton.text = "Order Now"

            radioSmall.text = "Small Cup"
            radioMedium.text = "Medium Cup"
            radioLarge.text = "Large Cup"

            radioBubble.text = "Add Bubble"
            radioJelly.text = "Add Jelly"

            priceSmall.text = "${(productPrice - 10).toInt()} Baht"
            priceMedium.text = "${productPrice.toInt()} Baht"
            priceLarge.text = "${(productPrice + 15).toInt()} Baht"
        } else {
            drinkDescription.text = "สามารถเลือกรูปแบบได้"
            sizeTitle.text = "ขนาดแก้ว"
            sizeSubtitle.text = "กรุณาเลือก 1 ข้อ"
            toppingTitle.text = "ท็อปปิ้ง"
            toppingSubtitle.text = "เลือกสูงสุด 1 ข้อ"
            notesTitle.text = "เพิ่มเติม"
            notesEdittext.hint = "กรุณาระบุข้อมูลเพิ่มเติม"
            orderButton.text = "กดสั่งซื้อ"

            radioSmall.text = "แก้วเล็ก"
            radioMedium.text = "แก้วกลาง"
            radioLarge.text = "แก้วใหญ่"

            radioBubble.text = "เพิ่มไข่มุก"
            radioJelly.text = "เพิ่มเยลลี่"

            priceSmall.text = "${(productPrice - 10).toInt()} บาท"
            priceMedium.text = "${productPrice.toInt()} บาท"
            priceLarge.text = "${(productPrice + 15).toInt()} บาท"
        }
    }

    private fun setupClickListeners() {
        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        orderButton.setOnClickListener {
            processOrder()
        }
    }

    private fun processOrder() {
        val isEnglish = LocaleHelper.isEnglishLanguage(requireContext())

        val sizeEn: String
        val sizeTh: String
        val finalPrice: Double
        val cupsizeDb: String

        when {
            radioSmall.isChecked -> {
                sizeEn = "Small"
                sizeTh = "เล็ก"
                finalPrice = productPrice - 10.0
                cupsizeDb = "small" // ⭐ แก้จาก "medium" เป็น "small"
            }
            radioMedium.isChecked -> {
                sizeEn = "Medium"
                sizeTh = "กลาง"
                finalPrice = productPrice
                cupsizeDb = "medium"
            }
            radioLarge.isChecked -> {
                sizeEn = "Large"
                sizeTh = "ใหญ่"
                finalPrice = productPrice + 15.0
                cupsizeDb = "large"
            }
            else -> {
                sizeEn = "Medium"
                sizeTh = "กลาง"
                finalPrice = productPrice
                cupsizeDb = "medium"
            }
        }

        val selectedSize = if (isEnglish) sizeEn else sizeTh

        val toppingEn: String
        val toppingTh: String
        val toppingDb: String

        when {
            radioBubble.isChecked -> {
                toppingEn = "Toppings: Bubble"
                toppingTh = "ท็อปปิ้ง: ไข่มุก"
                toppingDb = "bubble"
            }
            radioJelly.isChecked -> {
                toppingEn = "Toppings: Jelly"
                toppingTh = "ท็อปปิ้ง: เยลลี่"
                toppingDb = "jelly"
            }
            else -> {
                toppingEn = "Toppings: None"
                toppingTh = "ท็อปปิ้ง: ไม่มี"
                toppingDb = "none"
            }
        }

        val selectedTopping = if (isEnglish) toppingEn else toppingTh

        val notes = notesEdittext.text.toString()

        val orderSummary = if (isEnglish) {
            "Order Summary:\n" +
                    "Menu: ${productNameEn}\n" +
                    "Size: $selectedSize\n" +
                    "$selectedTopping\n" +
                    "Price: ${finalPrice.toInt()} Baht" +
                    if (notes.isNotEmpty()) "\nNotes: $notes" else ""
        } else {
            "สรุปการสั่งซื้อ:\n" +
                    "เมนู: ${productNameTh}\n" +
                    "ขนาด: $selectedSize\n" +
                    "$selectedTopping\n" +
                    "ราคา: ${finalPrice.toInt()} บาท" +
                    if (notes.isNotEmpty()) "\nหมายเหตุ: $notes" else ""
        }

        val builder = androidx.appcompat.app.AlertDialog.Builder(requireContext())
        builder.setTitle(if (isEnglish) "Confirm Order" else "ยืนยันคำสั่งซื้อ")
        builder.setMessage(orderSummary)
        builder.setPositiveButton(if (isEnglish) "Confirm" else "ยืนยัน") { _, _ ->
            saveOrderToSupabase(cupsizeDb, toppingDb, notes, sizeEn, sizeTh, toppingEn, toppingTh, finalPrice)
        }
        builder.setNegativeButton(if (isEnglish) "Cancel" else "ยกเลิก") { dialog, _ ->
            dialog.dismiss()
        }
        builder.show()
    }

    private fun saveOrderToSupabase(
        cupsize: String,
        topping: String,
        detailtext: String,
        sizeEn: String,
        sizeTh: String,
        toppingEn: String,
        toppingTh: String,
        finalPrice: Double
    ) {
        val isEnglish = LocaleHelper.isEnglishLanguage(requireContext())

        orderButton.isEnabled = false
        orderButton.text = if (isEnglish) "Processing..." else "กำลังดำเนินการ..."

        lifecycleScope.launch {
            try {
                Log.d("MenuDetail", "เริ่มบันทึกออเดอร์...")

                val currentUserId = UserSession.getCurrentUserId(requireContext())

                if (currentUserId == 0) {
                    activity?.runOnUiThread {
                        Toast.makeText(requireContext(), "กรุณา Login ก่อนสั่งสินค้า", Toast.LENGTH_SHORT).show()
                        (activity as? MainActivity)?.loadFragment(LoginFragment())
                    }
                    return@launch
                }

                val menuIdInt = getMenuIdFromProductId(productId)

                // ⭐ เพิ่ม Log เพื่อตรวจสอบ
                Log.d("MenuDetail", "=== ข้อมูลที่จะบันทึก ===")
                Log.d("MenuDetail", "userid: $currentUserId")
                Log.d("MenuDetail", "menuid: $menuIdInt")
                Log.d("MenuDetail", "cupsize: '$cupsize'")  // ⭐ ดูว่าเป็น "small" หรือ "medium"
                Log.d("MenuDetail", "topping: '$topping'")
                Log.d("MenuDetail", "detailtext: '$detailtext'")  // ⭐ ดูว่ามีค่าหรือไม่
                Log.d("MenuDetail", "status: 'pending'")

                val orderRequest = OrderRequest(
                    userid = currentUserId,
                    menuid = menuIdInt,
                    cupsize = cupsize,
                    topping = topping,
                    status = "pending",
                    detailtext = detailtext.ifEmpty { null }
                )

                SupabaseConfig.client.from("orders")
                    .insert(orderRequest)

                Log.d("MenuDetail", "✅ บันทึกสำเร็จ!")

                activity?.runOnUiThread {
                    val successMessage = if (isEnglish) {
                        "Order placed successfully!"
                    } else {
                        "สั่งซื้อสำเร็จแล้ว!"
                    }

                    Toast.makeText(requireContext(), successMessage, Toast.LENGTH_SHORT).show()

                    parentFragmentManager.popBackStack()
                    (activity as? MainActivity)?.loadFragment(HistoryFragment())
                }

            } catch (e: Exception) {
                Log.e("MenuDetail", "❌ เกิดข้อผิดพลาด: ${e.message}", e)
                activity?.runOnUiThread {
                    val errorMessage = if (isEnglish) {
                        "Failed to place order: ${e.message}"
                    } else {
                        "สั่งซื้อไม่สำเร็จ: ${e.message}"
                    }
                    Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show()

                    orderButton.isEnabled = true
                    orderButton.text = if (isEnglish) "Order Now" else "กดสั่งซื้อ"
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateContentByLanguage()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        (activity as? MainActivity)?.setBottomNavigationVisibility(true)
    }
}