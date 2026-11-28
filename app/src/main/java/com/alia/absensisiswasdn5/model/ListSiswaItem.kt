package com.alia.absensisiswasdn5.model

sealed class ListSiswaItem {
    data class Header(val namaKelas: String) : ListSiswaItem()
    data class DataSiswa(val siswa: Siswa) : ListSiswaItem()
    data class ShowMore(val kelasId: String, val sisaJumlah: Int) : ListSiswaItem()
}