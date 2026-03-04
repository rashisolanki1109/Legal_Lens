package com.example.legallens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.legallens.databinding.ActivityPdfViewerBinding
import java.io.File
import java.io.FileOutputStream
import android.graphics.pdf.PdfRenderer
import android.view.View
import android.widget.EditText
import androidx.appcompat.app.AlertDialog

class PDFViewerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPdfViewerBinding

    private var parcelFileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null
    private var currentPageIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPdfViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val assetName = intent.getStringExtra("assetName") ?: "bhartiya_nyay_sanhita.pdf"
        currentPageIndex = intent.getIntExtra("pageNumber", 0)

        setupToolbar()
        
        binding.root.post {
            try {
                openRenderer(assetName)
                showPage(currentPageIndex)
            } catch (e: Exception) {
                Log.e("PDFViewerActivity", "Error opening PDF", e)
                Toast.makeText(this, "Unable to open PDF: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }

        binding.btnPrev.setOnClickListener {
            if (currentPageIndex > 0) {
                showPage(currentPageIndex - 1)
            }
        }

        binding.btnNext.setOnClickListener {
            pdfRenderer?.let {
                if (currentPageIndex < it.pageCount - 1) {
                    showPage(currentPageIndex + 1)
                }
            }
        }

        binding.btnJumpToPage.setOnClickListener {
            showJumpToPageDialog()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            title = "" 
        }
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun showJumpToPageDialog() {
        val input = EditText(this)
        input.hint = "Enter page number (1 - ${pdfRenderer?.pageCount ?: 1})"
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER

        AlertDialog.Builder(this)
            .setTitle("Jump to Page")
            .setView(input)
            .setPositiveButton("Go") { _, _ ->
                val pageStr = input.text.toString()
                if (pageStr.isNotEmpty()) {
                    val pageNum = pageStr.toInt() - 1
                    if (pageNum in 0 until (pdfRenderer?.pageCount ?: 0)) {
                        showPage(pageNum)
                    } else {
                        Toast.makeText(this, "Invalid page number", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    @Throws(Exception::class)
    private fun openRenderer(assetName: String) {
        val tmpFile = File(cacheDir, "temp_viewer.pdf")
        
        assets.open(assetName).use { input ->
            FileOutputStream(tmpFile).use { output ->
                input.copyTo(output)
            }
        }

        parcelFileDescriptor = ParcelFileDescriptor.open(tmpFile, ParcelFileDescriptor.MODE_READ_ONLY)
        parcelFileDescriptor?.let {
            pdfRenderer = PdfRenderer(it)
        } ?: throw Exception("Failed to obtain ParcelFileDescriptor")
    }

    private fun showPage(index: Int) {
        val renderer = pdfRenderer ?: return
        if (index < 0 || index >= renderer.pageCount) return

        currentPageIndex = index

        try {
            renderer.openPage(index).use { page ->
                val viewWidth = binding.ivPdfPage.width
                val viewHeight = binding.ivPdfPage.height
                
                if (viewWidth <= 0 || viewHeight <= 0) return

                val pageAspectRatio = page.width.toFloat() / page.height.toFloat()
                val viewAspectRatio = viewWidth.toFloat() / viewHeight.toFloat()

                val bitmapWidth: Int
                val bitmapHeight: Int
                if (pageAspectRatio > viewAspectRatio) {
                    bitmapWidth = viewWidth
                    bitmapHeight = (viewWidth / pageAspectRatio).toInt()
                } else {
                    bitmapHeight = viewHeight
                    bitmapWidth = (viewHeight * pageAspectRatio).toInt()
                }

                val bitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.WHITE)
                
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                
                binding.ivPdfPage.setImageBitmap(bitmap)
                binding.tvPageInfo.text = "Page ${index + 1} of ${renderer.pageCount}"
            }
        } catch (e: Exception) {
            Log.e("PDFViewerActivity", "Error rendering page $index", e)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        pdfRenderer?.close()
        parcelFileDescriptor?.close()
    }
}
