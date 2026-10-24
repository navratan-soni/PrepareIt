package com.navratan.prepareit.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "resources")
data class ResourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val fileType: String,
    val sourceUri: String?,
    val extractedText: String?,
    val createdAt: Long,
    val lastUsedAt: Long,
)

@Entity(
    tableName = "flashcard_decks",
    foreignKeys = [
        ForeignKey(
            entity = ResourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["resourceId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("resourceId")],
)
data class FlashcardDeckEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val createdAt: Long,
    val resourceId: Long? = null,
)

@Entity(
    tableName = "flashcards",
    foreignKeys = [
        ForeignKey(
            entity = FlashcardDeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("deckId")],
)
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deckId: Long,
    val question: String,
    val answer: String,
    val explanation: String?,
    val sourceReference: String?,
)

@Entity(
    tableName = "quizzes",
    foreignKeys = [
        ForeignKey(
            entity = ResourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["resourceId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("resourceId")],
)
data class QuizEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val createdAt: Long,
    val resourceId: Long? = null,
)

@Entity(
    tableName = "quiz_questions",
    foreignKeys = [
        ForeignKey(
            entity = QuizEntity::class,
            parentColumns = ["id"],
            childColumns = ["quizId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("quizId")],
)
data class QuizQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizId: Long,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

@Entity(
    tableName = "quiz_attempts",
    foreignKeys = [
        ForeignKey(
            entity = QuizEntity::class,
            parentColumns = ["id"],
            childColumns = ["quizId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("quizId")],
)
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quizId: Long,
    val score: Int,
    val totalQuestions: Int,
    val completedAt: Long,
)

@Entity(
    tableName = "summaries",
    foreignKeys = [
        ForeignKey(
            entity = ResourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["resourceId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("resourceId")],
)
data class SummaryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val createdAt: Long,
    val resourceId: Long? = null,
)

/** A flashcard deck plus the number of cards it holds, for list screens. */
data class DeckSummary(
    @Embedded val deck: FlashcardDeckEntity,
    val cardCount: Int,
)

/** A quiz plus its question count and best/last attempt info, for list screens. */
data class QuizSummary(
    @Embedded val quiz: QuizEntity,
    val questionCount: Int,
    val attemptCount: Int,
    val bestScore: Int?,
)

/** A quiz attempt joined with its quiz title, for the Activity feed. */
data class ActivityItem(
    val attemptId: Long,
    val quizId: Long,
    val quizTitle: String,
    val score: Int,
    val totalQuestions: Int,
    val completedAt: Long,
)

data class DeckWithCards(
    @Embedded val deck: FlashcardDeckEntity,
    @Relation(parentColumn = "id", entityColumn = "deckId")
    val cards: List<FlashcardEntity>,
)

data class QuizWithQuestions(
    @Embedded val quiz: QuizEntity,
    @Relation(parentColumn = "id", entityColumn = "quizId")
    val questions: List<QuizQuestionEntity>,
)
