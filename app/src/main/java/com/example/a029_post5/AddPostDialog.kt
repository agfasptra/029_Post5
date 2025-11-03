package com.example.a029_post5

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.example.a029_post5.databinding.DialogAddPostBinding
import com.example.a029_post5.model.Post
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AddPostDialog(
    private val onSave: (Post) -> Unit,
    private val existingPost: Post? = null
) : BottomSheetDialogFragment() {

    private lateinit var binding: DialogAddPostBinding
    private var selectedImageUri: Uri? = null

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImageUri = it
                binding.imgPreview.setImageURI(it)
            }
        }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = DialogAddPostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Jika edit, isi data awal
        existingPost?.let { p ->
            binding.txtUsername.setText(p.username)
            binding.txtCaption.setText(p.caption)
            if (p.imageUrl.isNotEmpty()) {
                selectedImageUri = Uri.parse(p.imageUrl)
                binding.imgPreview.setImageURI(selectedImageUri)
            }
        }

        binding.btnPickImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnSave.setOnClickListener {
            val username = binding.txtUsername.text.toString().trim()
            val caption = binding.txtCaption.text.toString().trim()

            if (username.isEmpty() || caption.isEmpty() || selectedImageUri == null) {
                Toast.makeText(requireContext(), "Lengkapi semua data dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val post = Post(
                id = existingPost?.id ?: (System.currentTimeMillis() and 0x7fffffff).toInt(),
                username = username,
                caption = caption,
                imageUrl = selectedImageUri.toString(),
                profileUrl = existingPost?.profileUrl ?: "https://randomuser.me/api/portraits/men/1.jpg"
            )

            onSave(post)
            dismiss()
        }
    }
}