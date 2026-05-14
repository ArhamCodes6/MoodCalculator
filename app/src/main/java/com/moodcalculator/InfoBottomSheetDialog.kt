package com.moodcalculator

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.moodcalculator.databinding.DialogInfoBinding

/**
 * A proper BottomSheet modal (not a Toast or AlertDialog)
 * that explains how the mood calculation works.
 */
class InfoBottomSheetDialog : BottomSheetDialogFragment() {

    private lateinit var binding: DialogInfoBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DialogInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Close button dismisses the sheet
        binding.btnGotIt.setOnClickListener {
            dismiss()
        }
    }
}