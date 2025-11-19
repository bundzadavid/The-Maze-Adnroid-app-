package sk.tuke.playme;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ScoreDao {
    @Insert
    void insert(Score score);

    @Query("SELECT * FROM Score ORDER BY value DESC")
    List<Score> getScoresSortedByValue();

    @Delete
    void delete(Score score);
}