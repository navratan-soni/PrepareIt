package com.navratan.prepareit.data

import com.navratan.prepareit.data.db.ActivityItem
import com.navratan.prepareit.data.db.DeckSummary
import com.navratan.prepareit.data.db.FlashcardDeckEntity
import com.navratan.prepareit.data.db.FlashcardEntity
import com.navratan.prepareit.data.db.QuizAttemptEntity
import com.navratan.prepareit.data.db.QuizEntity
import com.navratan.prepareit.data.db.QuizQuestionEntity
import com.navratan.prepareit.data.db.QuizSummary
import com.navratan.prepareit.data.db.ResourceEntity
import com.navratan.prepareit.data.db.StudyDao
import com.navratan.prepareit.data.db.SummaryEntity
import com.navratan.prepareit.study.Flashcard
import com.navratan.prepareit.study.QuizQuestion
import kotlinx.coroutines.flow.Flow

/** Persists and loads generated study material, mapping between domain models and Room entities. */
class StudyRepository(private val dao: StudyDao) {

    // --- Resources ---

    fun observeResources(): Flow<List<ResourceEntity>> = dao.observeResources()

    suspend fun getResource(resourceId: Long): ResourceEntity? = dao.getResource(resourceId)

    suspend fun createResource(
        name: String,
        fileType: String,
        sourceUri: String?,
        extractedText: String?,
    ): Long = dao.insertResource(
        ResourceEntity(
            name = name,
            fileType = fileType,
            sourceUri = sourceUri,
            extractedText = extractedText,
            createdAt = now(),
            lastUsedAt = now(),
        ),
    )

    suspend fun touchResource(resourceId: Long) = dao.touchResource(resourceId, now())

    suspend fun deleteResource(resourceId: Long) = dao.deleteResource(resourceId)

    fun observeDecksForResource(resourceId: Long): Flow<List<DeckSummary>> =
        dao.observeDecksForResource(resourceId)

    fun observeQuizzesForResource(resourceId: Long): Flow<List<QuizSummary>> =
        dao.observeQuizzesForResource(resourceId)

    fun observeSummariesForResource(resourceId: Long): Flow<List<SummaryEntity>> =
        dao.observeSummariesForResource(resourceId)

    fun observeActivity(): Flow<List<ActivityItem>> = dao.observeActivity()

    // --- Flashcard decks ---

    fun observeDecks(): Flow<List<FlashcardDeckEntity>> = dao.observeDecks()

    suspend fun saveDeck(title: String, cards: List<Flashcard>, resourceId: Long? = null): Long {
        val deckId = dao.insertDeck(
            FlashcardDeckEntity(title = title, createdAt = now(), resourceId = resourceId),
        )
        dao.insertFlashcards(
            cards.map {
                FlashcardEntity(
                    deckId = deckId,
                    question = it.question,
                    answer = it.answer,
                    explanation = it.explanation,
                    sourceReference = it.sourceReference,
                )
            },
        )
        return deckId
    }

    suspend fun loadDeck(deckId: Long): List<Flashcard>? =
        dao.getDeckWithCards(deckId)?.cards?.map {
            Flashcard(it.question, it.answer, it.explanation, it.sourceReference)
        }

    suspend fun deleteDeck(deckId: Long) = dao.deleteDeck(deckId)

    // --- Quizzes ---

    fun observeQuizzes(): Flow<List<QuizEntity>> = dao.observeQuizzes()

    suspend fun saveQuiz(title: String, questions: List<QuizQuestion>, resourceId: Long? = null): Long {
        val quizId = dao.insertQuiz(
            QuizEntity(title = title, createdAt = now(), resourceId = resourceId),
        )
        dao.insertQuizQuestions(
            questions.map {
                QuizQuestionEntity(
                    quizId = quizId,
                    question = it.question,
                    options = it.options,
                    correctIndex = it.correctIndex,
                    explanation = it.explanation,
                )
            },
        )
        return quizId
    }

    suspend fun loadQuiz(quizId: Long): List<QuizQuestion>? =
        dao.getQuizWithQuestions(quizId)?.questions?.map {
            QuizQuestion(it.question, it.options, it.correctIndex, it.explanation)
        }

    suspend fun saveAttempt(quizId: Long, score: Int, totalQuestions: Int) =
        dao.insertAttempt(
            QuizAttemptEntity(
                quizId = quizId,
                score = score,
                totalQuestions = totalQuestions,
                completedAt = now(),
            ),
        )

    fun observeAttempts(quizId: Long): Flow<List<QuizAttemptEntity>> = dao.observeAttempts(quizId)

    suspend fun deleteQuiz(quizId: Long) = dao.deleteQuiz(quizId)

    // --- Summaries ---

    fun observeSummaries(): Flow<List<SummaryEntity>> = dao.observeSummaries()

    suspend fun saveSummary(title: String, content: String, resourceId: Long? = null): Long =
        dao.insertSummary(
            SummaryEntity(title = title, content = content, createdAt = now(), resourceId = resourceId),
        )

    suspend fun loadSummaryText(summaryId: Long): String? = dao.getSummary(summaryId)?.content

    suspend fun deleteSummary(summaryId: Long) = dao.deleteSummary(summaryId)

    private fun now(): Long = System.currentTimeMillis()
}
