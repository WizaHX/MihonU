package mihonu.data

import android.content.Context
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import tachiyomi.data.Database

/** Temporary: remove this file and its call after both v0.21.2-1 installations have transitioned. */
internal object LegacyLastReadTransition {
    fun run(context: Context) {
        val file = context.getDatabasePath("tachiyomi.db")
        if (!file.exists()) return

        BundledSQLiteDriver().open(file.absolutePath).use { connection ->
            connection.execSQL("PRAGMA busy_timeout = 3000")
            connection.execSQL("PRAGMA foreign_keys = ON")
            connection.execSQL("BEGIN IMMEDIATE")
            try {
                val legacy = connection.prepare("PRAGMA table_info(manga)").use { statement ->
                    var found = false
                    while (statement.step()) {
                        if (statement.getText(1) == "user_last_read_at") found = true
                    }
                    found
                }
                if (legacy) {
                    // v0.21.2-1 already ran upstream's migration 19 as fork migration 20.
                    // Its schema differs only by this extra column; no upstream migration is skipped here.
                    check(connection.scalarLong("PRAGMA user_version") == 21L && Database.Schema.version == 20L) {
                        "Unexpected database version for the MihonU v0.21.2-1 transition"
                    }
                    connection.execSQL(LastReadStorage.CREATE_VALUES)
                    connection.execSQL(LastReadStorage.CREATE_VERSION)
                    connection.execSQL(LastReadStorage.INITIALIZE_VERSION)
                    connection.execSQL(
                        """
                        INSERT INTO mihonu_last_read(source_id, remote_url, last_read_at)
                        SELECT source_id, remote_url, user_last_read_at FROM manga WHERE 1
                        ON CONFLICT(source_id, remote_url) DO UPDATE SET
                            last_read_at = max(mihonu_last_read.last_read_at, excluded.last_read_at)
                        """.trimIndent(),
                    )
                    connection.execSQL("ALTER TABLE manga DROP COLUMN user_last_read_at")
                    connection.execSQL("PRAGMA user_version = 20")
                    connection.prepare("PRAGMA foreign_key_check").use { statement ->
                        check(!statement.step()) { "Foreign key violation during MihonU transition" }
                    }
                }
                connection.execSQL("COMMIT")
            } catch (error: Throwable) {
                connection.execSQL("ROLLBACK")
                throw error
            }
        }
    }

    private fun SQLiteConnection.scalarLong(sql: String): Long = prepare(sql).use { statement ->
        check(statement.step())
        statement.getLong(0)
    }
}
