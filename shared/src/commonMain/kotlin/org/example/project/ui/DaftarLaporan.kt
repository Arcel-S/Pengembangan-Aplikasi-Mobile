package org.example.project.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

/** Menyaring laporan yang belum selesai dan mengurutkannya dari ID terbaru. */
fun laporanBelumSelesaiTerbaru(semua: List<Laporan>): List<Laporan> =
    semua
        .filter { it.status !is StatusLaporan.Selesai }
        .sortedByDescending { it.id }

/** Menjalankan fungsi lambda [aksi] sebanyak [kali] dengan nomor urut mulai dari 1. */
fun ulangi(kali: Int, aksi: (Int) -> Unit) {
    for (i in 1..kali) {
        aksi(i)
    }
}

/** Menampilkan daftar kartu laporan secara lazy agar efisien untuk ratusan item. */
@Composable
fun DaftarLaporan(
    semua: List<Laporan>,
    onPilih: (Laporan) -> Unit,
    modifier: Modifier = Modifier.fillMaxSize(),
    listState: LazyListState = rememberLazyListState(),
) {
    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(semua, key = { it.id }) { laporan ->
            KartuLaporan(
                laporan = laporan,
                onKlik = { onPilih(laporan) },
            )
        }
    }
}
