package com.example.a029_post5.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.a029_post5.R
import com.example.a029_post5.databinding.ItemPostBinding
import com.example.a029_post5.model.Post

class PostAdapter(
    private val items: MutableList<Post>,
    private val onEdit: (Post) -> Unit,
    private val onDelete: (Post) -> Unit
) : RecyclerView.Adapter<PostAdapter.VH>() {

    inner class VH(val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: Post) {
            binding.txtUsername.text = post.username
            binding.txtCaption.text = post.caption

            // image posting: handle both URI string and url
            try {
                Glide.with(binding.root.context)
                    .load(if (post.imageUrl.isNotEmpty()) Uri.parse(post.imageUrl) else null)
                    .placeholder(R.drawable.ic_launcher_background)
                    .error(R.drawable.ic_launcher_background)
                    .into(binding.imgPost)
            } catch (e: Exception) {
                // fallback
                Glide.with(binding.root.context)
                    .load(post.imageUrl)
                    .into(binding.imgPost)
            }

            // profile image (circle)
            Glide.with(binding.root.context)
                .load(post.profileUrl)
                .circleCrop()
                .placeholder(R.drawable.ic_launcher_background)
                .into(binding.imgProfile)

            binding.imgMore.setOnClickListener { view ->
                val popup = PopupMenu(view.context, view)
                popup.menu.add("Edit")
                popup.menu.add("Hapus")
                popup.setOnMenuItemClickListener { menuItem ->
                    when (menuItem.title.toString()) {
                        "Edit" -> onEdit(post)
                        "Hapus" -> onDelete(post)
                    }
                    true
                }
                popup.show()
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}