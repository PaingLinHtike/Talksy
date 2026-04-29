# English Speaking Practice App

## Goal

Design 8 prominent Android mobile screens for an English speaking practice app built in Kotlin + Jetpack Compose. The experience should feel encouraging, modern, practical, and slightly playful without becoming childish.

Primary user goal: start a speaking practice session in as few steps as possible, then review saved practice history later.

## Product Tone

- Friendly
- Motivating
- Calm and focused
- Modern mobile learning app
- Built for repeated daily use

## Visual Direction

- Mobile-first Android UI
- Soft, clean surfaces with clear hierarchy
- Rounded corners: 12 to 16px
- Spacious layout with strong typographic rhythm
- Use subtle gradients and warm accent colors
- Avoid dark, corporate, or overly technical styling

## Suggested Design System

### Colors

- Primary: `#2F6BFF`
- Secondary: `#18B7A6`
- Accent: `#FFB84D`
- Background: `#F7F9FC`
- Surface: `#FFFFFF`
- Text Primary: `#172033`
- Text Secondary: `#667085`
- Success: `#22C55E`
- Border: `#E5EAF2`

### Typography

- Headline: bold, modern sans serif
- Body: clean readable sans serif
- Emphasis on clear section titles and large CTA buttons

### Components

- Top app bar
- Card-based option selectors
- Large pill and rounded buttons
- Step progress indicator for the practice flow
- Voice waveform placeholder on practice screen
- Timer chip
- Topic cards
- History list cards

## Navigation Structure

1. Authentication
2. Home / Dashboard
3. Participant Selection
4. Level Selection
5. Topic Selection
6. Mode Selection
7. Practice Screen
8. History Screen

## Global UX Rules

- Keep the main CTA visible above the fold
- Use one dominant action per screen
- Show progress during the practice setup flow
- Preserve selected level, participant count, and topic in the top summary area where useful
- Keep icons simple and supportive

---

## Screen 1: Authentication

### Purpose

Combined Login and Register screen as the main entry point.

### Layout

- App logo or speaking bubble illustration at top
- Welcome headline: "Practice English with confidence"
- Tab switch or segmented control: `Login` / `Register`
- Email field
- Password field
- Optional name field on register state
- Primary CTA button
- Secondary Google sign in button
- Small helper text about continuing practice history across devices

### Key UI Notes

- Use a warm, approachable hero illustration
- Keep the form card centered vertically
- Show soft background shapes behind the top illustration

### paper.design Prompt

Design an Android mobile authentication screen for an English speaking practice app. Combine login and register in one screen with a segmented toggle. Use a clean modern education app style, soft blue and teal accents, rounded input fields, a welcoming illustration at the top, large CTA button, optional Google sign in button, and a calm light background. Make it feel motivating and beginner-friendly.

---

## Screen 2: Home / Dashboard

### Purpose

Main hub after login. Should immediately encourage starting practice.

### Layout

- Personalized greeting with user name
- Small level badge and streak or recent activity summary
- Large hero card with `Start Practice`
- Two quick actions:
  - `History`
  - `Profile`
- Optional small card: `Not sure your level? Take a quick test`
- Recent practice preview list with 2 items

### Key UI Notes

- `Start Practice` should dominate the screen
- Show progress and consistency to motivate the user
- Friendly but efficient layout

### paper.design Prompt

Design an Android mobile dashboard for an English speaking practice app. Include a personalized greeting, level badge, recent activity summary, a large hero card with a Start Practice button, quick links to History and Profile, and a compact recent practice list. Use a bright, friendly educational product style with soft cards, clean spacing, and a mobile-first layout.

---

## Screen 3: Participant Selection

### Purpose

Let users choose whether practice is solo or group, from 1 to 4 participants.

### Layout

- Step header: `Step 1 of 4`
- Title: `How many people are practicing?`
- Four selectable cards:
  - 1 person
  - 2 people
  - 3 people
  - 4 people
- Each card includes icon(s) and short explanation
- Bottom sticky CTA: `Continue`

### Key UI Notes

- Use illustrated avatar groups
- Selection state should be very obvious
- Cards should be large and thumb-friendly

### paper.design Prompt

Design an Android mobile participant selection screen for a speaking practice app. Show a step indicator, a large title asking how many people are practicing, and 4 large selectable cards for 1, 2, 3, and 4 participants with friendly people icons. Include a sticky Continue button at the bottom. The style should feel clear, motivating, and easy for touch interaction.

---

## Screen 4: Level Selection

### Purpose

Let users choose English level from A1 to C2, or indicate they do not know their level.

### Layout

- Step header: `Step 2 of 4`
- Title: `Choose your English level`
- Scrollable list or grid of level cards:
  - A1 Beginner
  - A2 Elementary
  - B1 Intermediate
  - B2 Upper Intermediate
  - C1 Advanced
  - C2 Proficient
- Secondary helper card:
  - `Don't know my level?`
  - Link or CTA to BBC Learning English test
- Bottom CTA: `Continue`

### Key UI Notes

- Each level card should have a short descriptor
- Use subtle color progression from beginner to advanced
- The BBC test CTA should be visible but secondary

