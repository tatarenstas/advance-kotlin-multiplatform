package ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostReactionsEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.PostTagEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.entity.SavedPostEntity
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.relation.SavedPostDetails
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.relation.SavedPostWithReactions
import ua.edu.chnu.kkn.advancedkotlinmultiplatform.data.local.relation.SavedPostWithTags

@Dao
internal interface SavedPostDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(post: SavedPostEntity)

    /** Reactions and tags go with it through `ON DELETE CASCADE`. */
    @Query("DELETE FROM saved_posts WHERE id = :postId")
    suspend fun deleteById(postId: Int)

    @Query("SELECT * FROM saved_posts ORDER BY saved_at DESC")
    fun observeAll(): Flow<List<SavedPostEntity>>

    @Query("SELECT id FROM saved_posts")
    fun observeSavedIds(): Flow<List<Int>>

    @Transaction
    @Query("SELECT * FROM saved_posts ORDER BY saved_at DESC")
    fun observeSavedPostWithReactions(): Flow<List<SavedPostWithReactions>>

    @Transaction
    @Query("SELECT * FROM saved_posts ORDER BY saved_at DESC")
    fun observeSavedPostWithTagsList(): Flow<List<SavedPostWithTags>>

    @Transaction
    @Query("SELECT * FROM saved_posts ORDER BY saved_at DESC")
    fun observeSavedPostDetails(): Flow<List<SavedPostDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReactions(reactions: PostReactionsEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTags(tags: List<PostTagEntity>)

    /** Writes the post and its child rows atomically. */
    @Transaction
    suspend fun savePost(
        post: SavedPostEntity,
        reactions: PostReactionsEntity,
        tags: List<PostTagEntity>,
    ) {
        insert(post)
        insertReactions(reactions)
        insertTags(tags)
    }
}
