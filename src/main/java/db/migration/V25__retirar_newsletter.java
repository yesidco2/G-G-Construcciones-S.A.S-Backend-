package db.migration;

import java.sql.Statement;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

public class V25__retirar_newsletter extends BaseJavaMigration {
    @Override
    public void migrate(Context context) throws Exception {
        var connection = context.getConnection();
        boolean postgres = connection.getMetaData().getDatabaseProductName().equals("PostgreSQL");
        try (Statement sql = connection.createStatement()) {
            if (postgres) {
                try (var tables = sql.executeQuery("SELECT to_regclass('gyg.suscripciones_newsletter') IS NOT NULL")) {
                    tables.next();
                    if (tables.getBoolean(1)) {
                        // Some PostgreSQL installations also have a legacy copy in gyg.
                        try (Statement legacy = connection.createStatement()) {
                            dropEmptyTable(legacy, "gyg.suscripciones_newsletter", true);
                        }
                    }
                }
            }
            dropEmptyTable(sql, "apoyo.suscripciones_newsletter", postgres);
        }
    }

    private void dropEmptyTable(Statement sql, String table, boolean postgres) throws Exception {
        if (postgres) {
            sql.execute("LOCK TABLE " + table + " IN ACCESS EXCLUSIVE MODE");
        }
        try (var rows = sql.executeQuery("SELECT 1 FROM " + table + " LIMIT 1")) {
            if (rows.next()) {
                throw new IllegalStateException("Existen suscripciones pendientes de revisar en " + table);
            }
        }
        sql.execute("DROP TABLE " + table);
    }
}
