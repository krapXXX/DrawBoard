package dev.arina.drawboard;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "drawings")
public class DrawingEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;

    public String imageUri;

    public long createdAt;

    public DrawingEntity(String name,
                         String imageUri,
                         long createdAt) {

        this.name = name;
        this.imageUri = imageUri;
        this.createdAt = createdAt;
    }
}