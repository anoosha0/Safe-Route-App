package com.example.saferoute

import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.saferoute.databinding.ActivityTrustedContactsBinding

class TrustedContactsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrustedContactsBinding
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrustedContactsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences("contacts", MODE_PRIVATE)

        loadContacts()

        binding.saveBtn.setOnClickListener {
            saveContacts()
        }
    }

    private fun loadContacts() {
        binding.yourName.setText(prefs.getString("yourName", ""))
        binding.c1Name.setText(prefs.getString("c1_name", ""))
        binding.c1Phone.setText(prefs.getString("c1_phone", ""))
        binding.c2Name.setText(prefs.getString("c2_name", ""))
        binding.c2Phone.setText(prefs.getString("c2_phone", ""))
        binding.c3Name.setText(prefs.getString("c3_name", ""))
        binding.c3Phone.setText(prefs.getString("c3_phone", ""))
        binding.fakeCallerName.setText(prefs.getString("fakeCallerName", ""))
    }

    private fun saveContacts() {
        prefs.edit().apply {
            putString("yourName", binding.yourName.text.toString())
            putString("c1_name", binding.c1Name.text.toString())
            putString("c1_phone", binding.c1Phone.text.toString())
            putString("c2_name", binding.c2Name.text.toString())
            putString("c2_phone", binding.c2Phone.text.toString())
            putString("c3_name", binding.c3Name.text.toString())
            putString("c3_phone", binding.c3Phone.text.toString())
            putString("fakeCallerName", binding.fakeCallerName.text.toString())
            apply()
        }
    }
}