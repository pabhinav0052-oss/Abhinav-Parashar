package com.example.data

data class QuizQuestion(
    val id: Int,
    val questionText: String,
    val choices: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val scoreReward: Int = 100,
    val carbonBenefitKg: Double = 15.0
)

object QuizData {
    val quizQuestions = listOf(
        QuizQuestion(
            id = 1,
            questionText = "What represents the highest source of greenhouse gas emissions globally?",
            choices = listOf(
                "Aviation and maritime shipping channels",
                "Electricity generation and thermal heating systems",
                "Agricultural operations and livestock feedlots",
                "Industrial plastic manufacturing lines"
            ),
            correctIndex = 1,
            explanation = "Electricity and heat production account for approximately 25% of global greenhouse emissions. Improving renewable energy grids is the quickest way to lower this impact."
        ),
        QuizQuestion(
            id = 2,
            questionText = "Which visual signal on a water stream suggests direct eutrophication (excessive nutrient enrichment)?",
            choices = listOf(
                "Accumulation of white dense foam at riffles",
                "Unusually clear water showing exposed rocky beds",
                "Thick, floating mats of green filamentous algae cover",
                "Increased flow speed with dark brown sediment suspension"
            ),
            correctIndex = 2,
            explanation = "A visible explosion of green algae indicates excessive runoff of nitrates or phosphates (often from farming or sewage), choking aquatic oxygen supplies."
        ),
        QuizQuestion(
            id = 3,
            questionText = "How does preservation of urban soil and 'green spacing' assist with modern rainfall patterns?",
            choices = listOf(
                "It has no measurable connection to water networks",
                "Through rapid runoff to dry up local aquifer structures",
                "By absorbing heavy storm flow and recharging municipal underground tables",
                "By neutralizing water acidity before it enters clouds"
            ),
            correctIndex = 2,
            explanation = "Absorbent soil acts as a natural buffer, trapping peak rainfall surges to slowly drain into deep springs. This prevents flash floods and fills local municipal aquifers."
        )
    )
}
