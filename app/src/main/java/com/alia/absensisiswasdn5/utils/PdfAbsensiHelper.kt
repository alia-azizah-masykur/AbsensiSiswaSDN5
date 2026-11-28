package com.alia.absensisiswasdn5.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.alia.absensisiswasdn5.model.Absensi
import com.alia.absensisiswasdn5.model.Siswa
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar

object PdfAbsensiHelper {

    private val namaBulan = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    fun buatDanBukaPdf(
        context: Context,
        namaKelas: String,
        bulan: Int,
        tahun: Int,
        listSiswa: List<Siswa>,
        listAbsensi: List<Absensi>
    ) {
        val jumlahHari = Calendar.getInstance().apply {
            set(Calendar.YEAR, tahun)
            set(Calendar.MONTH, bulan)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)

        val statusMap = mutableMapOf<String, MutableMap<Int, String>>()

        for (absensi in listAbsensi) {
            val kalenderAbsensi = Calendar.getInstance()
            kalenderAbsensi.time = absensi.tanggal.toDate()
            val hariKe = kalenderAbsensi.get(Calendar.DAY_OF_MONTH)

            val hurufStatus = when (absensi.status) {
                "Hadir" -> "H"
                "Izin" -> "I"
                "Sakit" -> "S"
                "Alpha" -> "A"
                else -> "-"
            }

            val petaSiswaIni = statusMap.getOrPut(absensi.siswaId) { mutableMapOf() }
            petaSiswaIni[hariKe] = hurufStatus
        }

        gambarPdf(context, namaKelas, bulan, tahun, jumlahHari, listSiswa, statusMap)
    }
    private fun gambarPdf(
        context: Context,
        namaKelas: String,
        bulan: Int,
        tahun: Int,
        jumlahHari: Int,
        listSiswa: List<Siswa>,
        statusMap: Map<String, MutableMap<Int, String>>
    ) {
        val lebarHalaman = 842
        val tinggiHalaman = 595
        val margin = 24f

        val lebarKolomNama = 130f
        val lebarKolomTotal = 24f
        val tinggiBarisHeader = 40f
        val tinggiBaris = 18f

        val lebarAreaTabel = lebarHalaman - (2 * margin) - lebarKolomNama - (4 * lebarKolomTotal)
        val lebarKolomTanggal = lebarAreaTabel / jumlahHari

        val tinggiJudul = 55f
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
            textAlign = Paint.Align.CENTER
        }
        val paintTeksNama = Paint().apply {
            color = Color.BLACK
            textSize = 9f
            textAlign = Paint.Align.LEFT
        }

        var indexSiswa = 0
        var nomorHalaman = 1

