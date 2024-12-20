package com.dicoding.dstoryapp.customview

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.util.Patterns
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class CustomEmailEditText(
    context: Context,
    attrs: AttributeSet? = null
) : TextInputEditText(context, attrs){
    init {
        addTextChangedListener(object : TextWatcher{
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
                val parentLayout = parent.parent as? TextInputLayout
                if (!p0.isNullOrEmpty() && !p0.contains('@')) {
                    parentLayout?.error = "Email harus mengandung '@'"
                } else if (!p0.isNullOrEmpty() && !Patterns.EMAIL_ADDRESS.matcher(p0).matches()) {
                    parentLayout?.error = "Format email tidak valid"
                } else {
                    parentLayout?.error = null
                }
            }

            override fun afterTextChanged(p0: Editable?) {}

        })
    }
}