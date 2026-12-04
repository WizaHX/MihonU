package mihonu.data

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver

/** This schema has its own version; it never consumes an upstream migration number. */
internal object LastReadStorage {
    // Keep these definitions aligned with mihonuLastRead.sq (also used on fresh installs).
    const val CREATE_VALUES = """
        CREATE TABLE IF NOT EXISTS mihonu_last_read(
            source_id INTEGER NOT NULL,
            remote_url TEXT NOT NULL,
            last_read_at INTEGER NOT NULL,
            PRIMARY KEY(source_id, remote_url)
        )
    """
    const val CREATE_VERSION = """
        CREATE TABLE IF NOT EXISTS mihonu_schema(
            id INTEGER NOT NULL PRIMARY KEY CHECK(id = 1),
            version INTEGER NOT NULL
        )
    """
    const val INITIALIZE_VERSION = "INSERT OR IGNORE INTO mihonu_schema(id, version) VALUES (1, 1)"

    suspend fun initialize(driver: SqlDriver) {
        driver.execute(null, CREATE_VALUES, 0).await()
        driver.execute(null, CREATE_VERSION, 0).await()
        driver.execute(null, INITIALIZE_VERSION, 0).await()
        val version = driver.executeQuery(
            null,
            "SELECT version FROM mihonu_schema WHERE id = 1",
            { cursor ->
                cursor.next()
                QueryResult.Value(cursor.getLong(0))
            },
            0,
        ).await()
        check(version == 1L) { "Unsupported MihonU storage version: $version" }
    }
}
