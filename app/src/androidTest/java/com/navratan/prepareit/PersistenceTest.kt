package com.navratan.prepareit

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.navratan.prepareit.data.StudyRepository
import com.navratan.prepareit.data.db.StudyDatabase
import com.navratan.prepareit.study.Flashcard
import com.navratan.prepareit.study.QuizQuestion
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Verifies that generated study material persists and reloads correctly via Room. */
@RunWith(AndroidJUnit4::class)
class PersistenceTest {

    private lateinit var db: StudyDatabase
    private lateinit var repo: StudyRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = androidx.room.Room.inMemoryDatabaseBuilder(context, StudyDatabase::class.java).build()
        repo = StudyRepository(db.studyDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun savesAndLoadsFlashcardDeck() = runBlocking {
        val cards = listOf(
            Flashcard("Q1", "A1", explanation = "E1"),
            Flashcard("Q2", "A2"),
        )
        val deckId = repo.saveDeck("My deck", cards)

        val loaded = repo.loadDeck(deckId)
        assertNotNull(loaded)
        assertEquals(2, loaded!!.size)
        assertEquals("Q1", loaded[0].question)
        assertEquals("E1", loaded[0].explanation)

        val decks = repo.observeDecks().first()
        assertEquals(1, decks.size)
        assertEquals("My deck", decks[0].title)
    }

    @Test
    fun savesAndLoadsQuizWithOptionsAndAttempts() = runBlocking {
        val questions = listOf(
            QuizQuestion("Capital of France?", listOf("Paris", "Rome", "Berlin", "Madrid"), 0, "It's Paris."),
        )
        val quizId = repo.saveQuiz("Geo quiz", questions)

        val loaded = repo.loadQuiz(quizId)
        assertNotNull(loaded)
        assertEquals(4, loaded!![0].options.size)
        assertEquals("Paris", loaded[0].correctAnswer)

        repo.saveAttempt(quizId, score = 1, totalQuestions = 1)
        val attempts = repo.observeAttempts(quizId).first()
        assertEquals(1, attempts.size)
        assertEquals(1, attempts[0].score)
    }

    @Test
    fun savesAndLoadsSummary() = runBlocking {
        val id = repo.saveSummary("Bio summary", "Photosynthesis makes glucose.")
        assertTrue(repo.loadSummaryText(id)!!.contains("glucose"))
        assertEquals(1, repo.observeSummaries().first().size)
    }

    @Test
    fun deletingDeckRemovesItsCards() = runBlocking {
        val deckId = repo.saveDeck("Temp", listOf(Flashcard("Q", "A")))
        repo.deleteDeck(deckId)
        assertEquals(0, repo.observeDecks().first().size)
        assertEquals(null, repo.loadDeck(deckId))
    }
}
