const { onCall, HttpsError } = require("firebase-functions/v2/https");
const logger = require("firebase-functions/logger");
const admin = require("firebase-admin");
const { GoogleAuth } = require("google-auth-library");

admin.initializeApp();

const TOPIC_BANK = {
  SOLO: {
    A1: ["My family", "My room", "My favorite food", "My school day", "A nice weekend", "My best friend"],
    A2: ["A useful app", "A memorable day", "A hobby I enjoy", "How I learn English", "A good teacher", "My future plan"],
    B1: ["A difficult choice", "The value of teamwork", "Learning from failure", "A dream destination", "How I stay healthy", "A life lesson"],
    B2: ["Technology in class", "How people manage stress", "Balancing study and work", "Should exams change?", "A place worth protecting", "The best way to stay motivated"],
    C1: ["The cost of convenience", "How language shapes identity", "A cultural misunderstanding", "What builds trust", "The pressure to perform", "An unexpected turning point"],
    C2: ["The ethics of persuasive technology", "How narratives influence society", "Leadership in uncertain times", "The hidden cost of speed", "The future of public discourse", "Why some ideas last"]
  },
  GROUP: {
    A1: ["Plan a picnic", "Choose a meal together", "Talk about favorite movies", "Plan a birthday surprise", "Talk about hobbies", "Discuss daily routines"],
    A2: ["Plan a weekend trip", "Choose a class project", "Compare study habits", "Plan a fun event", "Share English tips", "Talk about dream jobs"],
    B1: ["Design a good study group", "Debate school rules", "Solve a team problem", "Choose the best city for students", "Discuss healthy habits", "Plan a budget event"],
    B2: ["Debate online learning", "Plan a community project", "Discuss work-life balance", "Compare leadership styles", "Negotiate team priorities", "Debate fairness in exams"],
    C1: ["Debate privacy versus convenience", "Analyze a social trend", "Respond to a workplace dilemma", "Discuss the risk of constant connectivity", "Plan a public campaign", "Debate the value of competition"],
    C2: ["Debate innovation versus regulation", "Negotiate a complex decision", "Evaluate media influence", "Discuss how institutions build trust", "Respond to an ethical dilemma", "Debate long-term social tradeoffs"]
  }
};

async function generateText(prompt) {
  const auth = new GoogleAuth({
    scopes: ["https://www.googleapis.com/auth/cloud-platform"]
  });
  const client = await auth.getClient();
  const projectId = await auth.getProjectId();
  const region = process.env.GEMINI_REGION || "us-central1";
  const model = process.env.GEMINI_MODEL || "gemini-2.0-flash";
  const url = `https://${region}-aiplatform.googleapis.com/v1/projects/${projectId}/locations/${region}/publishers/google/models/${model}:generateContent`;

  const response = await client.request({
    url,
    method: "POST",
    data: {
      contents: [{ role: "user", parts: [{ text: prompt }] }],
      generationConfig: {
        temperature: 0.8,
        maxOutputTokens: 700
      }
    }
  });

  const text = response.data?.candidates?.[0]?.content?.parts?.map((part) => part.text || "").join("").trim();
  if (!text) {
    throw new Error("Gemini returned an empty response.");
  }
  return text;
}

exports.generateTopics = onCall(async (request) => {
  const { level, mode, participantCount } = request.data || {};
  if (!level || !mode || !participantCount) {
    throw new HttpsError("invalid-argument", "level, mode, and participantCount are required.");
  }

  const seedTopics = (TOPIC_BANK[mode] && TOPIC_BANK[mode][level]) || [];
  const prompt = `
You are creating English speaking practice topics.
CEFR level: ${level}
Mode: ${mode}
Participants: ${participantCount}

Return exactly 5 short topic titles as a JSON array under the key "topics".
Keep the difficulty appropriate for the CEFR level.
Use these seed ideas for inspiration: ${seedTopics.join(", ")}.
Response shape:
{"topics":[{"title":"..."},{"title":"..."}]}
  `.trim();

  try {
    const text = await generateText(prompt);
    const parsed = JSON.parse(text);
    if (!Array.isArray(parsed.topics) || parsed.topics.length !== 5) {
      throw new Error("Invalid topic payload.");
    }
    return parsed;
  } catch (error) {
    logger.error("Falling back to local topic bank", error);
    const fallback = seedTopics.slice(0, 5).map((title) => ({ title }));
    return { topics: fallback };
  }
});

exports.generatePrompt = onCall(async (request) => {
  const { topic, level, format, participantCount } = request.data || {};
  if (!topic || !level || !format || !participantCount) {
    throw new HttpsError("invalid-argument", "topic, level, format, and participantCount are required.");
  }

  const prompt = `
Create content for an English speaking practice screen.
Topic: ${topic}
CEFR level: ${level}
Format: ${format}
Participants: ${participantCount}

If the format is PARAGRAPH, write one short ready-to-read paragraph about the topic.
If the format is CONVERSATION, write a short ready-to-read conversation with labeled speakers.
Do not ask the user to record, respond, or follow instructions.
Keep it concise, supportive, and easy to read inside a mobile app.

Return JSON:
{"prompt":"..."}
  `.trim();

  const text = await generateText(prompt);
  return JSON.parse(text);
});
