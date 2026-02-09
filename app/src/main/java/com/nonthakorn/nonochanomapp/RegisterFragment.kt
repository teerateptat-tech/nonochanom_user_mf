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
data class RegisterRequest(
    val username: String,
    val phone: String,
    val password: String
)

class RegisterFragment : Fragment() {

    private lateinit var usernameEditText: TextInputEditText
    private lateinit var phoneEditText: TextInputEditText
    private lateinit var passwordEditText: TextInputEditText
    private lateinit var confirmPasswordEditText: TextInputEditText
    private lateinit var registerButton: Button
    private lateinit var loginLink: TextView
    private lateinit var backIcon: ImageView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        (activity as? MainActivity)?.setBottomNavigationVisibility(false)
        return inflater.inflate(R.layout.fragment_register, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupClickListeners()
    }

    private fun initViews(view: View) {
        usernameEditText = view.findViewById(R.id.edit_text_display_name)
        phoneEditText = view.findViewById(R.id.edit_text_email) // ใช้ ID เดิม แต่เปลี่ยนเป็นใส่เบอร์โทร
        passwordEditText = view.findViewById(R.id.edit_text_password)
        confirmPasswordEditText = view.findViewById(R.id.edit_text_confirm_password)
        registerButton = view.findViewById(R.id.button_register)
        loginLink = view.findViewById(R.id.text_login_link)
        backIcon = view.findViewById(R.id.icon_back)

        // เปลี่ยน hint เป็นเบอร์โทร
        phoneEditText.hint = "เบอร์โทร (10 หลัก)"
        phoneEditText.inputType = android.text.InputType.TYPE_CLASS_PHONE
    }

    private fun setupClickListeners() {
        registerButton.setOnClickListener {
            val username = usernameEditText.text.toString().trim()
            val phone = phoneEditText.text.toString().trim()
            val password = passwordEditText.text.toString()
            val confirmPassword = confirmPasswordEditText.text.toString()

            // Validation
            if (username.isEmpty() || phone.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
                Toast.makeText(context, "กรุณากรอกข้อมูลให้ครบ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (phone.length != 10) {
                Toast.makeText(context, "เบอร์โทรต้องมี 10 หลัก", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!phone.matches(Regex("^[0-9]+$"))) {
                Toast.makeText(context, "เบอร์โทรต้องเป็นตัวเลขเท่านั้น", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(context, "รหัสผ่านต้องมีอย่างน้อย 6 ตัวอักษร", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(context, "รหัสผ่านไม่ตรงกัน", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // เรียก register
            registerUser(username, phone, password)
        }

        loginLink.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(LoginFragment())
        }

        backIcon.setOnClickListener {
            (activity as? MainActivity)?.loadFragment(MenuFragment())
        }
    }

    private fun registerUser(username: String, phone: String, password: String) {
        registerButton.isEnabled = false
        registerButton.text = "กำลังสมัครสมาชิก..."

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                Log.d("Register", "กำลังตรวจสอบเบอร์โทร: $phone")

                // ตรวจสอบว่าเบอร์โทรซ้ำหรือไม่
                val existingUsers = SupabaseConfig.client.from("profiles")
                    .select {
                        filter { eq("phone", phone) }
                    }
                    .decodeList<UserProfile>()

                if (existingUsers.isNotEmpty()) {
                    activity?.runOnUiThread {
                        Toast.makeText(context, "❌ เบอร์โทรนี้ถูกใช้งานแล้ว", Toast.LENGTH_SHORT).show()
                        resetRegisterButton()
                    }
                    return@launch
                }

                Log.d("Register", "กำลังสร้างบัญชีใหม่...")

                // สร้างบัญชีใหม่
                val registerRequest = RegisterRequest(
                    username = username,
                    phone = phone,
                    password = password
                )

                SupabaseConfig.client.from("profiles")
                    .insert(registerRequest)

                Log.d("Register", "✅ สมัครสมาชิกสำเร็จ!")

                activity?.runOnUiThread {
                    Toast.makeText(context, "สมัครสมาชิกสำเร็จ! กรุณา Login", Toast.LENGTH_LONG).show()
                    (activity as? MainActivity)?.loadFragment(LoginFragment())
                }

            } catch (e: Exception) {
                Log.e("Register", "❌ เกิดข้อผิดพลาด: ${e.message}", e)
                activity?.runOnUiThread {
                    Toast.makeText(context, "เกิดข้อผิดพลาด: ${e.message}", Toast.LENGTH_LONG).show()
                    resetRegisterButton()
                }
            }
        }
    }

    private fun resetRegisterButton() {
        registerButton.isEnabled = true
        registerButton.text = "สมัครสมาชิก"
    }
}