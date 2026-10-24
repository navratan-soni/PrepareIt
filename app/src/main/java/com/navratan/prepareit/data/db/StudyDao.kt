package com.navratan.prepareit.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    // --- Resources ---

    @Insert
    suspend fun insertResource(resource: ResourceEntity): Long

    @Query("SELECT * FROM resources ORDER BY lastUsedAt DESC")
    fun observeResources(): Flow<List<ResourceEntity>>

    @Query("SELECT * FROM resources WHERE id = :resourceId")
    suspend fun getResource(resourceId: Long): ResourceEntity?

    @Query("UPDATE resources SET lastUsedAt = :timestamp WHERE id = :resourceId")
    suspend fun touchResource(resourceId: Long, timestamp: Long)

    @Query("DELETE FROM resources WHERE id = :resourceId")
    suspend fun deleteResource(resourceId: Long)

    // --- Flashcard decks ---

    @Insert
    suspend fun insertDeck(deck: FlashcardDeckEntity): Long

    @Insert
    suspend fun insertFlashcards(cards: List<FlashcardEntity>)

    @Query("SELECT * FROM flashcard_decks ORDER BY createdAt DESC")
    fun observeDecks(): Flow<List<FlashcardDeckEntity>>

    @Query(
        """
        SELECT d.*, (SELECT COUNT(*) FROM flashcards WHERE deckId = d.id) AS cardCount
        FROM flashcard_decks d WHERE d.resourceId = :resourceId ORDER BY d.createdAt DESC
        """,
    )
    fun observeDecksForResource(resourceId: Long): Flow<List<DeckSummary>>

    @Transaction
    @Query("SELECT * FROM flashcard_decks WHERE id = :deckId")
    suspend fun getDeckWithCards(deckId: Long): DeckWithCards?

    @Query("DELETE FROM flashcard_decks WHERE id = :deckId")
    suspend fun deleteDeck(deckId: Long)

    // --- Quizzes ---

    @Insert
    suspend fun insertQuiz(quiz: QuizEntity): Long

    @Insert
    suspend fun insertQuizQuestions(questions: List<QuizQuestionEntity>)

    @Query("SELECT * FROM quizzes ORDER BY createdAt DESC")
    fun observeQuizzes(): Flow<List<QuizEntity>>

    @Query(
        """
        SELECT q.*,
            (SELECT COUNT(*) FROM quiz_questions WHERE quizId = q.id) AS questionCount,
            (SELECT COUNT(*) FROM quiz_attempts WHERE quizId = q.id) AS attemptCount,
            (SELECT MAX(score) FROM quiz_attempts WHERE quizId = q.id) AS bestScore
        FROM quizzes q WHERE q.resourceId = :resourceId ORDER BY q.createdAt DESC
        """,
    )
    fun observeQuizzesForResource(resourceId: Long): Flow<List<QuizSummary>>

    @Transaction
    @Query("SELECT * FROM quizzes WHERE id = :quizId")
    suspend fun getQuizWithQuestions(quizId: Long): QuizWithQuestions?

    @Query("DELETE FROM quizzes WHERE id = :quizId")
    suspend fun deleteQuiz(quizId: Long)

    // --- Quiz attempts ---

    @Insert
    suspend fun insertAttempt(attempt: QuizAttemptEntity)

    @Query("SELECT * FROM quiz_attempts WHERE quizId = :quizId ORDER BY completedAt DESC")
    fun observeAttempts(quizId: Long): Flow<List<QuizAttemptEntity>>

    @Query(
        """
        SELECT a.id AS attemptId, a.quizId AS quizId, q.title AS quizTitle,
            a.score AS score, a.totalQuestions AS totalQuestions, a.completedAt AS completedAt
        FROM quiz_attempts a JOIN quizzes q ON a.quizId = q.id
        ORDER BY a.completedAt DESC
        """,
    )
    fun observeActivity(): Flow<List<ActivityItem>>

    // --- Summaries ---

    @Insert
    suspend fun insertSummary(summary: SummaryEntity): Long

    @Query("SELECT * FROM summaries ORDER BY createdAt DESC")
    fun observeSummaries(): Flow<List<SummaryEntity>>

    @Query("SELECT * FROM summaries WHERE resourceId = :resourceId ORDER BY createdAt DESC")
    fun observeSummariesForResource(resourceId: Long): Flow<List<SummaryEntity>>

    @Query("SELECT * FROM summaries WHERE id = :summaryId")
    suspend fun getSummary(summaryId: Long): SummaryEntity?

    @Query("DELETE FROM summaries WHERE id = :summaryId")
    suspend fun deleteSummary(summaryId: Long)
}
