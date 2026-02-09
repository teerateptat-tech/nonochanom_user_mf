package com.nonthakorn.nonochanomapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import androidx.fragment.app.Fragment


class LanguageSwitchFragment : Fragment() {

    private lateinit var btnBack: ImageView
    private lateinit var englishButton: Button
    private lateinit var thaiButton: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_language_switch, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Hide bottom navigation
        (activity as? MainActivity)?.setBottomNavigationVisibility(false)

        initViews(view)
        updateButtonStates()
        setupClickListeners()
    }

    private fun initViews(view: View) {
        btnBack = view.findViewById(R.id.btnback)
        englishButton = view.findViewById(R.id.english_button)
        thaiButton = view.findViewById(R.id.thai_button)
    }

    private fun setupClickListeners() {
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        thaiButton.setOnClickListener {
            changeLanguageAndGoBack("th")
        }

        englishButton.setOnClickListener {
            changeLanguageAndGoBack("en")
        }
    }

    private fun changeLanguageAndGoBack(languageCode: String) {
        // Change language
        LocaleHelper.setLocale(requireContext(), languageCode)

        // Recreate activity to apply language change
        activity?.recreate()
    }

    private fun updateButtonStates() {
        val currentLanguage = LocaleHelper.getLanguage(requireContext())

        if (currentLanguage == "th") {
            thaiButton.alpha = 1.0f
            englishButton.alpha = 0.6f
        } else {
            thaiButton.alpha = 0.6f
            englishButton.alpha = 1.0f
        }
    }
}