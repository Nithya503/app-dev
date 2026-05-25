package com.example.data.model

object PresetIdeas {
    val list = listOf(
        AppIdea(
            title = "Aura Habit Engine",
            tagline = "Local-first habit visualizer utilizing biometrics and privacy-focused telemetry local storage.",
            description = "A gorgeous, private habit tracker that strictly keeps biometric data offline. It analyzes sleep quality, heart rate trends, and productive hours to suggest optimal custom daily routines without leaking metadata to cloud service providers.",
            category = IdeaCategory.HEALTH_WELLNESS,
            targetAudience = "Privacy-conscious professionals and students seeking screen-time and stress management.",
            complexity = "Medium",
            monetization = "Freemium: Premium offline widgets & advanced statistics charts (one-time purchase).",
            demandScore = 91,
            demandTrend = "+38% YoY, massive surging interest in on-device biometric telemetry privacy.",
            features = listOf(
                "Local biometric data ingestion (sleep, heart rate, steps) via Health Connect API.",
                "Custom Compose Canvas-drawn spiral calendar & biometric overlap dashboard.",
                "Intelligent local scheduling suggesting routines based on daily energy levels.",
                "Offline-first end-to-end encrypted backup to user's personal Google Drive/WebDAV."
            ),
            techStack = listOf("Jetpack Compose Canvas", "Health Connect API", "Room Database SQLite", "Kotlin Flow", "WorkManager")
        ),
        AppIdea(
            title = "EcoSort & Scan",
            tagline = "Computer-vision aided on-device recycling classifier and carbon lifecycle tracker.",
            description = "Instantly identify items with camera-based object classification, suggesting specific local municipal recycling instructions. Keeps a carbon credit ledger and provides localized, crowdsourced container mappings for complex recyclables.",
            category = IdeaCategory.GREEN_TECH,
            targetAudience = "Eco-conscious residents in metropolitan centers looking to navigate localized trash sorting rules.",
            complexity = "Hard",
            monetization = "Municipal partnership sponsorships & localized B-Corp grocery discount coupons.",
            demandScore = 88,
            demandTrend = "+24% YoY, highly motivated municipal and CSR funding backing green-tech utilities.",
            features = listOf(
                "On-device ML Kit image classification for sorting plastic, metal, and compostables.",
                "Interactive Google Maps displaying neighborhood-by-neighborhood hazardous recycling sites.",
                "Gamified carbon baseline metrics tracking cumulative waste detour.",
                "Crowdsourced local recycling updates with local verification layers."
            ),
            techStack = listOf("CameraX API", "ML Kit Object Detection", "Google Maps SDK", "Retrofit", "Room Cache")
        ),
        AppIdea(
            title = "ToolBind Neighborhood",
            tagline = "Hyperlocal peer-to-peer appliance, tool and skill sharing registry.",
            description = "A trusted neighborhood sharing portal. Instead of buying a power drill for a 5-minute task, map neighbors who have one available for borrow. Promotes community resilience, trust indexing, and drastic reduction of consumer excess.",
            category = IdeaCategory.LOCAL_COMMUNITY,
            targetAudience = "Suburban civic associations, apartment complexes, and urban community garden loops.",
            complexity = "Medium",
            monetization = "Small security deposit holding fee & transactional localized premium item protection insurance.",
            demandScore = 93,
            demandTrend = "+45% YoY, rapid inflation and environmental care drives a shared circular economy.",
            features = listOf(
                "Secure SMS or dynamic email verified hyperlocal community onboarding.",
                "Realtime localized registry with category matching (Tools, Garden, Electronics, Cooking).",
                "Built-in neighborhood trust score generated via borrow-return histories.",
                "Secure in-app chat for coordination & calendar scheduling of items."
            ),
            techStack = listOf("Firebase Auth / local mocking", "Room Database Store", "Coroutines Flow", "Mapbox/Google Maps", "Dynamic Calendar Views")
        ),
        AppIdea(
            title = "FlowQuest Flash",
            tagline = "Intelligent micro-learning skill booster transforming custom web documents into game-like loops.",
            description = "Drop inside any PDF, article link, or code snippet, and watch the app instantly extract a visual, game-like micro-course. Provides custom interactive quizzes, dynamic space-repetition cue cards, and audio summaries.",
            category = IdeaCategory.ED_TECH,
            targetAudience = "Fast-paced tech workers, language learners, and university exam students.",
            complexity = "Medium",
            monetization = "Subscription ($4.99/mo) for unlimited AI content parsing; free tier limit of 3 decks weekly.",
            demandScore = 95,
            demandTrend = "+55% YoY, massive shift away from long-form lectures to immediate micro-retention loops.",
            features = listOf(
                "Document ingestion supporting text extracts and PDFs parsing directly.",
                "Space-repetition scheduling algorithms based on custom modified SuperMemo-2 model.",
                "Dynamic interactive multiple-choice & flashcard decks generating system.",
                "Offline deck library caching facilitating learning during remote flights or commutes."
            ),
            techStack = listOf("Retrofit API Calls", "Android PDFRenderer", "Moshi Codegen", "Room DB for SRS tracking", "Compose Transitions")
        ),
        AppIdea(
            title = "Cent Ledger",
            tagline = "Privacy-first predictive cashflow forecaster using purely local SMS transaction hooks.",
            description = "An ultra-private finance tracker. It runs purely on-device, parsing local bank SMS notifications to automatically categorize receipts and predict cash flows 30 days out. Never asks you to link full credentials to Plaid.",
            category = IdeaCategory.FIN_TECH,
            targetAudience = "Freelancers, gig workers, and budgeters conscious of financial telemetry security leaks.",
            complexity = "Hard",
            monetization = "Premium tier ($3 one-time) unlocks multi-currency cash flow forecasting models &CSV exports.",
            demandScore = 89,
            demandTrend = "+29% YoY, strong fatigue towards Plaid credentials link leaks and recurring SaaS fees.",
            features = listOf(
                "On-device secure transaction parsing from SMS notifications (opt-in SMS permission).",
                "Advanced cash-flow predictability charts charting monthly outlays on custom canvases.",
                "Intelligent budget caps setting smart dynamic warning indicators.",
                "Private encrypted backup to local storage or personal Nextcloud."
            ),
            techStack = listOf("SMS Receiver API", "Compose-Canvas-Charts", "Room SQLite Database", "WorkManager Background Sync")
        ),
        AppIdea(
            title = "Context Task-Flow",
            tagline = "Intelligent AI co-author and workflow automation scheduler running localized server-side.",
            description = "A powerful context-aware personal coordinator. Generates daily structured to-do targets based on ongoing chat journals with Gemini, helping developers and authors break down complex goals into daily achievable action steps.",
            category = IdeaCategory.AI_AUTOMATION,
            targetAudience = "Writers, solitary builders, and creators managing complex self-directed work queues.",
            complexity = "Medium",
            monetization = "Freemium ($2.99/mo) for dynamic cloud synchronization, free forever for single device offline-first use.",
            demandScore = 96,
            demandTrend = "+62% YoY, the ultimate apex of consumer interest lies in specialized AI assistance.",
            features = listOf(
                "Voice/text venting area: Talk through your messy goals, AI organizes them into atomic tasks.",
                "Local interactive progress backlog with drag/drop prioritization layouts.",
                "Dynamic custom prompts suggesting execution stacks based on task complexity metrics.",
                "Visual graph view showing dependencies between multi-stage project goals."
            ),
            techStack = listOf("Gemini Rest API via Retrofit", "Moshi Serializers", "Room Persistence System", "Jetpack Compose Drag-Drop APIs")
        )
    )
}
