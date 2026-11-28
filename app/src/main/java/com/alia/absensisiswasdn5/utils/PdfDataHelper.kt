package com.alia.absensisiswasdn5.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object PdfDataHelper {

    // =====================================================
    // TABEL SEDERHANA (1 TABEL POLOS, UNTUK DATA GURU
    // ATAU DATA SISWA 1 KELAS SAJA)
    // =====================================================

    fun buatTabelSederhana(
        context: Context,
        judulDokumen: String,
        subjudul: String,
        namaFile: String,
        headerKolom: List<String>,
        lebarKolom: List<Float>,
        baris: List<List<String>>
    ) {
        val lebarHalaman = 595
        val tinggiHalaman = 842
        val margin = 30f

        val tinggiJudul = 55f
        val tinggiBarisHeader = 24f
        val tinggiBaris = 22f

        val lebarAreaTabel = lebarHalaman - (2 * margin)
        val totalRasioLebar = lebarKolom.sum()
        val lebarKolomAsli = lebarKolom.map { (it / totalRasioLebar) * lebarAreaTabel }

        val tinggiAreaTabel = tinggiHalaman - (2 * margin) - tinggiJudul - tinggiBarisHeader
        val barisPerHalaman = (tinggiAreaTabel / tinggiBaris).toInt()

        val pdfDocument = PdfDocument()

        val paintGaris = Paint().apply {
            color = Color.BLACK
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        val paintTeksNamaSekolah = Paint().apply {
            color = Color.BLACK
            textSize = 13f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val paintTeksSubjudul = Paint().apply {
            color = Color.parseColor("#555555")
            textSize = 9f
            textAlign = Paint.Align.CENTER
        }
        val paintTeksJudul = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val paintTeksHeader = Paint().apply {
            color = Color.BLACK
            textSize = 9f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val paintTeksIsi = Paint().apply {
            color = Color.BLACK
            textSize = 9f
            textAlign = Paint.Align.LEFT
        }

        var indexBaris = 0
        var nomorHalaman = 1

        while (indexBaris < baris.size || indexBaris == 0) {

            val pageInfo = PdfDocument.PageInfo.Builder(
                lebarHalaman, tinggiHalaman, nomorHalaman
            ).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val tengahHalaman = lebarHalaman / 2f

            canvas.drawText("SDN 5 CIKAOBANDUNG", tengahHalaman, margin + 14f, paintTeksNamaSekolah)
            canvas.drawText(subjudul, tengahHalaman, margin + 28f, paintTeksSubjudul)
            canvas.drawText(judulDokumen, tengahHalaman, margin + 44f, paintTeksJudul)

            canvas.drawLine(margin, margin + 50f, lebarHalaman - margin, margin + 50f, paintGaris)

            var posisiXHeader = margin
            val posisiYHeaderAtas = margin + tinggiJudul
            val posisiYHeaderBawah = posisiYHeaderAtas + tinggiBarisHeader

            for (i in headerKolom.indices) {
                canvas.drawRect(
                    posisiXHeader, posisiYHeaderAtas,
                    posisiXHeader + lebarKolomAsli[i], posisiYHeaderBawah,
                    paintGaris
                )
                canvas.drawText(
                    headerKolom[i],
                    posisiXHeader + (lebarKolomAsli[i] / 2),
                    posisiYHeaderBawah - (tinggiBarisHeader / 2) + 3f,
                    paintTeksHeader
                )
                posisiXHeader += lebarKolomAsli[i]
            }

            var posisiYBaris = posisiYHeaderBawah
            var jumlahBarisDiHalamanIni = 0

            while (indexBaris < baris.size && jumlahBarisDiHalamanIni < barisPerHalaman) {

                val dataBaris = baris[indexBaris]
                var posisiXBaris = margin

                for (i in dataBaris.indices) {
                    canvas.drawRect(
                        posisiXBaris, posisiYBaris,
                        posisiXBaris + lebarKolomAsli[i], posisiYBaris + tinggiBaris,
                        paintGaris
                    )
                    canvas.drawText(
                        dataBaris[i],
                        posisiXBaris + 4f,
                        posisiYBaris + tinggiBaris - 6f,
                        paintTeksIsi
                    )
                    posisiXBaris += lebarKolomAsli[i]
                }

                posisiYBaris += tinggiBaris
                indexBaris++
                jumlahBarisDiHalamanIni++
            }

            pdfDocument.finishPage(page)
            nomorHalaman++

            if (baris.isEmpty()) break
        }

        simpanDanBukaPdf(context, pdfDocument, namaFile)
    }

    // =====================================================
    // TABEL PER KELAS (UNTUK DATA SISWA SEMUA KELAS,
    // DIKELOMPOKKAN SEPERTI TAMPILAN CLUSTER DI APP)
    // =====================================================

    fun buatTabelPerKelas(
        context: Context,
        judulDokumen: String,
        subjudul: String,
        namaFile: String,
        headerKolom: List<String>,
        lebarKolom: List<Float>,
        dataPerKelas: List<Pair<String, List<List<String>>>>
    ) {
        val lebarHalaman = 595
        val tinggiHalaman = 842
        val margin = 30f

        val tinggiJudul = 55f
        val tinggiLabelKelas = 22f
        val tinggiBarisHeader = 22f
        val tinggiBaris = 20f

        val lebarAreaTabel = lebarHalaman - (2 * margin)
        val totalRasioLebar = lebarKolom.sum()
        val lebarKolomAsli = lebarKolom.map { (it / totalRasioLebar) * lebarAreaTabel }

        val batasBawahHalaman = tinggiHalaman - margin

        val pdfDocument = PdfDocument()

        val paintGaris = Paint().apply {
            color = Color.BLACK
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        val paintTeksNamaSekolah = Paint().apply {
            color = Color.BLACK
            textSize = 13f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val paintTeksSubjudul = Paint().apply {
            color = Color.parseColor("#555555")
            textSize = 9f
            textAlign = Paint.Align.CENTER
        }
        val paintTeksJudul = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val paintTeksLabelKelas = Paint().apply {
            color = Color.parseColor("#063B82")
            textSize = 11f
            isFakeBoldText = true
            textAlign = Paint.Align.LEFT
        }
        val paintTeksHeader = Paint().apply {
            color = Color.BLACK
            textSize = 9f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val paintTeksIsi = Paint().apply {
            color = Color.BLACK
            textSize = 9f
            textAlign = Paint.Align.LEFT
        }

        var nomorHalaman = 1
        var pageInfo = PdfDocument.PageInfo.Builder(lebarHalaman, tinggiHalaman, nomorHalaman).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas
        var posisiY = margin

        fun gambarJudulHalaman() {
            val tengahHalaman = lebarHalaman / 2f
            canvas.drawText("SDN 5 CIKAOBANDUNG", tengahHalaman, margin + 14f, paintTeksNamaSekolah)
            canvas.drawText(subjudul, tengahHalaman, margin + 28f, paintTeksSubjudul)
            canvas.drawText(judulDokumen, tengahHalaman, margin + 44f, paintTeksJudul)
            canvas.drawLine(margin, margin + 50f, lebarHalaman - margin, margin + 50f, paintGaris)
            posisiY = margin + tinggiJudul
        }

        fun halamanBaru() {
            pdfDocument.finishPage(page)
            nomorHalaman++
            pageInfo = PdfDocument.PageInfo.Builder(lebarHalaman, tinggiHalaman, nomorHalaman).create()
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            posisiY = margin
        }

        fun gambarHeaderTabel() {
            var x = margin
            for (i in headerKolom.indices) {
                canvas.drawRect(x, posisiY, x + lebarKolomAsli[i], posisiY + tinggiBarisHeader, paintGaris)
                canvas.drawText(headerKolom[i], x + (lebarKolomAsli[i] / 2), posisiY + tinggiBarisHeader - 6f, paintTeksHeader)
                x += lebarKolomAsli[i]
            }
            posisiY += tinggiBarisHeader
        }

        gambarJudulHalaman()

        for ((namaKelas, barisSiswa) in dataPerKelas) {

            if (posisiY + tinggiLabelKelas + tinggiBarisHeader + tinggiBaris > batasBawahHalaman) {
                halamanBaru()
            }

            posisiY += 10f
            canvas.drawText(namaKelas, margin, posisiY + tinggiLabelKelas - 8f, paintTeksLabelKelas)
            posisiY += tinggiLabelKelas

            gambarHeaderTabel()

            for (dataBaris in barisSiswa) {

                if (posisiY + tinggiBaris > batasBawahHalaman) {
                    halamanBaru()
                    gambarHeaderTabel()
                }

                var x = margin
                for (i in dataBaris.indices) {
                    canvas.drawRect(x, posisiY, x + lebarKolomAsli[i], posisiY + tinggiBaris, paintGaris)
                    canvas.drawText(dataBaris[i], x + 4f, posisiY + tinggiBaris - 6f, paintTeksIsi)
                    x += lebarKolomAsli[i]
                }
                posisiY += tinggiBaris
            }
        }

        pdfDocument.finishPage(page)

        simpanDanBukaPdf(context, pdfDocument, namaFile)
    }

    // =====================================================
    // SIMPAN & BUKA PDF (DIPAKAI KEDUA FUNGSI DI ATAS)
    // =====================================================

    private fun simpanDanBukaPdf(context: Context, pdfDocument: PdfDocument, namaFile: String) {
        val folderPdf = File(context.getExternalFilesDir(null), "pdf")
        if (!folderPdf.exists()) {
            folderPdf.mkdirs()
        }

        val file = File(folderPdf, "$namaFile.pdf".replace(" ", "_"))

        try {
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
            outputStream.close()

            bukaPdf(context, file)
        } catch (e: Exception) {
            android.widget.Toast.makeText(context, "Gagal menyimpan PDF: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun bukaPdf(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)

        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(uri, "application/pdf")
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            android.widget.Toast.makeText(context, "Tidak ada aplikasi untuk membuka PDF", android.widget.Toast.LENGTH_LONG).show()
        }
    }
}