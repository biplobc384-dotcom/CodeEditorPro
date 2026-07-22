package com.arifur.codeeditorpro

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.documentfile.provider.DocumentFile
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebViewAssetLoader.PathHandler
import com.arifur.codeeditorpro.databinding.ActivityMainBinding
import com.arifur.codeeditorpro.utils.*
import io.github.rosemoe.sora.text.ContentListener
import io.github.rosemoe.sora.widget.CodeEditor
import java.io.File
import java.io.InputStream

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var fileAdapter: FileAdapter
    private lateinit var tabAdapter: TabAdapter
    private lateinit var assetLoader: WebViewAssetLoader

    private var backPressedTime: Long = 0
    private var rootFolderUri: Uri? = null
    private var currentFolderUri: Uri? = null
    private var currentFileUri: Uri? = null
    private val openTabs = mutableListOf<DocumentFile>()

    private val openFolderLauncher = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let {
            contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            rootFolderUri = it
            currentFolderUri = it
            saveLastFolder(it)
            updateExplorer(it)
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupListeners()
        setupLivePreview()
        restoreLastSession()
        handleIncomingIntent(intent)
    }

    private fun setupUI() {
        val editor = binding.editorContainer.editor
        EditorConfig.setupDefault(editor)
        TagAutoCloser.attach(editor)
        ToolbarManager.setupToolbar(this, binding.layoutKeyboardToolbar.keyboardToolbar, editor)
        DrawerManager.setupDrawer(binding.drawerLayout, binding.includeTopBar.topBar)

        fileAdapter = FileAdapter(emptyList()) { clickedFile ->
            if (clickedFile.isDirectory) {
                currentFolderUri = clickedFile.uri
                updateExplorer(clickedFile.uri)
            } else if (clickedFile.isFile) {
                if (isTextFile(clickedFile)) openFile(clickedFile)
                else openWithSystemApp(clickedFile)
            }
        }
        binding.navDrawer.recyclerFiles.layoutManager = LinearLayoutManager(this)
        binding.navDrawer.recyclerFiles.adapter = fileAdapter

        tabAdapter = TabAdapter(openTabs, currentFileUri, { openFile(it) }, { closeTab(it) })
        binding.layoutTabBar.recyclerTabs.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.layoutTabBar.recyclerTabs.adapter = tabAdapter
    }

    private fun setupListeners() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    binding.drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    if (backPressedTime + 2000 > System.currentTimeMillis()) finish()
                    else {
                        Toast.makeText(this@MainActivity, "Press back again to exit", Toast.LENGTH_SHORT).show()
                        backPressedTime = System.currentTimeMillis()
                    }
                }
            }
        })

        val editor = binding.editorContainer.editor
        with(binding.includeTopBar) {
            btnMenuRun.setOnClickListener { runPreview() }
            btnMenuLive.setOnClickListener { toggleLivePreview() }
            btnMenuFolder.setOnClickListener { MenuManager.showFolderMenu(this@MainActivity, it, editor) }
            btnMenuEdit.setOnClickListener { MenuManager.showEditMenu(this@MainActivity, it, editor) }
            btnMenuMore.setOnClickListener { MenuManager.showEditMenu(this@MainActivity, it, editor) }
        }

        with(binding.includeBottomBar) {
            btnBottomUndo.setOnClickListener { if (editor.canUndo()) editor.undo() }
            btnBottomRedo.setOnClickListener { if (editor.canRedo()) editor.redo() }
            btnBottomSave.setOnClickListener { saveCurrentFile() }
            btnBottomFolder.setOnClickListener { binding.drawerLayout.openDrawer(GravityCompat.START) }
            btnBottomSearch.setOnClickListener { toggleSearchPanel() }
            btnBottomLeft.setOnClickListener { moveCursor(KeyEvent.KEYCODE_DPAD_LEFT) }
            btnBottomRight.setOnClickListener { moveCursor(KeyEvent.KEYCODE_DPAD_RIGHT) }
            btnBottomClose.setOnClickListener { closeCurrentFile() }
        }

        with(binding.navDrawer) {
            btnOpenFolder.setOnClickListener { openFolderLauncher.launch(null) }
            btnFolderUp.setOnClickListener { navigateUp() }
            btnNavGithub.setOnClickListener { openGitHubSync() }
        }

        fileAdapter.onRenameRequested = { renameFile(it) }
        fileAdapter.onDeleteRequested = { deleteFile(it) }

        setupSearchListeners()
    }

    private fun setupSearchListeners() {
        val search = binding.layoutSearch
        val editor = binding.editorContainer.editor

        search.btnCloseSearch.setOnClickListener {
            search.layoutSearchPanel.visibility = View.GONE
            editor.searcher.stopSearch()
        }

        search.etSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { performSearch() }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        search.cbMatchCase.setOnCheckedChangeListener { _, _ -> performSearch() }
        search.cbRegex.setOnCheckedChangeListener { _, _ -> performSearch() }
        search.btnSearchNext.setOnClickListener { editor.searcher.gotoNext() }
        search.btnSearchPrev.setOnClickListener { editor.searcher.gotoPrevious() }
        search.btnReplace.setOnClickListener { editor.searcher.replaceCurrentMatch(search.etReplace.text.toString()) }
        search.btnReplaceAll.setOnClickListener { editor.searcher.replaceAll(search.etReplace.text.toString()) }
    }

    private fun performSearch() {
        val search = binding.layoutSearch
        val text = search.etSearch.text.toString()
        if (text.isNotEmpty()) {
            val options = io.github.rosemoe.sora.widget.EditorSearcher.SearchOptions(!search.cbMatchCase.isChecked, search.cbRegex.isChecked)
            binding.editorContainer.editor.searcher.search(text, options)
        } else {
            binding.editorContainer.editor.searcher.stopSearch()
        }
    }

    private fun updateExplorer(uri: Uri) {
        val files = FileManager.getFilesFromFolder(this, uri)
        fileAdapter.updateData(files)
        binding.navDrawer.tvCurrentPath.text = uri.path?.substringAfterLast(':') ?: "Root"
        binding.navDrawer.btnFolderUp.visibility = if (uri == rootFolderUri) View.GONE else View.VISIBLE
    }

    private fun openFile(file: DocumentFile) {
        val editor = binding.editorContainer.editor
        if (currentFileUri != null && currentFileUri != file.uri) {
            FileManager.saveFileContent(this, currentFileUri!!, editor.text.toString())
        }

        editor.setText(FileManager.readFileContent(this, file.uri))
        TagAutoCloser.attach(editor)
        currentFileUri = file.uri
        saveLastFile(file.uri)

        val fileName = file.name ?: "untitled"
        binding.includeTopBar.tvFileName.text = fileName
        LanguageManager.applyLanguage(editor, fileName.substringAfterLast('.', ""))
        TagAutoCloser.setExtension(fileName.substringAfterLast('.', ""))

        if (binding.liveWebView.visibility == View.VISIBLE) refreshLivePreview()

        if (openTabs.none { it.uri == file.uri }) openTabs.add(file)
        updateTabs()
        binding.drawerLayout.closeDrawer(GravityCompat.START)
    }

    private fun saveCurrentFile() {
        currentFileUri?.let {
            if (FileManager.saveFileContent(this, it, binding.editorContainer.editor.text.toString())) {
                Toast.makeText(this, "File Saved", Toast.LENGTH_SHORT).show()
            }
        } ?: Toast.makeText(this, "No file open", Toast.LENGTH_SHORT).show()
    }

    private fun closeCurrentFile() {
        binding.editorContainer.editor.setText("")
        binding.includeTopBar.tvFileName.text = "untitled"
        currentFileUri = null
        saveLastFile(null)
        updateTabs()
    }

    private fun closeTab(file: DocumentFile) {
        openTabs.removeAll { it.uri == file.uri }
        if (currentFileUri == file.uri) {
            if (openTabs.isNotEmpty()) openFile(openTabs.last())
            else closeCurrentFile()
        }
        updateTabs()
    }

    private fun updateTabs() {
        tabAdapter.updateData(openTabs, currentFileUri)
        saveOpenTabs()
    }

    private fun setupLivePreview() {
        binding.liveWebView.settings.javaScriptEnabled = true
        assetLoader = WebViewAssetLoader.Builder()
            .setDomain("appassets.androidplatform.net")
            .addPathHandler("/local_files/", object : PathHandler {
                override fun handle(path: String): WebResourceResponse? {
                    val baseUri = currentFileUri?.let { uri ->
                        if (uri.scheme == "file") Uri.fromFile(File(uri.path!!).parentFile)
                        else currentFolderUri
                    } ?: return null
                    
                    return try {
                        val parentDir = if (baseUri.scheme == "content") DocumentFile.fromTreeUri(this@MainActivity, baseUri)
                        else DocumentFile.fromFile(File(baseUri.path!!))
                        
                        val file = findFileRecursively(parentDir, path)
                        file?.let { WebResourceResponse(it.type ?: "application/octet-stream", null, contentResolver.openInputStream(it.uri)) }
                    } catch (e: Exception) { null }
                }
            }).build()

        binding.liveWebView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                return assetLoader.shouldInterceptRequest(request!!.url)
            }
        }

        binding.editorContainer.editor.text.addContentListener(object : ContentListener {
            override fun beforeReplace(content: io.github.rosemoe.sora.text.Content) {}
            override fun afterInsert(content: io.github.rosemoe.sora.text.Content, sL: Int, sC: Int, eL: Int, eC: Int, inserted: CharSequence) {
                if (binding.liveWebView.visibility == View.VISIBLE) refreshLivePreview()
            }
            override fun afterDelete(content: io.github.rosemoe.sora.text.Content, sL: Int, sC: Int, eL: Int, eC: Int, deleted: CharSequence) {
                if (binding.liveWebView.visibility == View.VISIBLE) refreshLivePreview()
            }
        })
    }

    private val previewHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private val refreshRunnable = Runnable {
        binding.liveWebView.loadDataWithBaseURL("https://appassets.androidplatform.net/local_files/", binding.editorContainer.editor.text.toString(), "text/html", "UTF-8", null)
    }

    private fun refreshLivePreview() {
        previewHandler.removeCallbacks(refreshRunnable)
        previewHandler.postDelayed(refreshRunnable, 500)
    }

    private fun toggleLivePreview() {
        if (binding.liveWebView.visibility == View.VISIBLE) {
            binding.liveWebView.visibility = View.GONE
            binding.splitDivider.visibility = View.GONE
        } else {
            if (getCurrentFileName().lowercase().let { it.endsWith(".html") || it.endsWith(".htm") }) {
                binding.liveWebView.visibility = View.VISIBLE
                binding.splitDivider.visibility = View.VISIBLE
                refreshLivePreview()
            } else {
                Toast.makeText(this, "Only for HTML", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun runPreview() {
        val intent = Intent(this, PreviewActivity::class.java).apply {
            putExtra("html_code", binding.editorContainer.editor.text.toString())
            currentFileUri?.let { uri ->
                val baseUri = if (uri.scheme == "file") Uri.fromFile(File(uri.path!!).parentFile) else currentFolderUri
                baseUri?.let { putExtra("base_uri", it.toString()) }
            }
        }
        startActivity(intent)
    }

    private fun openGitHubSync() {
        val intent = Intent(this, GitHubActivity::class.java).apply {
            putExtra("file_name", getCurrentFileName())
            putExtra("file_content", binding.editorContainer.editor.text.toString())
        }
        startActivity(intent)
        binding.drawerLayout.closeDrawer(GravityCompat.START)
    }

    private fun navigateUp() {
        currentFolderUri?.let { uri ->
            val currentFolder = if (uri.scheme == "file") DocumentFile.fromFile(File(uri.path!!))
            else DocumentFile.fromTreeUri(this, uri)
            currentFolder?.parentFile?.let {
                currentFolderUri = it.uri
                updateExplorer(it.uri)
            }
        }
    }

    private fun moveCursor(keyCode: Int) {
        binding.editorContainer.editor.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        binding.editorContainer.editor.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun toggleSearchPanel() {
        binding.layoutSearch.layoutSearchPanel.apply {
            visibility = if (visibility == View.VISIBLE) View.GONE else View.VISIBLE
            if (visibility == View.VISIBLE) binding.layoutSearch.etSearch.requestFocus()
        }
    }

    private fun renameFile(file: DocumentFile) {
        DialogManager.showSaveDialog(this, file.name?.substringBeforeLast(".") ?: "", file.name?.substringAfterLast(".") ?: "") { newName, ext ->
            if (FileManager.renameFile(this, file.uri, "$newName.$ext")) {
                currentFolderUri?.let { updateExplorer(it) }
                Toast.makeText(this, "Renamed", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteFile(file: DocumentFile) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete")
            .setMessage("Delete ${file.name}?")
            .setPositiveButton("Yes") { _, _ ->
                if (FileManager.deleteFile(this, file.uri)) {
                    closeTab(file)
                    currentFolderUri?.let { updateExplorer(it) }
                }
            }.setNegativeButton("No", null).show()
    }

    private fun isTextFile(file: DocumentFile): Boolean {
        val mime = contentResolver.getType(file.uri) ?: ""
        return mime.startsWith("text/") || mime == "application/javascript" || mime == "application/json" || 
               file.name?.substringAfterLast('.', "") in listOf("html", "css", "js", "kt", "java", "py", "php", "cpp", "c", "h", "txt")
    }

    private fun openWithSystemApp(file: DocumentFile) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(file.uri, contentResolver.getType(file.uri))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(intent)
        } catch (e: Exception) { Toast.makeText(this, "No app found", Toast.LENGTH_SHORT).show() }
    }

    override fun onResume() {
        super.onResume()
        EditorConfig.setupDefault(binding.editorContainer.editor)
    }

    override fun onPause() {
        super.onPause()
        currentFileUri?.let { FileManager.saveFileContent(this, it, binding.editorContainer.editor.text.toString()) }
    }

    fun getCurrentFileName(): String = binding.includeTopBar.tvFileName.text.toString()

    private fun saveLastFolder(uri: Uri) {
        getSharedPreferences("app_prefs", MODE_PRIVATE).edit().putString("last_folder_uri", uri.toString()).apply()
    }

    private fun saveLastFile(uri: Uri?) {
        getSharedPreferences("app_prefs", MODE_PRIVATE).edit().apply {
            if (uri != null) putString("last_file_uri", uri.toString()) else remove("last_file_uri")
        }.apply()
    }

    private fun saveOpenTabs() {
        val uris = openTabs.map { it.uri.toString() }.toSet()
        getSharedPreferences("app_prefs", MODE_PRIVATE).edit().putStringSet("open_tabs", uris).apply()
    }

    private fun restoreLastSession() {
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        val folderUriString = prefs.getString("last_folder_uri", null)
        val fileUriString = prefs.getString("last_file_uri", null)
        val tabUris = prefs.getStringSet("open_tabs", emptySet())

        if (folderUriString != null && folderUriString != Uri.EMPTY.toString()) {
            try {
                val folderUri = Uri.parse(folderUriString)
                rootFolderUri = folderUri
                currentFolderUri = folderUri
                updateExplorer(folderUri)
                
                tabUris?.forEach { uriString ->
                    val uri = Uri.parse(uriString)
                    val file = if (uri.scheme == "file") DocumentFile.fromFile(File(uri.path!!))
                    else DocumentFile.fromSingleUri(this, uri)
                    if (file?.exists() == true) openTabs.add(file)
                }

                if (fileUriString != null) {
                    val fileUri = Uri.parse(fileUriString)
                    val file = if (fileUri.scheme == "file") DocumentFile.fromFile(File(fileUri.path!!))
                    else DocumentFile.fromSingleUri(this, fileUri)
                    if (file?.exists() == true) openFile(file)
                } else if (openTabs.isNotEmpty()) openFile(openTabs.last())
                updateTabs()
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    private fun handleIncomingIntent(intent: Intent?) {
        intent?.let {
            if (it.action == Intent.ACTION_VIEW) {
                it.data?.let { uri ->
                    DocumentFile.fromSingleUri(this, uri)?.takeIf { f -> f.exists() }?.let { f -> openFile(f) }
                }
            } else if (it.action == Intent.ACTION_SEND) {
                val stream = if (android.os.Build.VERSION.SDK_INT >= 33) it.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                else it.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
                stream?.let { s -> DocumentFile.fromSingleUri(this, s)?.takeIf { f -> f.exists() }?.let { f -> openFile(f) } }
                ?: it.getStringExtra(Intent.EXTRA_TEXT)?.let { t -> binding.editorContainer.editor.setText(it.getStringExtra(Intent.EXTRA_TEXT)) }
            }
        }
    }

    private fun findFileRecursively(parent: DocumentFile?, path: String): DocumentFile? {
        var current: DocumentFile? = parent ?: return null
        path.split("/").filter { it.isNotEmpty() }.forEach { part ->
            current = current?.findFile(part) ?: return null
        }
        return current
    }

    private fun getDefaultFolderUri(): Uri {
        val defaultDir = File(filesDir, "CodeEditorPro")
        if (!defaultDir.exists()) defaultDir.mkdirs()
        return Uri.fromFile(defaultDir)
    }
}
