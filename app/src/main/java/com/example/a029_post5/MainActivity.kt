package com.example.a029_post5

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.a029_post5.adapter.PostAdapter
import com.example.a029_post5.databinding.ActivityMainBinding
import com.example.a029_post5.model.Post

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: PostAdapter
    private val postList = mutableListOf<Post>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = PostAdapter(postList,
            onEdit = { post -> editPost(post) },
            onDelete = { post -> deletePost(post) }
        )

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.fabAddPost.setOnClickListener {
            AddPostDialog({ newPost ->
                // add new post on top
                postList.add(0, newPost)
                adapter.notifyItemInserted(0)
                binding.recyclerView.scrollToPosition(0)
            }).show(supportFragmentManager, "AddPostDialog")
        }

        // sample data (optional)
        if (postList.isEmpty()) addSample()
    }

    private fun addSample() {
        postList.add(
            Post(
                id = 1,
                username = "UserDemo",
                caption = "Contoh posting dari internet",
                imageUrl = "https://picsum.photos/600/400?random=5",
                profileUrl = "https://randomuser.me/api/portraits/women/44.jpg"
            )
        )
        adapter.notifyDataSetChanged()
    }

    private fun editPost(post: Post) {
        AddPostDialog({ updated ->
            val idx = postList.indexOfFirst { it.id == post.id }
            if (idx != -1) {
                postList[idx] = updated
                adapter.notifyItemChanged(idx)
            }
        }, existingPost = post).show(supportFragmentManager, "EditPostDialog")
    }

    private fun deletePost(post: Post) {
        val idx = postList.indexOf(post)
        if (idx != -1) {
            postList.removeAt(idx)
            adapter.notifyItemRemoved(idx)
        }
    }
}