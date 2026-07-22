package com.arifur.codeeditorpro

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.arifur.codeeditorpro.databinding.ActivityGithubBinding
import com.arifur.codeeditorpro.utils.*
import kotlinx.coroutines.launch

class GitHubActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGithubBinding
    private var githubToken: String? = null
    private var currentUser: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGithubBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadToken()
        setupListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbarGithub)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarGithub.setNavigationOnClickListener { finish() }
    }

    private fun loadToken() {
        val prefs = getSharedPreferences("github_prefs", Context.MODE_PRIVATE)
        githubToken = prefs.getString("token", null)
        if (githubToken != null) fetchUserData()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            if (githubToken == null) showTokenInputDialog() else logout()
        }

        binding.btnCreateRepo.setOnClickListener { createRepository() }
        binding.btnUploadFile.setOnClickListener { uploadCurrentFile() }
    }

    private fun showTokenInputDialog() {
        val editText = EditText(this).apply { hint = "Enter Personal Access Token" }
        
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("GitHub Login")
            .setMessage("Please enter your GitHub Personal Access Token (PAT) with 'repo' scope.")
            .setView(editText)
            .setPositiveButton("Login") { _, _ ->
                val token = editText.text.toString().trim()
                if (token.isNotEmpty()) {
                    githubToken = token
                    fetchUserData()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun fetchUserData() {
        lifecycleScope.launch {
            try {
                val user = GitHubManager.service.getUser("Bearer $githubToken")
                currentUser = user.login
                binding.tvStatus.text = "Logged in as: ${user.login}"
                binding.btnLogin.text = "Logout"
                binding.layoutActions.visibility = View.VISIBLE
                
                getSharedPreferences("github_prefs", Context.MODE_PRIVATE)
                    .edit().putString("token", githubToken).apply()
                
            } catch (e: Exception) {
                Toast.makeText(this@GitHubActivity, "Login failed: ${e.message}", Toast.LENGTH_SHORT).show()
                logout()
            }
        }
    }

    private fun logout() {
        githubToken = null
        currentUser = null
        binding.tvStatus.text = "Not logged in"
        binding.btnLogin.text = "Login with GitHub"
        binding.layoutActions.visibility = View.GONE
        getSharedPreferences("github_prefs", Context.MODE_PRIVATE).edit().remove("token").apply()
    }

    private fun createRepository() {
        val name = binding.etRepoName.text.toString().trim()
        if (name.isEmpty()) return

        lifecycleScope.launch {
            try {
                val response = GitHubManager.service.createRepo("Bearer $githubToken", RepoRequest(name))
                Toast.makeText(this@GitHubActivity, "Repo Created: ${response.htmlUrl}", Toast.LENGTH_LONG).show()
                binding.etTargetRepo.setText(name)
            } catch (e: Exception) {
                Toast.makeText(this@GitHubActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun uploadCurrentFile() {
        val repo = binding.etTargetRepo.text.toString().trim()
        val owner = currentUser ?: return
        if (repo.isEmpty()) return

        val fileName = intent.getStringExtra("file_name") ?: "demo.txt"
        val content = intent.getStringExtra("file_content") ?: ""
        
        if (content.isEmpty()) {
            Toast.makeText(this, "File is empty", Toast.LENGTH_SHORT).show()
            return
        }

        uploadToGitHub(owner, repo, fileName, content)
    }

    private fun uploadToGitHub(owner: String, repo: String, path: String, content: String) {
        lifecycleScope.launch {
            try {
                val base64Content = GitHubManager.encodeToBase64(content)
                val request = FileRequest("Update $path from Code Editor Pro", base64Content)
                
                val existingFile = GitHubManager.service.getFileContent("Bearer $githubToken", owner, repo, path)
                val sha = if (existingFile.isSuccessful) existingFile.body()?.sha else null
                
                val finalRequest = if (sha != null) request.copy(sha = sha) else request
                
                val response = GitHubManager.service.uploadFile("Bearer $githubToken", owner, repo, path, finalRequest)
                
                if (response.isSuccessful) {
                    Toast.makeText(this@GitHubActivity, "File Uploaded Successfully", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@GitHubActivity, "Upload failed: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@GitHubActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
