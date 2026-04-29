package com.plh.englishspeakingpractice.data.remote

import com.plh.englishspeakingpractice.data.model.CefrLevel
import com.plh.englishspeakingpractice.data.model.PracticeFormat
import com.plh.englishspeakingpractice.data.model.PracticeMode
import com.plh.englishspeakingpractice.data.model.TopicSuggestion

class LocalPracticeContentGenerator {
    private val soloTopics = mapOf(
        CefrLevel.A1 to listOf("My daily routine", "My family", "My favorite food", "A normal school day", "My neighborhood", "A weekend plan"),
        CefrLevel.A2 to listOf("A memorable trip", "My study habits", "A useful phone app", "A hobby I enjoy", "An important celebration", "How I learn English"),
        CefrLevel.B1 to listOf("Balancing work and study", "A challenge I overcame", "The best advice I received", "How social media affects me", "A city I want to visit", "Healthy daily habits"),
        CefrLevel.B2 to listOf("Technology in education", "Should homework be reduced?", "How travel changes people", "The pressure of modern life", "Learning from failure", "How to stay motivated"),
        CefrLevel.C1 to listOf("The cost of convenience", "How language shapes identity", "The value of slow learning", "A cultural misunderstanding", "The future of remote collaboration", "Public speaking under pressure"),
        CefrLevel.C2 to listOf("What makes an idea persuasive", "How communities preserve memory", "The ethics of AI assistants", "Leadership in uncertain times", "The hidden cost of productivity culture", "How narratives shape public opinion")
    )

    private val groupTopics = mapOf(
        CefrLevel.A1 to listOf("Plan a class picnic", "Talk about favorite foods", "Choose a movie to watch", "Plan a birthday surprise", "Discuss free-time activities", "Talk about hometowns"),
        CefrLevel.A2 to listOf("Plan a short group trip", "Choose a club activity", "Compare study routines", "Solve a simple school problem", "Share useful English tips", "Plan a weekend together"),
        CefrLevel.B1 to listOf("Design the perfect study group", "Discuss part-time jobs", "Choose the best city for students", "Plan a social event on a budget", "Debate phone use in class", "Discuss healthy routines"),
        CefrLevel.B2 to listOf("Debate online learning", "Plan a community project", "Discuss work-life balance", "Compare leadership styles", "Solve a team conflict", "Debate whether exams are fair"),
        CefrLevel.C1 to listOf("Debate the value of competition", "Discuss the risks of constant connectivity", "Plan a campaign for better public behavior", "Analyze a cultural trend", "Respond to a workplace dilemma", "Debate privacy versus convenience"),
        CefrLevel.C2 to listOf("Debate long-term social tradeoffs", "Negotiate a complex team decision", "Evaluate media influence on beliefs", "Discuss how institutions build trust", "Respond to an ethical workplace scenario", "Debate innovation versus regulation")
    )

    fun generateTopics(
        level: CefrLevel,
        mode: PracticeMode,
        participantCount: Int
    ): List<TopicSuggestion> {
        val source = if (mode == PracticeMode.SOLO) soloTopics else groupTopics
        return source.getValue(level)
            .shuffled()
            .take(5)
            .map { title ->
                TopicSuggestion(
                    title = if (mode == PracticeMode.GROUP) "$title ($participantCount people)" else title,
                    level = level,
                    mode = mode
                )
            }
    }

    fun generatePrompt(
        topic: String,
        level: CefrLevel,
        format: PracticeFormat,
        participantCount: Int
    ): String {
        return if (format == PracticeFormat.PARAGRAPH) {
            buildParagraph(topic, level)
        } else {
            buildConversation(topic, level, participantCount)
        }
    }

