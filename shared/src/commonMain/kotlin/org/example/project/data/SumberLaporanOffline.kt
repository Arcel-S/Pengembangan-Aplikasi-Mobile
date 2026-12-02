package org.example.project.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.example.project.db.Draf
import org.example.project.db.LaporKampusDb
import org.example.project.db.LaporanEntity
import org.example.project.model.Laporan
import org.example.project.model.StatusLaporan

/** Menerjemahkan [LaporanEntity] dari SQLDelight ke model domain [Laporan]. */
fun LaporanEntity.keLaporan() = Laporan(
    id = id.toInt(),
    judul = judul,
    lokasi = lokasi,
    fotoUrl = null,
    status = when (status) {
        "Diproses" -> StatusLaporan.Diproses(petugas.orEmpty())
        "Selesai" -> StatusLaporan.Selesai(catatan.orEmpty())
        else -> StatusLaporan.Baru
    },
)

/** Memantau seluruh baris [LaporanEntity] sebagai [Flow] reaktif dari SQLite. */
fun pantauSemua(db: LaporKampusDb): Flow<List<Laporan>> =
    db.laporanQueries.semua()
        .asFlow()
        .mapToList(Dispatchers.Default)
        .map { daftar -> daftar.map { it.keLaporan() } }

/**
 * Repository offline-first (Modul 7 Langkah 9–10):
 * - Layar membaca dari database SQLDelight (`pantauSemua` / `pantau`).
 * - Jaringan menyegarkan database di dalam `transaction` setelah respons server berhasil diterima.
 * - Draf form dikelola lewat tabel `Draf` agar ViewModel tidak memegang `DrafQueries` langsung.
 */
class SumberLaporanOffline(
    private val db: LaporKampusDb,
    private val api: LaporanApi,
) : SumberLaporan {

    override fun pantauSemua(): Flow<List<Laporan>> = pantauSemua(db)

    override suspend fun segarkan() {
        val dariServer = api.semua()
        db.transaction {
            db.laporanQueries.hapusSemua()
            dariServer.forEach { simpanKeDb(it) }
        }
    }

    override suspend fun semua(): List<Laporan> {
        segarkan()
        return db.laporanQueries.semua().executeAsList().map { it.keLaporan() }
    }

    override suspend fun ambil(id: Int): Laporan = try {
        val dto = api.ambil(id)
        simpanKeDb(dto)
        dto.keLaporan()
    } catch (e: Exception) {
        db.laporanQueries.byId(id.toLong()).executeAsOneOrNull()?.keLaporan() ?: throw e
    }

    override fun pantau(id: Int): Flow<Laporan> =
        db.laporanQueries.byId(id.toLong())
            .asFlow()
            .mapToOneOrNull(Dispatchers.Default)
            .map { it?.keLaporan() ?: error("Laporan $id tidak ditemukan") }

    override suspend fun kirim(baru: Laporan): Laporan {
        val dto = api.kirim(LaporanBaruDto(baru.judul, baru.lokasi))
        simpanKeDb(dto)
        return dto.keLaporan()
    }

    override suspend fun ubahStatus(id: Int, statusBaru: StatusLaporan): Laporan {
        val dto = api.ubahStatus(id, statusBaru.keStatusDto())
        simpanKeDb(dto)
        return dto.keLaporan()
    }

    fun ambilDraf(): Draf? = db.drafQueries.ambilDraf().executeAsOneOrNull()

    fun simpanDraf(judul: String, lokasi: String, deskripsi: String = "") {
        db.drafQueries.simpanDraf(judul, lokasi, deskripsi)
    }

    fun hapusDraf() {
        db.drafQueries.hapusDraf()
    }

    private fun simpanKeDb(dto: LaporanDto) {
        db.laporanQueries.simpan(
            id = dto.id.toLong(),
            judul = dto.judul,
            lokasi = dto.lokasi,
            status = dto.status,
            petugas = dto.petugas,
            catatan = dto.catatan,
        )
    }
}
