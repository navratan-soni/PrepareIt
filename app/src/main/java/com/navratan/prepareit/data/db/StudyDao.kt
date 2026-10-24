package com.navratan.prepareit.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {

    // --- Flashcard decks ---

    @Insert
    suspend fun insertDeck(deck: FlashcardDeckEntity): Long

    @Insert
    suspend fun insertFlashcards(cards: List<FlashcardEntity>)

    @Query("SELECT * FROM flashcard_decks ORDER BY createdAt DESC")
    fun observeDecks(): Flow<List<FlashcardDeckEntity>>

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

    // --- Summaries ---

    @Insert
    suspend fun insertSummary(summary: SummaryEntity): Long

    @Query("SELECT * FROM summaries ORDER BY createdAt DESC")
    fun observeSummaries(): Flow<List<SummaryEntity>>

    @Query("SELECT * FROM summaries WHERE id = :summaryId")
    suspend fun getSummary(summaryId: Long): SummaryEntity?

    @Query("DELETE FROM summaries WHERE id = :summaryId")
    suspend fun deleteSummary(summaryId: Long)
}
