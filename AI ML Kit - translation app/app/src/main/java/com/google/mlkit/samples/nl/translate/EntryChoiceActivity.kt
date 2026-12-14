package com.google.mlkit.samples.nl.translate

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.mlkit.samples.nl.translate.java.MainActivity as JavaMainActivity
import com.google.mlkit.samples.nl.translate.kotlin.MainActivity as KotlinMainActivity

class EntryChoiceActivity : AppCompatActivity() {

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val layout = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      gravity = Gravity.CENTER
      setPadding(64, 64, 64, 64)
    }

    val javaButton = Button(this).apply {
      text = "Run Java Quickstart"
      setOnClickListener {
        startActivity(Intent(this@EntryChoiceActivity, JavaMainActivity::class.java))
      }
    }

    val kotlinButton = Button(this).apply {
      text = "Run Kotlin Quickstart"
      setOnClickListener {
        startActivity(Intent(this@EntryChoiceActivity, KotlinMainActivity::class.java))
      }
    }

    val params = LinearLayout.LayoutParams(
      ViewGroup.LayoutParams.MATCH_PARENT,
      ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply {
      setMargins(0, 24, 0, 24)
    }

    layout.addView(javaButton, params)
    layout.addView(kotlinButton, params)

    setContentView(layout)
  }

  companion object {
    init {
      AppCompatDelegate.setCompatVectorFromResourcesEnabled(true)
    }
  }
}
