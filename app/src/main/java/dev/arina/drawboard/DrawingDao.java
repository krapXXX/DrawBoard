package dev.arina.drawboard;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Delete;
import androidx.room.Query;

import java.util.List;

@Dao
public interface DrawingDao {

    @Insert
    long insert(DrawingEntity drawing);

    @Delete
    void delete(DrawingEntity drawing);

    @Query("SELECT * FROM drawings ORDER BY createdAt DESC")
    List<DrawingEntity> getAll();

    @Query("SELECT COUNT(*) FROM drawings")
    int getCount();
}