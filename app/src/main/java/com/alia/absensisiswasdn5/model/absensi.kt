package com.alia.absensisiswasdn5.model

import com.google.firebase.Timestamp

data class Absensi(
    var id: String = "",
    val tanggal: Timestamp = Timestamp.now(),
    val siswaId: String = "",
    val guruId: String = "",
    val kelasId: String = "",
    val status: String = "",
    val keterangan: String = ""
)