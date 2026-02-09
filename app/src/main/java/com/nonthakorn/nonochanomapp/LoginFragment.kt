package com.nonthakorn.nonochanomapp

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val phone: String,
    val password: String
)

class LoginFragment : Fragment() {

    private lateinit var phoneEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var loginButton: Button
    private lateinit var registerLink: TextView
    private lateinit var backIcon: ImageView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        (activity as? MainActivity)?.setBottomNavigationVisibility(false)
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupClickListeners()
    }

    private fun initViews(view: View) {
        phoneEditText = view.findViewById(R.id.edit_text_email) // ใช้ ID เดิม แต่เปลี่ยนเป็นใส่เบอร์โทร
        passwordEditText = view.findViewById(R.id.edit_text_password)
        loginButton = view.findViewById(R.id.button_login)
        registerLink = view.findViewById(R.id.text_register_link)
        backIcon = view.findViewById(R.id.icon_back)

        // เปลี่ยน hint เป็นเบอร์โทร
        phoneEditText.hint = "เบอร์โทร (10 หลัก)"
        phoneEditText.inputType = android.text.InputType.TYPE_CLASS_PHONE
    }

    private fun setupClickListeners() {
        loginButton.setOnClickListener {
            val phone = phoneEditText.text.toString().trim()
            val password = passwordEditText.text.toString()

            // Validation
            if (phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "กรุณากรอกเบอร์โทรและรหัสผ่าน", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (phone.length != 10) {
                Toast.makeText(context, "เบอร์โทรต้องมี 10 หลัก", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // เรียก login
            loginUser(phone, password)
        }

        registerLink.setOnClickListener {
            (activity as? MainActivity)?.navigateToFragment(RegisterFragment())
        }

        backIcon.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(MenuFragment())
        }
    }

    private fun loginUser(phone: String, password: String) {
        // แสดง loading
        loginButton.isEnabled = false
        loginButton.text = "กำลังเข้าสู่ระบบ..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                Log.d("Login", "กำลัง login ด้วยเบอร์: $phone")

                // ค้นหา user ในฐานข้อมูล
                val users = SupabaseConfig.client.from("profiles")
                    .select {
                        filter {
                            eq("phone", phone)
                            eq("password", password)
                        }
                    }
                    .decodeList<UserProfile>()

                if (users.isEmpty()) {
                    // ไม่พบ user
                    activity?.runOnUiThread {
                        Toast.makeText(context, "❌ เบอร์โทรหรือรหัสผ่านไม่ถูกต้อง", Toast.LENGTH_SHORT).show()
                        resetLoginButton()
                    }
                    return@launch
                }

                // Login สำเร็จ
                val user = users[0]
                Log.d("Login", "✅ Login สำเร็จ: userid=${user.userid}, username=${user.username}")

                activity?.runOnUiThread {
                    // บันทึก session
                    UserSession.saveUserSession(requireContext(), user)

                    Toast.makeText(context, "เข้าสู่ระบบสำเร็จ!", Toast.LENGTH_SHORT).show()

                    // ไปหน้า Menu
                    (activity as? MainActivity)?.loadFragment(MenuFragment())
                }

            } catch (e: Exception) {
                Log.e("Login", "❌ เกิดข้อผิดพลาด: ${e.message}", e)
                activity?.runOnUiThread {
                    Toast.makeText(context, "เกิดข้อผิดพลาด: ${e.message}", Toast.LENGTH_LONG).show()
                    resetLoginButton()
                }
            }
        }
    }

    private fun resetLoginButton() {
        loginButton.isEnabled = true
        loginButton.text = "เข้าสู่ระบบ"
    }
}