    private fun buildParagraph(topic: String, level: CefrLevel): String {
        val focus = when (level) {
            CefrLevel.A1 -> "Use short present-tense sentences and simple personal details."
            CefrLevel.A2 -> "Add reasons, time expressions, and one small example from real life."
            CefrLevel.B1 -> "Connect your ideas with transitions and explain causes and results."
            CefrLevel.B2 -> "Develop a clear opinion, compare two sides, and add a realistic example."
            CefrLevel.C1 -> "Build a nuanced viewpoint with reflection, contrast, and precise vocabulary."
            CefrLevel.C2 -> "Sustain a sophisticated argument with layered reasoning and polished phrasing."
        }

        val sample = when (level) {
            CefrLevel.A1 -> """
                I want to speak about $topic. This topic is important in my daily life because it connects to what I do, what I need, and what I enjoy. First, I can describe the basic situation in simple words. Then I can say how it affects me and the people around me. For example, when I think about $topic, I remember a small moment from my week that was easy but meaningful.

                I can also explain my feelings about it. Sometimes it makes life easier, and sometimes it gives me a challenge. Even when my vocabulary is simple, I can still speak clearly by using short sentences, everyday examples, and repeated key words. In this way, I can keep talking for longer and feel more confident.

                Finally, I can end by saying why $topic matters to me now and what I want to do next. This ending helps me sound complete and organized. If I pause, breathe, and continue one idea at a time, I can turn this topic into a smooth longer paragraph.
            """.trimIndent()
            CefrLevel.A2 -> """
                Today I am speaking about $topic, which is a useful subject because it appears in normal life and gives many chances to share personal experience. To begin, I can introduce the topic clearly and explain where I usually see it. After that, I can give one or two simple reasons why it matters to me.

                A stronger answer includes a short story or example. I can describe a recent situation, explain what happened, and say what I learned from it. This makes my speaking more natural because I am not only listing ideas. I am showing how the topic connects with real events, habits, and feelings.

                At the end, I can add my opinion about the future. I can say whether I want more of it, less of it, or a better version of it in my life. That final reflection makes the paragraph longer and more interesting while still staying clear and manageable.
            """.trimIndent()
            CefrLevel.B1 -> """
                When I think about $topic, I see it as more than a simple classroom subject. It connects to personal choices, daily routines, and the way people respond to different situations. A good paragraph can begin by describing the topic, continue by explaining its effect, and then move toward a personal lesson or conclusion.

                One way to make the paragraph longer is to compare past and present experience. I can explain how my view changed over time, what event influenced that change, and why I now understand the topic differently. I can also add a concrete example, because real examples make the speech sound sincere instead of memorized.

                To finish well, I should return to my main opinion and explain what action or mindset this topic encourages. That structure gives me a beginning, middle, and ending. It also helps me stay calm because I know exactly where my next idea will come from.
            """.trimIndent()
            CefrLevel.B2 -> """
                $topic is a strong speaking theme because it allows both description and evaluation. Instead of only saying what it is, I can explain why it matters, what benefits it offers, and what difficulties it can also create. This makes the paragraph sound balanced and more mature.

                A well-developed answer can include a comparison between two viewpoints. On one side, the topic may support progress, comfort, or personal growth. On the other side, it may create pressure, misunderstanding, or unexpected consequences. By exploring both sides, I show control over a wider range of language and ideas.

                I can then strengthen the paragraph with a realistic example from study, work, family life, or society. Finally, I should end with a clear position. Even if I mention multiple perspectives, the listener should understand my main opinion and the reasons that support it.
            """.trimIndent()
            CefrLevel.C1 -> """
                $topic invites a richer discussion because it can be examined through experience, values, and social impact at the same time. A compelling paragraph should move beyond description and develop a thoughtful line of reasoning. I can begin with a direct claim, then broaden it by exploring the tension or contradiction inside the topic.

                To deepen the response, I can bring in a personal or observed example and explain why it is representative rather than isolated. This helps the paragraph feel analytical without losing authenticity. I can also show contrast, for instance by explaining how the topic appears useful in one context yet problematic in another.

                The closing section should not merely repeat the opening. It should refine it. I can end by stating what the topic reveals about behavior, priorities, or communication, which gives the paragraph a more memorable and polished finish.
            """.trimIndent()
            CefrLevel.C2 -> """
                $topic lends itself to an extended response because it sits at the intersection of individual intention, public meaning, and long-term consequence. Rather than treating it as a single issue, I can frame it as a pattern that reveals how people justify choices, distribute attention, and define what they value.

                A high-level paragraph becomes stronger when each section performs a different rhetorical task. The opening establishes the claim, the middle complicates it with contrast or ambiguity, and the later section synthesizes the argument into a broader insight. This prevents the response from sounding repetitive and allows more precise, layered language to emerge naturally.

                I can also integrate a carefully chosen example, not just to illustrate the point, but to test it. If the example partly supports the argument and partly challenges it, the response becomes more intellectually persuasive. A refined conclusion should leave the listener with a sharper version of the central idea than the one that appeared at the start.
            """.trimIndent()
        }

        return """
            Paragraph Practice

            Topic: $topic
            Level: $level
            Goal: Speak for around 90 to 150 seconds with a steady flow.
            Focus: $focus

            Suggested structure:
            1. Introduce the topic and why it matters.
            2. Give a real example, experience, or comparison.
            3. End with a reflection, opinion, or future idea.

            Model paragraph:
            $sample
        """.trimIndent()
    }

