package eu.kanade.tachiyomi.data.backup

import eu.kanade.tachiyomi.data.backup.models.BackupManga
import io.kotest.matchers.shouldBe
import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoBuf
import kotlinx.serialization.protobuf.ProtoNumber
import org.junit.jupiter.api.Test

class MihonULastReadBackupTest {
    @Test
    fun `custom last read round trips independently of upstream next update`() {
        val manga = BackupManga(1, "/manga", nextUpdate = 1700000000000, lastReadAt = 1690000000000)
        val bytes = ProtoBuf.encodeToByteArray(BackupManga.serializer(), manga)
        val restored = ProtoBuf.decodeFromByteArray(BackupManga.serializer(), bytes)

        restored.lastReadAt shouldBe manga.lastReadAt
        restored.nextUpdate shouldBe manga.nextUpdate
        restored.getMangaImpl().lastReadAt shouldBe manga.lastReadAt
    }

    @Test
    fun `upstream reader ignores fork field without changing its own fields`() {
        val manga = BackupManga(1, "/manga", nextUpdate = 1700000000000, lastReadAt = 1690000000000)
        val bytes = ProtoBuf.encodeToByteArray(BackupManga.serializer(), manga)
        val upstream = ProtoBuf.decodeFromByteArray(UpstreamFields.serializer(), bytes)

        upstream shouldBe UpstreamFields(manga.source, manga.url, manga.nextUpdate)
        val upstreamBackup = ProtoBuf.encodeToByteArray(UpstreamFields.serializer(), upstream)
        val restored = ProtoBuf.decodeFromByteArray(BackupManga.serializer(), upstreamBackup)
        restored.nextUpdate shouldBe manga.nextUpdate
        restored.lastReadAt shouldBe 0L
    }

    @Serializable
    private data class UpstreamFields(
        @ProtoNumber(1) val source: Long,
        @ProtoNumber(2) val url: String,
        @ProtoNumber(113) val nextUpdate: Long,
    )
}
