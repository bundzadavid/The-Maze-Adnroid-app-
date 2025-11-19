package sk.tuke.playme;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Score.class}, version = 2)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ScoreDao scoreDao();

    // Migračná stratégia z verzie 1 na verziu 2
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // Pridanie nového stĺpca "email" do tabuľky "Score"
            database.execSQL("ALTER TABLE Score ADD COLUMN email TEXT");
        }
    };
}