    private fun buildConversation(topic: String, level: CefrLevel, participantCount: Int): String {
        val speakingGoal = when (level) {
            CefrLevel.A1 -> "Keep the language simple, ask direct questions, and answer with clear everyday ideas."
            CefrLevel.A2 -> "Use simple explanations, basic reasons, and short follow-up questions."
            CefrLevel.B1 -> "Respond with examples, reactions, and smooth transitions between speakers."
            CefrLevel.B2 -> "Add comparison, opinion, disagreement, and short negotiation."
            CefrLevel.C1 -> "Build nuance, challenge ideas politely, and extend the discussion with detail."
            CefrLevel.C2 -> "Develop a sophisticated exchange with layered viewpoints and precise clarification."
        }

        val turns = mutableListOf(
            "Person 1: Let's begin with $topic. I think it matters because it affects our choices and the way we communicate with other people.",
            "Person 2: I agree, and I also think the topic becomes more interesting when we connect it to our own experience instead of speaking only in general terms.",
            "Person 1: In my experience, people often react differently to it depending on their background, goals, and daily responsibilities.",
            "Person 2: That's true. Some people may see it as practical and helpful, while others may feel it creates pressure or confusion."
        )

        if (participantCount >= 3) {
            turns += listOf(
                "Person 3: I can see both sides. It probably depends on the situation and on how prepared someone is before facing it.",
                "Person 1: That's a good point. Preparation changes confidence, and confidence changes the quality of the conversation."
            )
        }
        if (participantCount >= 4) {
            turns += listOf(
                "Person 4: I would add that group dynamics also matter. When people listen well, the discussion becomes more balanced and useful.",
                "Person 2: Yes, and when one person dominates, the topic becomes narrower even if everyone has good ideas."
            )
        }

        turns += listOf(
            "Person 1: Maybe we should think about a real example. Can we describe one moment when this topic influenced a decision?",
            "Person 2: One example is when a person has to choose between convenience and quality. The easiest option is not always the most meaningful one.",
            if (participantCount >= 3) {
                "Person 3: I would say the same thing happens in study and work. Quick solutions can help in the short term, but they are not always the best long-term answer."
            } else {
                "Person 1: I feel the same way in study and work. Quick solutions can help in the short term, but they are not always the best long-term answer."
            },
            if (participantCount >= 4) {
                "Person 4: Another factor is communication. If people explain their reasons clearly, they can avoid misunderstanding and build better agreement."
            } else {
                "Person 2: Another factor is communication. If people explain their reasons clearly, they can avoid misunderstanding and build better agreement."
            },
            "Person 1: So would you say the best approach is balance rather than choosing only one extreme position?",
            "Person 2: Yes, balance seems important. We should look at context, timing, and the needs of the people involved.",
            if (participantCount >= 3) {
                "Person 3: I agree, although sometimes a clear decision is still necessary. Balance should not mean avoiding responsibility."
            } else {
                "Person 1: I agree, although sometimes a clear decision is still necessary. Balance should not mean avoiding responsibility."
            },
            if (participantCount >= 4) {
                "Person 4: Exactly. A good discussion helps us test ideas, but in the end we still need one practical conclusion."
            } else {
                "Person 2: Exactly. A good discussion helps us test ideas, but in the end we still need one practical conclusion."
            },
            "Person 1: Then our conclusion could be that $topic becomes more effective when people combine personal experience, open-minded discussion, and a clear final choice.",
            "Person 2: That sounds like a strong ending. It gives us a summary and also shows what we learned from the conversation."
        )

        return """
            Conversation Practice

            Topic: $topic
            Level: $level
            Participants: $participantCount
            Goal: Speak for at least 3 minutes.
            Focus: $speakingGoal

            Suggested flow:
            1. Open the topic and share first reactions.
            2. Compare different viewpoints.
            3. Add personal examples or situations.
            4. Reach one shared conclusion before ending.

            Sample 3-minute conversation:
            ${turns.joinToString("\n")}
        """.trimIndent()
    }
}
