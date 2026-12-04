package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostTagEntity

@Dao
internal interface PostTagDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(tag: PostTagEntity): Long

    @Update
    suspend fun update(tag: PostTagEntity)

    @Query("DELETE FROM post_tags WHERE id = :tagId")
    suspend fun deleteById(tagId: Long)

    @Query("SELECT * FROM post_tags ORDER BY post_id, name")
    fun observeAll(): Flow<List<PostTagEntity>>

    @Query("SELECT * FROM post_tags WHERE post_id = :postId ORDER BY name")
    fun observeByPostId(postId: Int): Flow<List<PostTagEntity>>
}
