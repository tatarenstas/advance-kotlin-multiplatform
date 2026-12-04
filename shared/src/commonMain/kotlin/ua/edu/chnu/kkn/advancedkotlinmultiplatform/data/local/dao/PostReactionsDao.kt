package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostReactionsEntity

@Dao
internal interface PostReactionsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reactions: PostReactionsEntity)

    @Update
    suspend fun update(reactions: PostReactionsEntity)

    @Query("DELETE FROM post_reactions WHERE post_id = :postId")
    suspend fun deleteById(postId: Int)

    @Query("SELECT * FROM post_reactions")
    fun observeAll(): Flow<List<PostReactionsEntity>>
}
