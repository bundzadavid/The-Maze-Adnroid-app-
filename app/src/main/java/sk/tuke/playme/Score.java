package sk.tuke.playme;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Score {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String email;
    public int value;

    public Score(String email, int value) {
        this.email = email;
        this.value = value;
    }
}