### paper.design Prompt

Design an Android mobile English level selection screen for a speaking app. Show levels A1 to C2 as polished cards with short descriptors, a step indicator at the top, and a secondary card for users who do not know their level that links to the BBC Learning English test. Use a clean educational app aesthetic with soft colors, strong readability, and a prominent Continue button.

---

## Screen 5: Topic Selection

### Purpose

Present 5 generated practice topics after level selection.

### Layout

- Step header: `Step 3 of 4`
- Title: `Choose a topic`
- Subtitle showing selected level and participant count
- Five topic cards, each with:
  - Topic title
  - One sentence prompt
  - Small tag such as `Daily life`, `Work`, `Travel`, `Opinion`, `Fun`
- Refresh icon/button to regenerate topics
- Bottom CTA: `Continue`

### Key UI Notes

- Topic cards should feel dynamic and fresh
- One selected topic must stand out clearly
- Regenerate action should be compact but noticeable

### paper.design Prompt

Design an Android mobile topic selection screen for a speaking practice app. Show 5 AI-generated topic cards with title, short prompt, and category tags, plus a small regenerate topics action. Include a step indicator, context summary for selected level and participant count, and a strong Continue button. The UI should feel smart, lively, and clean.

---

## Screen 6: Mode Selection

### Purpose

Choose Paragraph for solo or Conversation for group practice. This screen should communicate adaptive behavior.

### Layout

- Step header: `Step 4 of 4`
- Title: `Choose practice mode`
- If solo selected:
  - Show `Paragraph` as recommended
  - `Conversation` may appear disabled or less emphasized
- If group selected:
  - Show `Conversation` as recommended
  - `Paragraph` may be hidden or secondary depending on design interpretation
- Two rich mode cards with example previews
- Bottom CTA: `Start Practice`

### Key UI Notes

- Show recommendation badge on the best option
- Include small preview text blocks to hint at output type

### paper.design Prompt

Design an Android mobile mode selection screen for a speaking app. Present two polished option cards: Paragraph and Conversation. Show one as recommended depending on whether the user is practicing solo or in a group. Include short preview content inside each card, a step indicator, and a large Start Practice button. Make the UI feel intelligent and adaptive.

---

## Screen 7: Practice Screen

### Purpose

This is the hero screen. Users actively practice speaking here.

### Layout

- Top bar with back, topic name, and level badge
- Prominent timer set to 3 minutes
- Participant avatars if group mode
- Main content area:
  - For paragraph mode:
    - Writing or speaking prompt
    - Guidance bullets
  - For conversation mode:
    - Turn-based dialogue cards
    - Speaker labels
- Large central mic button
- Live waveform or audio visualization
- Secondary controls:
  - Pause
  - Restart
  - Save
- Optional transcript preview area

### Key UI Notes

- This screen must feel active and premium
- Timer and microphone are the visual anchors
- Use stronger contrast and more focused composition than other screens
- Show a sense of speaking in progress

### paper.design Prompt

Design the hero Android mobile practice screen for an English speaking practice app. This is the most important screen. Include a top bar with topic and level, a large 3-minute timer, participant avatars for group mode, a big central microphone button, live audio waveform, and speaking content area that can show either a paragraph prompt or a conversation flow. Add pause, restart, and save controls. Make it feel premium, active, and highly focused for real speaking practice.

---

## Screen 8: History Screen

### Purpose

Show saved practices and reinforce long-term learning value.

### Layout

- Title: `Practice History`
- Search or filter row
- Filter chips:
  - All
  - Solo
  - Group
  - A1-C2
- History cards with:
  - Topic
  - Timestamp
  - Level
  - Mode
  - Small preview excerpt
- Tap to open full saved result

### Key UI Notes

- Make list easy to scan
- Use date grouping if useful
- Show enough metadata to remind users what they practiced

### paper.design Prompt

Design an Android mobile history screen for an English speaking practice app. Show a clean list of saved practice sessions with topic, timestamp, level, mode, and a short preview. Include search or filters at the top with chips for solo, group, and level ranges. Use a polished, calm education app style that makes repeat practice feel valuable and organized.

---

## Full Multi-Screen paper.design Prompt

Design an 8-screen Android mobile app for an English speaking practice product using a clean, modern, motivating education app style. Screens: 1) combined Login/Register, 2) Home Dashboard with Start Practice hero CTA, 3) Participant Selection for 1 to 4 people, 4) Level Selection from A1 to C2 with a secondary BBC Learning English test link, 5) Topic Selection with 5 AI-generated topic cards, 6) Mode Selection between Paragraph and Conversation with adaptive recommendation, 7) hero Practice Screen with 3-minute timer, participant avatars, microphone button, waveform, and content area, 8) History Screen with saved sessions and filters. Use soft blue, teal, and warm accent colors, rounded cards, clear Android mobile patterns, strong visual hierarchy, and polished touch-friendly controls.

## Suggested Priority

If paper.design supports generation in phases, generate in this order:

1. Practice Screen
2. Home Dashboard
3. Authentication
4. Topic Selection
5. Level Selection
6. Participant Selection
7. Mode Selection
8. History Screen