        while (indexSiswa < listSiswa.size) {

            val pageInfo = PdfDocument.PageInfo.Builder(
                lebarHalaman, tinggiHalaman, nomorHalaman
            ).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val tengahHalaman = lebarHalaman / 2f

            canvas.drawText(
                "SDN 5 CIKAOBANDUNG",
                tengahHalaman,
                margin + 14f,
                paintTeksNamaSekolah
            )

            canvas.drawText(
                "Rekap Absensi Bulanan",
                tengahHalaman,
                margin + 28f,
                paintTeksSubjudul
            )

            canvas.drawText(
                "$namaKelas - ${namaBulan[bulan]} $tahun",
                tengahHalaman,
                margin + 44f,
                paintTeksJudul
            )

            canvas.drawLine(
                margin, margin + 50f,
                lebarHalaman - margin, margin + 50f,
                paintGaris
            )

            var posisiXHeader = margin
            val posisiYHeaderAtas = margin + tinggiJudul
            val posisiYHeaderBawah = posisiYHeaderAtas + tinggiBarisHeader

            canvas.drawRect(
                posisiXHeader, posisiYHeaderAtas,
                posisiXHeader + lebarKolomNama, posisiYHeaderBawah,
                paintGaris
            )
            canvas.drawText(
                "Nama Siswa",
                posisiXHeader + (lebarKolomNama / 2),
                posisiYHeaderBawah - (tinggiBarisHeader / 2) + 3f,
                paintTeksHeader
            )
            posisiXHeader += lebarKolomNama

            for (tanggal in 1..jumlahHari) {
                canvas.drawRect(
                    posisiXHeader, posisiYHeaderAtas,
                    posisiXHeader + lebarKolomTanggal, posisiYHeaderBawah,
                    paintGaris
                )
                canvas.drawText(
                    tanggal.toString(),
                    posisiXHeader + (lebarKolomTanggal / 2),
                    posisiYHeaderBawah - (tinggiBarisHeader / 2) + 3f,
                    paintTeksHeader
                )
                posisiXHeader += lebarKolomTanggal
            }

            val labelTotal = listOf("H", "I", "S", "A")
            for (label in labelTotal) {
                canvas.drawRect(
                    posisiXHeader, posisiYHeaderAtas,
                    posisiXHeader + lebarKolomTotal, posisiYHeaderBawah,
                    paintGaris
                )
                canvas.drawText(
                    label,
                    posisiXHeader + (lebarKolomTotal / 2),
                    posisiYHeaderBawah - (tinggiBarisHeader / 2) + 3f,
                    paintTeksHeader
                )
                posisiXHeader += lebarKolomTotal
            }

            var posisiYBaris = posisiYHeaderBawah
            var jumlahBarisDiHalamanIni = 0

            while (indexSiswa < listSiswa.size && jumlahBarisDiHalamanIni < barisPerHalaman) {

                val siswa = listSiswa[indexSiswa]
                val statusSiswaIni = statusMap[siswa.id] ?: mutableMapOf()

                var posisiXBaris = margin

                canvas.drawRect(
                    posisiXBaris, posisiYBaris,
                    posisiXBaris + lebarKolomNama, posisiYBaris + tinggiBaris,
                    paintGaris
                )
                canvas.drawText(
                    siswa.nama,
                    posisiXBaris + 4f,
                    posisiYBaris + tinggiBaris - 5f,
                    paintTeksNama
                )
                posisiXBaris += lebarKolomNama

                var totalHadir = 0
                var totalIzin = 0
                var totalSakit = 0
                var totalAlpha = 0

                for (tanggal in 1..jumlahHari) {
                    val status = statusSiswaIni[tanggal] ?: ""

                    canvas.drawRect(
                        posisiXBaris, posisiYBaris,
                        posisiXBaris + lebarKolomTanggal, posisiYBaris + tinggiBaris,
                        paintGaris
                    )
                    if (status.isNotEmpty()) {
                        canvas.drawText(
                            status,
                            posisiXBaris + (lebarKolomTanggal / 2),
                            posisiYBaris + tinggiBaris - 5f,
                            paintTeksIsi
                        )
                    }
                    when (status) {
                        "H" -> totalHadir++
                        "I" -> totalIzin++
                        "S" -> totalSakit++
                        "A" -> totalAlpha++
                    }
                    posisiXBaris += lebarKolomTanggal
                }

                val totalPerStatus = listOf(totalHadir, totalIzin, totalSakit, totalAlpha)
                for (total in totalPerStatus) {
                    canvas.drawRect(
                        posisiXBaris, posisiYBaris,
                        posisiXBaris + lebarKolomTotal, posisiYBaris + tinggiBaris,
                        paintGaris
                    )
                    canvas.drawText(
                        total.toString(),
                        posisiXBaris + (lebarKolomTotal / 2),
                        posisiYBaris + tinggiBaris - 5f,
                        paintTeksIsi
                    )
                    posisiXBaris += lebarKolomTotal
                }

                posisiYBaris += tinggiBaris
                indexSiswa++
                jumlahBarisDiHalamanIni++
            }

            pdfDocument.finishPage(page)
            nomorHalaman++
        }

        simpanDanBukaPdf(context, pdfDocument, namaKelas, bulan, tahun)
    }
    private fun simpanDanBukaPdf(
        context: Context,
        pdfDocument: PdfDocument,
        namaKelas: String,
        bulan: Int,
        tahun: Int
    ) {
        val folderPdf = File(context.getExternalFilesDir(null), "pdf")
        if (!folderPdf.exists()) {
            folderPdf.mkdirs()
        }

        val namaFile = "Absensi_${namaKelas}_${namaBulan[bulan]}_$tahun.pdf"
            .replace(" ", "_")
        val file = File(folderPdf, namaFile)

        try {
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
            outputStream.close()

            bukaPdf(context, file)

        } catch (e: Exception) {
            android.widget.Toast.makeText(
                context,
                "Gagal menyimpan PDF: ${e.message}",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun bukaPdf(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            file
        )

        val intent = Intent(Intent.ACTION_VIEW)
        intent.setDataAndType(uri, "application/pdf")
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            android.widget.Toast.makeText(
                context,
                "Tidak ada aplikasi untuk membuka PDF",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }
}