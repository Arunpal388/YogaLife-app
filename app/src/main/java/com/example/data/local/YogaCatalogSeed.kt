package com.example.data.local

import com.example.R
import com.example.domain.models.DifficultyLevel
import com.example.domain.models.MeditationSession
import com.example.domain.models.PlanDay
import com.example.domain.models.PranayamaExercise
import com.example.domain.models.WellnessArticle
import com.example.domain.models.YogaAsana
import com.example.domain.models.YogaPlan
import com.example.domain.models.YogaSession

object YogaCatalogSeed {

    val yogaCategories: List<String> = listOf(
        "All",
        "Beginner Yoga",
        "Intermediate Yoga",
        "Advanced Yoga",
        "Morning Yoga",
        "Evening Yoga",
        "Flexibility Yoga",
        "Relaxation Yoga",
        "Hatha Yoga",
        "Vinyasa Yoga",
        "Ashtanga Yoga",
        "Restorative Yoga"
    )

    val dailyQuotes: List<Pair<String, String>> = listOf(
        "Yoga is the journey of the self, through the self, to the self." to "Bhagavad Gita",
        "Inhale the future, exhale the past, and rest in the stillness of now." to "YogaLife Sanctuary",
        "The body benefits from movement, and the mind benefits from stillness." to "Sakyong Mipham",
        "Breathe deeply; calm energy transforms every posture into meditation." to "Traditional Hatha Wisdom",
        "Consistency on the mat builds quiet strength off the mat." to "YogaLife Practice"
    )

    val dailyWellnessTips: List<String> = listOf(
        "Begin your morning with a glass of warm water before stepping onto your yoga mat.",
        "Keep a micro-bend in your knees during forward folds to protect your lower back and hamstrings.",
        "Practice nasal breathing during gentle yoga flows to encourage a steady, calm nervous system.",
        "Leave 2 hours after a heavy meal before deep twists or active standing sequences.",
        "End every session with at least 3 minutes of Shavasana so your body integrates the practice."
    )

    val yogaSessions: List<YogaSession> = listOf(
        YogaSession(
            id = "session_morning_sunrise",
            title = "Morning Sun Awakening",
            subtitle = "Energizing spine mobility and gentle Sun Salutations",
            category = "Morning Yoga",
            difficulty = DifficultyLevel.BEGINNER,
            durationMinutes = 15,
            focusTag = "Energy & Mobility",
            description = "Wake up stiff joints and cultivate bright morning clarity through slow cat-cow transitions, low lunges, and gentle Surya Namaskar rounds.",
            steps = listOf(
                "Begin seated in Sukhasana for 5 slow nasal breaths, lengthening through the crown.",
                "Transition to tabletop and flow through 6 rounds of Cat-Cow synced to your breath.",
                "Press back to Adho Mukha Svanasana and softly pedal your heels for 5 breaths.",
                "Step forward into Mountain Pose (Tadasana), inhale arms overhead, and fold forward gently.",
                "Complete 3 slow Beginner Sun Salutations with knee-down Cobra (Bhujangasana).",
                "Close with 2 minutes seated stillness setting a calm intention for your day."
            ),
            benefits = listOf(
                "Gently warms the spine, shoulders, and hips",
                "Encourages natural morning alertness and posture alignment",
                "Builds a steady breath-to-movement rhythm"
            ),
            precautions = listOf(
                "Place a folded blanket under knees if sensitive during lunges",
                "Move slowly if you feel lightheaded rising from forward folds"
            ),
            breathingInstructions = "Inhale to lengthen and lift; exhale to fold, ground, or twist softly.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494,
            popular = true
        ),
        YogaSession(
            id = "session_beginner_foundation",
            title = "Foundational Beginner Flow",
            subtitle = "Essential alignment for brand-new practitioners",
            category = "Beginner Yoga",
            difficulty = DifficultyLevel.BEGINNER,
            durationMinutes = 20,
            focusTag = "Alignment & Stability",
            description = "Learn fundamental standing and seated yoga shapes with unhurried cues, accessible modifications, and supportive breathing.",
            steps = listOf(
                "Ground evenly across all four corners of your feet in Tadasana.",
                "Practice Tree Pose (Vrikshasana) with toes resting gently on the ankle or calf.",
                "Open into Warrior II (Virabhadrasana II) holding 5 calm breaths per side.",
                "Lower into Child's Pose (Balasana) to soften the back and shoulders.",
                "Finish supine in Bridge Pose (Setu Bandhasana) followed by Shavasana."
            ),
            benefits = listOf(
                "Builds balance, leg stability, and body awareness",
                "Introduces classic Sanskrit posture names safely",
                "Reduces stiffness from prolonged desk sitting"
            ),
            precautions = listOf(
                "Avoid placing your foot directly against the knee joint in Tree Pose",
                "Keep shoulders relaxed away from your ears"
            ),
            breathingInstructions = "Maintain smooth 4-count nasal inhales and 4-count exhales throughout.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494,
            popular = true
        ),
        YogaSession(
            id = "session_hatha_balance",
            title = "Classic Hatha Equilibrium",
            subtitle = "Steady holds for strength, poise, and grounded calm",
            category = "Hatha Yoga",
            difficulty = DifficultyLevel.INTERMEDIATE,
            durationMinutes = 25,
            focusTag = "Strength & Stillness",
            description = "Hold classic Hatha postures for 5 to 8 mindful breaths to build endurance, structural balance, and deep mental focus.",
            steps = listOf(
                "Center in Sukhasana with 10 rounds of mindful breathing.",
                "Hold Trikonasana (Triangle Pose) for 6 breaths on each side.",
                "Step into Warrior I and Warrior II, keeping your front knee aligned over the ankle.",
                "Practice Bhujangasana (Cobra) for 3 lifted breaths to open the chest.",
                "Cool down in Vajrasana and seated forward fold before Shavasana."
            ),
            benefits = listOf(
                "Develops isometric core and lower-body strength",
                "Improves joint stability and postural endurance",
                "Encourages patience and concentration"
            ),
            precautions = listOf(
                "Engage your lower abdomen gently in backbends to protect the lumbar spine",
                "Skip deep knee flexion in Vajrasana if you experience knee discomfort"
            ),
            breathingInstructions = "Breathe steadily through the nose during holds; never clench or hold breath rigidly.",
            imageRes = R.drawable.img_pranayama_breath_1797593606192,
            popular = true
        ),
        YogaSession(
            id = "session_vinyasa_vitality",
            title = "Fluid Vinyasa Vitality",
            subtitle = "Dynamic breath-synchronized flow for stamina",
            category = "Vinyasa Yoga",
            difficulty = DifficultyLevel.INTERMEDIATE,
            durationMinutes = 30,
            focusTag = "Flow & Cardio",
            description = "Link postures smoothly on every inhale and exhale with standing balance transitions, crescent lunges, and gentle twists.",
            steps = listOf(
                "Warm wrists and shoulders in tabletop and Downward Dog.",
                "Flow through 4 smooth rounds of Sun Salutation A.",
                "Sequence Crescent Lunge to Warrior II to Reverse Warrior on both sides.",
                "Add Trikonasana and a standing wide-leg forward fold.",
                "Transition to seated twists and 4 minutes of restful Shavasana."
            ),
            benefits = listOf(
                "Elevates circulation and muscular endurance",
                "Cultivates fluid coordination between breath and movement",
                "Releases pent-up daily restlessness"
            ),
            precautions = listOf(
                "Rest in Balasana whenever your breath feels rushed",
                "Lower knees to the mat during Chaturanga transitions as needed"
            ),
            breathingInstructions = "Use gentle Ujjayi ocean breath to keep a steady, unhurried cadence.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494,
            popular = true
        ),
        YogaSession(
            id = "session_evening_unwind",
            title = "Evening Tension Release",
            subtitle = "Slow floor stretches for neck, hips, and lower back",
            category = "Evening Yoga",
            difficulty = DifficultyLevel.BEGINNER,
            durationMinutes = 15,
            focusTag = "Decompression",
            description = "Melt away workday stiffness with grounded hip openers, reclined twists, and soothing extended exhales.",
            steps = listOf(
                "Seated neck rolls and shoulder shrugs for 2 minutes.",
                "Extended Child's Pose walking fingertips gently left and right.",
                "Low runner's lunge to stretch hip flexors softly.",
                "Supine figure-four stretch and gentle knees-to-chest rock.",
                "Finish with supine spinal twist and 3 minutes in Shavasana."
            ),
            benefits = listOf(
                "Eases shoulder, neck, and lower-back tightness",
                "Transitions the mind smoothly out of work mode",
                "Prepares the body for calm evening rest"
            ),
            precautions = listOf(
                "Keep twists gentle without pulling forcefully with the hands"
            ),
            breathingInstructions = "Lengthen your exhale slightly (inhale 4 counts, exhale 6 counts) for calm release.",
            imageRes = R.drawable.img_meditation_calm_1797593606759
        ),
        YogaSession(
            id = "session_flexibility_bloom",
            title = "Full-Body Flexibility Bloom",
            subtitle = "Deep mindful lengthening for hamstrings, hips, and chest",
            category = "Flexibility Yoga",
            difficulty = DifficultyLevel.INTERMEDIATE,
            durationMinutes = 25,
            focusTag = "Mobility & Stretch",
            description = "Safely improve joint range of motion using progressive warmups, active stretching, and long supported holds.",
            steps = listOf(
                "Warm up with gentle half Sun Salutations.",
                "Hold Half Splits (Ardha Hanumanasana) 6 breaths per side.",
                "Open inner hips in Butterfly Pose (Baddha Konasana).",
                "Lengthen side body in Seated Side Bend and Trikonasana.",
                "Decompress in Reclined Bound Angle and Shavasana."
            ),
            benefits = listOf(
                "Supports supple hamstrings, calves, and hip flexors",
                "Encourages freer posture and everyday movement ease"
            ),
            precautions = listOf(
                "Stretch to mild pleasant tension only—never push into sharp pain",
                "Use a strap or towel around your foot if hamstrings feel tight"
            ),
            breathingInstructions = "Direct each slow exhale toward relaxing muscular guarding.",
            imageRes = R.drawable.img_pranayama_breath_1797593606192
        ),
        YogaSession(
            id = "session_restorative_sanctuary",
            title = "Restorative Bedtime Sanctuary",
            subtitle = "Pillow-supported stillness for deep sleep readiness",
            category = "Restorative Yoga",
            difficulty = DifficultyLevel.BEGINNER,
            durationMinutes = 20,
            focusTag = "Sleep & Recovery",
            description = "Use pillows or folded blankets to hold effortless restorative shapes that quiet racing thoughts before bedtime.",
            steps = listOf(
                "Supported Child's Pose over a pillow for 3 minutes.",
                "Legs-Up-the-Wall (Viparita Karani) for 5 minutes with soft belly breathing.",
                "Supported Reclined Butterfly with cushions under outer knees for 4 minutes.",
                "Quiet Shavasana covered with a cozy blanket for 5 minutes."
            ),
            benefits = listOf(
                "Calms evening mental chatter and muscular fatigue",
                "Supports a peaceful, screen-free bedtime wind-down ritual"
            ),
            precautions = listOf(
                "Support your head and knees with cushions so no joint feels strained"
            ),
            breathingInstructions = "Let the breath become effortless, quiet, and natural.",
            imageRes = R.drawable.img_meditation_calm_1797593606759,
            popular = true
        ),
        YogaSession(
            id = "session_relaxation_calm",
            title = "Midday Relaxation Reset",
            subtitle = "Gentle 10-minute reset to recharge calm clarity",
            category = "Relaxation Yoga",
            difficulty = DifficultyLevel.BEGINNER,
            durationMinutes = 10,
            focusTag = "Stress Relief",
            description = "A concise midday break combining gentle standing side stretches, shoulder openers, and mindful breath awareness.",
            steps = listOf(
                "Stand tall in Tadasana and reach arms overhead for gentle side bends.",
                "Interlace fingers behind back to open chest gently.",
                "Soft forward fold with bent knees letting the head hang heavy.",
                "Seat comfortably in Sukhasana for 10 slow calming breaths."
            ),
            benefits = listOf(
                "Refreshes posture between work blocks",
                "Softens eye and jaw tension quickly"
            ),
            precautions = listOf(
                "Rise slowly from the forward fold to avoid dizziness"
            ),
            breathingInstructions = "Inhale deeply into the lower ribs; sigh out softly on the first two exhales.",
            imageRes = R.drawable.img_meditation_calm_1797593606759
        ),
        YogaSession(
            id = "session_intermediate_core",
            title = "Intermediate Core & Balance",
            subtitle = "Focused stability flow for strong center and poise",
            category = "Intermediate Yoga",
            difficulty = DifficultyLevel.INTERMEDIATE,
            durationMinutes = 25,
            focusTag = "Core & Balance",
            description = "Build resilient core engagement and poised standing transitions through plank variations, Boat Pose, and Warrior III prep.",
            steps = listOf(
                "Warm core with Bird-Dog extensions in tabletop.",
                "Hold Forearm Plank for 5 breaths, resting in Sphinx Pose.",
                "Flow through High Lunge to Airplane Balance on both sides.",
                "Practice 3 gentle rounds of Boat Pose (Navasana) with bent or straight knees.",
                "Release in Bridge Pose and Shavasana."
            ),
            benefits = listOf(
                "Strengthens abdominal stabilizers and back support",
                "Enhances single-leg balance and body control"
            ),
            precautions = listOf(
                "Keep the lower back long; bend knees in Boat Pose if hip flexors grip"
            ),
            breathingInstructions = "Keep breathing steadily during core engagement; avoid tensing the jaw.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494
        ),
        YogaSession(
            id = "session_ashtanga_primary",
            title = "Ashtanga Primary Inspired",
            subtitle = "Disciplined traditional sequence with crisp breath count",
            category = "Ashtanga Yoga",
            difficulty = DifficultyLevel.ADVANCED,
            durationMinutes = 35,
            focusTag = "Discipline & Power",
            description = "A structured Ashtanga-inspired sequence linking Surya Namaskar A & B, standing postures, and seated finishing folds.",
            steps = listOf(
                "Begin with 3 rounds of Surya Namaskar A and 2 rounds of Surya Namaskar B.",
                "Flow through Trikonasana, Extended Side Angle, and Wide-Legged Fold.",
                "Transition to seated Dandasana, Paschimottanasana, and Marichyasana twist.",
                "Conclude with Bridge Pose, Padmasana or Sukhasana seated meditation, and Shavasana."
            ),
            benefits = listOf(
                "Builds stamina, internal warmth, and rhythmic mental focus",
                "Deepens familiarity with traditional Ashtanga structure"
            ),
            precautions = listOf(
                "Recommended for practitioners comfortable with intermediate flows",
                "Modify vinyasa transitions whenever wrists or shoulders fatigue"
            ),
            breathingInstructions = "Synchronize every movement with steady 5-breath drishti holds.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494
        ),
        YogaSession(
            id = "session_advanced_mastery",
            title = "Advanced Strength & Grace",
            subtitle = "Challenging balances, deep openers, and fluid transitions",
            category = "Advanced Yoga",
            difficulty = DifficultyLevel.ADVANCED,
            durationMinutes = 40,
            focusTag = "Mastery & Power",
            description = "Explore graceful balance sequences, Half Moon, Crow preparation, and deep heart-opening postures with deliberate control.",
            steps = listOf(
                "Build heat with dynamic Sun Salutations and Plank-to-Dolphin drills.",
                "Sequence Warrior II into Trikonasana and Half Moon (Ardha Chandrasana).",
                "Practice mindful Crow Pose (Bakasana) preparation with gaze forward.",
                "Open chest in Camel or Bridge variations followed by deep hip stretches.",
                "Rest 5 full minutes in Shavasana to calm the nervous system."
            ),
            benefits = listOf(
                "Refines full-body strength, proprioception, and balance",
                "Cultivates calm composure under physical challenge"
            ),
            precautions = listOf(
                "Warm wrists and shoulders thoroughly before arm-balance prep",
                "Place a cushion ahead of you when exploring balance transitions"
            ),
            breathingInstructions = "Use smooth, audible Ujjayi breathing to anchor focus during challenging holds.",
            imageRes = R.drawable.img_pranayama_breath_1797593606192
        )
    )

    val yogaAsanas: List<YogaAsana> = listOf(
        YogaAsana(
            id = "asana_tadasana",
            sanskritName = "Tadasana",
            englishName = "Mountain Pose",
            hindiName = "ताड़ासन",
            difficulty = DifficultyLevel.BEGINNER,
            recommendedDurationSeconds = 60,
            focusArea = "Posture & Grounding",
            steps = listOf(
                "Stand with feet hip-width apart or big toes touching, weight balanced evenly.",
                "Engage your thighs lightly and lengthen your tailbone toward the floor.",
                "Roll your shoulders back and down, palms facing forward or softly beside hips.",
                "Lift through the crown of your head and gaze softly straight ahead."
            ),
            benefits = listOf(
                "Establishes healthy upright spinal alignment",
                "Improves balance, body awareness, and steady focus",
                "Forms the foundation for all standing yoga poses"
            ),
            precautions = listOf(
                "Avoid locking your knees tightly; keep a micro-softness in the joints",
                "Stand with feet slightly wider if you feel unsteady"
            ),
            alignmentCue = "Stack ears over shoulders, shoulders over hips, and hips over ankles.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494
        ),
        YogaAsana(
            id = "asana_vrikshasana",
            sanskritName = "Vrikshasana",
            englishName = "Tree Pose",
            hindiName = "वृक्षासन",
            difficulty = DifficultyLevel.BEGINNER,
            recommendedDurationSeconds = 45,
            focusArea = "Balance & Focus",
            steps = listOf(
                "Start in Tadasana and shift your weight steadily onto your left foot.",
                "Place the sole of your right foot on your left ankle, calf, or upper inner thigh (never on the knee).",
                "Bring palms together at heart center in Anjali Mudra or reach arms gently skyward.",
                "Fix your gaze on a still point ahead and breathe calmly before switching sides."
            ),
            benefits = listOf(
                "Strengthens ankles, calves, and stabilizing hip muscles",
                "Improves equilibrium and quiet concentration"
            ),
            precautions = listOf(
                "Never press your foot directly into the side of the standing knee",
                "Practice near a wall for gentle fingertip support while building balance"
            ),
            alignmentCue = "Keep your standing hip drawn inward and lengthen tall through your waist.",
            imageRes = R.drawable.img_pranayama_breath_1797593606192
        ),
        YogaAsana(
            id = "asana_trikonasana",
            sanskritName = "Trikonasana",
            englishName = "Triangle Pose",
            hindiName = "त्रिकोणासन",
            difficulty = DifficultyLevel.BEGINNER,
            recommendedDurationSeconds = 45,
            focusArea = "Side Body & Legs",
            steps = listOf(
                "Step feet wide apart (about 3.5 to 4 feet) and turn your right foot out 90 degrees.",
                "Extend arms parallel to the floor with shoulders relaxed.",
                "Hinge from your right hip, reaching forward before lowering your right hand to your shin or a block.",
                "Extend your left arm straight up and gaze gently forward or upward."
            ),
            benefits = listOf(
                "Stretches hamstrings, hips, and oblique side-body muscles",
                "Opens the chest and strengthens legs and ankles"
            ),
            precautions = listOf(
                "Avoid collapsing into the lower ribs; use a block under the bottom hand",
                "Keep gaze down or forward if looking up strains your neck"
            ),
            alignmentCue = "Imagine both sides of your torso staying equally long like a triangle.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494
        ),
        YogaAsana(
            id = "asana_bhujangasana",
            sanskritName = "Bhujangasana",
            englishName = "Cobra Pose",
            hindiName = "भुजंगासन",
            difficulty = DifficultyLevel.BEGINNER,
            recommendedDurationSeconds = 30,
            focusArea = "Chest & Spine",
            steps = listOf(
                "Lie face down with legs extended and tops of feet resting softly on the mat.",
                "Place palms beneath your shoulders with elbows hugged close to your ribs.",
                "On an inhale, gently lift your chest using your upper back muscles rather than pushing hard with hands.",
                "Keep elbows softly bent, shoulders broad, and gaze slightly forward."
            ),
            benefits = listOf(
                "Opens the chest and counters rounded desk posture",
                "Gently strengthens the upper back and spinal extensors"
            ),
            precautions = listOf(
                "Keep the lift low (Baby Cobra) if you have lower-back sensitivity",
                "Avoid during pregnancy or recent abdominal discomfort"
            ),
            alignmentCue = "Draw shoulder blades gently down your back and keep your neck long.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494
        ),
        YogaAsana(
            id = "asana_balasana",
            sanskritName = "Balasana",
            englishName = "Child's Pose",
            hindiName = "बालासन",
            difficulty = DifficultyLevel.BEGINNER,
            recommendedDurationSeconds = 90,
            focusArea = "Rest & Lower Back",
            steps = listOf(
                "Kneel on your mat with big toes touching and knees together or comfortably wide.",
                "Exhale and fold your torso forward over your thighs.",
                "Rest your forehead on the mat or a folded blanket, extending arms forward or beside your legs.",
                "Soften your belly and breathe smoothly into your back ribs."
            ),
            benefits = listOf(
                "Gently stretches the lower back, hips, and ankles",
                "Provides a soothing resting pose during any yoga session"
            ),
            precautions = listOf(
                "Place a cushion between hips and heels if knees feel compressed",
                "Widen knees comfortably for extra breathing room"
            ),
            alignmentCue = "Allow your shoulders and jaw to completely soften toward the earth.",
            imageRes = R.drawable.img_meditation_calm_1797593606759
        ),
        YogaAsana(
            id = "asana_vajrasana",
            sanskritName = "Vajrasana",
            englishName = "Thunderbolt Pose",
            hindiName = "वज्रासन",
            difficulty = DifficultyLevel.BEGINNER,
            recommendedDurationSeconds = 120,
            focusArea = "Seated Posture & Calm",
            steps = listOf(
                "Kneel gently on a cushioned mat with knees close together and tops of feet flat.",
                "Lower your hips comfortably onto your heels.",
                "Rest palms lightly on your thighs and stack your spine upright.",
                "Relax your shoulders and breathe softly through the nose."
            ),
            benefits = listOf(
                "Encourages an upright seated posture for pranayama and meditation",
                "Gently stretches ankles and quadriceps"
            ),
            precautions = listOf(
                "Skip or place a rolled towel behind knees if you have knee or ankle pain",
                "Start with 1–2 minutes and build comfort gradually"
            ),
            alignmentCue = "Sit evenly across both heels with chest open and chin level.",
            imageRes = R.drawable.img_pranayama_breath_1797593606192
        ),
        YogaAsana(
            id = "asana_setu_bandhasana",
            sanskritName = "Setu Bandhasana",
            englishName = "Bridge Pose",
            hindiName = "सेतु बंधासन",
            difficulty = DifficultyLevel.BEGINNER,
            recommendedDurationSeconds = 45,
            focusArea = "Glutes, Core & Chest",
            steps = listOf(
                "Lie on your back with knees bent and feet hip-width apart beneath your knees.",
                "Rest arms alongside your body with palms facing down.",
                "Press evenly through your feet on an inhale to lift hips smoothly toward the ceiling.",
                "Keep thighs parallel and neck completely still; lower down slowly on an exhale."
            ),
            benefits = listOf(
                "Strengthens glutes, hamstrings, and back body",
                "Gently opens chest and hip flexors"
            ),
            precautions = listOf(
                "Do not turn your head side-to-side while hips are lifted",
                "Keep a gentle neutral space between chin and chest"
            ),
            alignmentCue = "Imagine gently holding a yoga block between your knees to keep legs aligned.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494
        ),
        YogaAsana(
            id = "asana_adho_mukha_svanasana",
            sanskritName = "Adho Mukha Svanasana",
            englishName = "Downward-Facing Dog",
            hindiName = "अधो मुख श्वानासन",
            difficulty = DifficultyLevel.BEGINNER,
            recommendedDurationSeconds = 45,
            focusArea = "Full-Body Stretch",
            steps = listOf(
                "Begin on hands and knees with fingers spread wide and wrists under shoulders.",
                "Tuck your toes and lift your hips up and back into an inverted V shape.",
                "Keep a generous bend in your knees if hamstrings feel tight to keep the spine long.",
                "Relax your neck so your ears align gently between your upper arms."
            ),
            benefits = listOf(
                "Lengthens spine, calves, and hamstrings simultaneously",
                "Builds shoulder and upper-body stability"
            ),
            precautions = listOf(
                "Distribute weight across fingers and knuckles to protect wrists",
                "Avoid prolonged holds if you have wrist strain or dizziness"
            ),
            alignmentCue = "Prioritize a long straight spine over pressing your heels to the floor.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494
        ),
        YogaAsana(
            id = "asana_virabhadrasana",
            sanskritName = "Virabhadrasana II",
            englishName = "Warrior II Pose",
            hindiName = "वीरभद्रासन",
            difficulty = DifficultyLevel.INTERMEDIATE,
            recommendedDurationSeconds = 45,
            focusArea = "Legs, Hips & Confidence",
            steps = listOf(
                "Step feet wide apart and turn your right foot out 90 degrees, back foot angled slightly in.",
                "Bend your right knee directly over your right ankle while pressing the outer edge of your back foot down.",
                "Extend arms cleanly at shoulder height, palms facing down.",
                "Gaze steadily past your front fingertips for 5–8 breaths, then repeat on the opposite side."
            ),
            benefits = listOf(
                "Builds leg stamina, hip mobility, and shoulder endurance",
                "Encourages grounded poise and mental determination"
            ),
            precautions = listOf(
                "Do not let the front knee collapse inward past the toes",
                "Shorten your stance if your hips or knees feel strained"
            ),
            alignmentCue = "Keep your torso centered vertically between both legs—avoid leaning forward.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494
        ),
        YogaAsana(
            id = "asana_sukhasana",
            sanskritName = "Sukhasana",
            englishName = "Easy Seated Pose",
            hindiName = "सुखासन",
            difficulty = DifficultyLevel.BEGINNER,
            recommendedDurationSeconds = 180,
            focusArea = "Meditation & Grounding",
            steps = listOf(
                "Sit comfortably on a mat or folded cushion with shins loosely crossed.",
                "Rest hands gently on your knees or thighs, palms up or down.",
                "Stack ribs over hips and lengthen smoothly through the crown of your head.",
                "Soften your eyelids and notice the natural rhythm of your breath."
            ),
            benefits = listOf(
                "Promotes relaxed upright alignment for meditation and pranayama",
                "Gently opens hips without strain"
            ),
            precautions = listOf(
                "Elevate hips on a folded blanket or block if knees sit higher than hips"
            ),
            alignmentCue = "Root through your sitting bones and let your shoulders melt down.",
            imageRes = R.drawable.img_pranayama_breath_1797593606192
        ),
        YogaAsana(
            id = "asana_padmasana",
            sanskritName = "Padmasana",
            englishName = "Lotus Pose",
            hindiName = "पद्मासन",
            difficulty = DifficultyLevel.ADVANCED,
            recommendedDurationSeconds = 120,
            focusArea = "Deep Hip Openness & Focus",
            steps = listOf(
                "Warm hips gently first; sit tall with legs extended forward.",
                "Bend your right knee, cradling the foot cleanly onto the left upper thigh near the hip crease.",
                "If knees feel completely comfortable, gently draw the left foot onto the right thigh (or stay in Half Lotus).",
                "Lengthen the spine and rest hands softly on knees in Chin Mudra."
            ),
            benefits = listOf(
                "Creates a deeply stable base for stillness and meditation",
                "Cultivates deep external hip mobility"
            ),
            precautions = listOf(
                "Never force knees into Lotus—practice Half Lotus or Sukhasana if any knee sensation appears",
                "Avoid with knee or ankle injuries"
            ),
            alignmentCue = "Rotation should originate from the hip joint, never from twisting the knee.",
            imageRes = R.drawable.img_meditation_calm_1797593606759
        ),
        YogaAsana(
            id = "asana_shavasana",
            sanskritName = "Shavasana",
            englishName = "Corpse Pose",
            hindiName = "शवासन",
            difficulty = DifficultyLevel.BEGINNER,
            recommendedDurationSeconds = 300,
            focusArea = "Total Relaxation",
            steps = listOf(
                "Lie flat on your back with legs resting slightly wider than hip-width, toes falling outward.",
                "Place arms comfortably away from your sides with palms turned gently upward.",
                "Close your eyes, unclench your jaw, and soften the space between your eyebrows.",
                "Rest effortlessly, letting your body absorb the benefits of practice."
            ),
            benefits = listOf(
                "Encourages deep physical and mental relaxation",
                "Helps settle heart rate and calm the mind after yoga"
            ),
            precautions = listOf(
                "Place a pillow or rolled blanket under knees if your lower back feels arched"
            ),
            alignmentCue = "Release every micro-effort and let the floor fully hold your weight.",
            imageRes = R.drawable.img_meditation_calm_1797593606759
        )
    )

    val meditationSessions: List<MeditationSession> = listOf(
        MeditationSession(
            id = "med_beginner_stillness",
            title = "Beginner Stillness",
            category = "Beginner Meditation",
            durationMinutes = 5,
            guideSummary = "A gentle 5-minute introduction to sitting comfortably and noticing the breath without judgment.",
            ambientToneHz = 432f,
            ambientLabel = "432 Hz Warm Singing Bowl",
            scriptCues = listOf(
                "Find a comfortable seat and allow your shoulders to drop.",
                "Notice the natural inflow and outflow of air at the tip of your nose.",
                "Whenever thoughts drift, warmly acknowledge them and return to the breath.",
                "Appreciate this quiet pause you have gifted yourself today."
            ),
            imageRes = R.drawable.img_meditation_calm_1797593606759
        ),
        MeditationSession(
            id = "med_guided_clarity",
            title = "Guided Morning Clarity",
            category = "Guided Meditation",
            durationMinutes = 10,
            guideSummary = "Cultivate calm presence, gratitude, and clear intention for the day ahead.",
            ambientToneHz = 528f,
            ambientLabel = "528 Hz Dawn Harmonic",
            scriptCues = listOf(
                "Sit tall as if gently lifted by a golden thread at the crown of your head.",
                "Take three full, unhurried breaths welcoming the morning.",
                "Picture one small quality—patience, kindness, or focus—you wish to carry today.",
                "Rest in quiet confidence knowing one calm step at a time is enough."
            ),
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494
        ),
        MeditationSession(
            id = "med_mindfulness_now",
            title = "Present-Moment Mindfulness",
            category = "Mindfulness Meditation",
            durationMinutes = 10,
            guideSummary = "Anchor awareness in subtle sounds, physical sensations, and open presence.",
            ambientToneHz = 396f,
            ambientLabel = "396 Hz Forest Drone",
            scriptCues = listOf(
                "Notice the points where your body touches the mat or chair.",
                "Listen gently to ambient sounds around you without labeling them.",
                "Sense the rise and fall of your chest like calm ocean tides.",
                "Remain open, steady, and effortlessly present."
            ),
            imageRes = R.drawable.img_meditation_calm_1797593606759
        ),
        MeditationSession(
            id = "med_breath_anchor",
            title = "Breathing Anchor",
            category = "Breathing Meditation",
            durationMinutes = 8,
            guideSummary = "Use rhythmic breath counting from one to five to settle busy mental momentum.",
            ambientToneHz = 417f,
            ambientLabel = "417 Hz Gentle Breeze",
            scriptCues = listOf(
                "Inhale softly and silently count 'one' on the exhale.",
                "Continue calmly up to five, then begin again at one.",
                "Keep every breath natural, light, and completely unforced."
            ),
            imageRes = R.drawable.img_pranayama_breath_1797593606192
        ),
        MeditationSession(
            id = "med_deep_relaxation",
            title = "Deep Calm Relaxation",
            category = "Relaxation Meditation",
            durationMinutes = 12,
            guideSummary = "Soften accumulated stress from jaw, shoulders, and mind with warm restorative imagery.",
            ambientToneHz = 285f,
            ambientLabel = "285 Hz Deep Earth Bowl",
            scriptCues = listOf(
                "Imagine warm golden sunlight softening your forehead and jaw.",
                "Let each exhale carry away hurry and muscular tension.",
                "Feel a spacious, grounded quiet spreading across your entire chest."
            ),
            imageRes = R.drawable.img_meditation_calm_1797593606759
        ),
        MeditationSession(
            id = "med_body_awareness",
            title = "Gentle Body Awareness Scan",
            category = "Body Awareness Meditation",
            durationMinutes = 15,
            guideSummary = "Sweep kind, relaxed attention slowly from toes to crown to reconnect mind and body.",
            ambientToneHz = 340f,
            ambientLabel = "340 Hz Soft Resonance",
            scriptCues = listOf(
                "Bring gentle awareness to your toes, soles of your feet, and ankles.",
                "Soften your calves, knees, and thighs into the support beneath you.",
                "Relax your abdomen, back, hands, shoulders, and facial muscles.",
                "Sense your entire body resting together as one peaceful whole."
            ),
            imageRes = R.drawable.img_meditation_calm_1797593606759
        ),
        MeditationSession(
            id = "med_sleep_sanctuary",
            title = "Moonlit Sleep Meditation",
            category = "Sleep Meditation",
            durationMinutes = 15,
            guideSummary = "Drift effortlessly toward restful sleep with soothing night chimes and slow release cues.",
            ambientToneHz = 174f,
            ambientLabel = "174 Hz Night Lullaby Hum",
            scriptCues = listOf(
                "Settle comfortably onto your bed and let your eyelids grow warm and heavy.",
                "Release every task of today—nothing else needs your attention tonight.",
                "With each slow exhale, sink softly deeper into restful quiet."
            ),
            imageRes = R.drawable.img_meditation_calm_1797593606759,
            sleepFocused = true
        )
    )

    val pranayamaExercises: List<PranayamaExercise> = listOf(
        PranayamaExercise(
            id = "prana_anulom_vilom",
            name = "Anulom Vilom",
            sanskritSubtitle = "Gentle Alternate Nostril Breathing",
            difficulty = DifficultyLevel.BEGINNER,
            safeDurationMinutes = 5,
            inhaleSeconds = 4,
            softPauseSeconds = 0,
            exhaleSeconds = 4,
            restSeconds = 1,
            description = "A balancing, beginner-friendly breathing practice alternating slowly between left and right nostrils without forceful breath retention.",
            steps = listOf(
                "Sit tall in Sukhasana or on a chair with relaxed shoulders.",
                "Gently close the right nostril with your right thumb and inhale smoothly through the left nostril (4 sec).",
                "Close the left nostril with your ring finger, release the thumb, and exhale softly through the right nostril (4 sec).",
                "Inhale smoothly through the right nostril (4 sec), switch gently, and exhale through the left nostril (4 sec)."
            ),
            benefits = listOf(
                "Promotes calm focus and balanced mental clarity",
                "Encourages slow, even nasal breathing"
            ),
            precautions = listOf(
                "Do not hold the breath or force airflow; keep the breath completely comfortable",
                "Pause and breathe naturally if you feel lightheaded or if nasal passages are congested"
            ),
            imageRes = R.drawable.img_pranayama_breath_1797593606192
        ),
        PranayamaExercise(
            id = "prana_bhramari",
            name = "Bhramari Pranayama",
            sanskritSubtitle = "Soothing Humming Bee Breath",
            difficulty = DifficultyLevel.BEGINNER,
            safeDurationMinutes = 4,
            inhaleSeconds = 4,
            softPauseSeconds = 0,
            exhaleSeconds = 6,
            restSeconds = 2,
            description = "Pair a gentle nasal inhale with a soft, resonant humming sound on the exhale to calm busy thoughts and soothe tension.",
            steps = listOf(
                "Sit comfortably with eyes gently closed and jaw relaxed.",
                "Inhale slowly and comfortably through your nose (4 sec).",
                "Keep lips lightly closed and exhale with a soft, steady 'mmmm' hum like a distant bee (6 sec).",
                "Rest for a quiet beat before beginning the next round."
            ),
            benefits = listOf(
                "Quickly quiets mental chatter and nervous restlessness",
                "Naturally lengthens the exhale in an effortless way"
            ),
            precautions = listOf(
                "Keep the hum gentle—never strain your throat or ears",
                "Avoid pressing hard on ear cartilage; resting hands in your lap works wonderfully too"
            ),
            imageRes = R.drawable.img_pranayama_breath_1797593606192
        ),
        PranayamaExercise(
            id = "prana_ujjayi",
            name = "Ujjayi Breath",
            sanskritSubtitle = "Calm Ocean-Sounding Breath",
            difficulty = DifficultyLevel.INTERMEDIATE,
            safeDurationMinutes = 5,
            inhaleSeconds = 4,
            softPauseSeconds = 1,
            exhaleSeconds = 5,
            restSeconds = 1,
            description = "Create a subtle, soothing whisper at the back of the throat while breathing softly through the nose.",
            steps = listOf(
                "Sit upright and take one relaxed open-mouth exhale as if fogging a mirror.",
                "Close your lips gently and recreate that same soft whisper feeling while breathing through the nose.",
                "Inhale steadily for 4 seconds, pause naturally for 1 gentle second, and exhale smoothly for 5 seconds."
            ),
            benefits = listOf(
                "Anchors awareness during yoga posture flows",
                "Encourages smooth, rhythmic pacing"
            ),
            precautions = listOf(
                "Keep the throat constriction feather-light; stop if throat feels dry or strained",
                "Never force deep breath retention"
            ),
            imageRes = R.drawable.img_pranayama_breath_1797593606192
        ),
        PranayamaExercise(
            id = "prana_diaphragmatic",
            name = "Diaphragmatic Breathing",
            sanskritSubtitle = "Relaxed Belly Breathing",
            difficulty = DifficultyLevel.BEGINNER,
            safeDurationMinutes = 5,
            inhaleSeconds = 4,
            softPauseSeconds = 0,
            exhaleSeconds = 6,
            restSeconds = 1,
            description = "Invite the diaphragm to move freely by letting the abdomen gently expand on each inhale and soften on each exhale.",
            steps = listOf(
                "Sit comfortably or lie on your back with one hand on your chest and one on your belly.",
                "Inhale softly through your nose for 4 seconds, feeling your lower hand rise gently.",
                "Exhale smoothly for 6 seconds as your belly naturally softens inward."
            ),
            benefits = listOf(
                "Releases shallow chest breathing habits",
                "Supports calm relaxation before sleep or after work"
            ),
            precautions = listOf(
                "Never push your stomach out aggressively—keep movement soft and comfortable",
                "Return to normal breathing whenever desired"
            ),
            imageRes = R.drawable.img_pranayama_breath_1797593606192
        ),
        PranayamaExercise(
            id = "prana_mindful",
            name = "Simple Mindful Breathing",
            sanskritSubtitle = "Natural Breath Awareness",
            difficulty = DifficultyLevel.BEGINNER,
            safeDurationMinutes = 5,
            inhaleSeconds = 4,
            softPauseSeconds = 0,
            exhaleSeconds = 4,
            restSeconds = 2,
            description = "A pure, accessible breathing rhythm suitable for any age and experience level—simply observe smooth, unhurried breaths.",
            steps = listOf(
                "Sit comfortably with relaxed hands and soft gaze.",
                "Follow the animated bloom to inhale effortlessly for 4 seconds.",
                "Exhale cleanly for 4 seconds and enjoy a 2-second relaxed pause."
            ),
            benefits = listOf(
                "Accessible anywhere for an immediate calm reset",
                "Builds daily mindfulness with zero physical strain"
            ),
            precautions = listOf(
                "Adjust pace freely so your breath always feels easy and natural"
            ),
            imageRes = R.drawable.img_pranayama_breath_1797593606192
        )
    )

    val yogaPlans: List<YogaPlan> = listOf(
        YogaPlan(
            id = "plan_7day_beginner",
            title = "7-Day Beginner Yoga Challenge",
            subtitle = "Build a joyful, sustainable mat habit in one week",
            totalDays = 7,
            difficulty = DifficultyLevel.BEGINNER,
            category = "Challenge",
            description = "Short 10–20 minute daily practices designed specifically for beginners, complete with a gentle restorative rest day.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494,
            days = listOf(
                PlanDay(1, "Morning Sun Awakening", "session_morning_sunrise", 15),
                PlanDay(2, "Foundational Beginner Flow", "session_beginner_foundation", 20),
                PlanDay(3, "Midday Relaxation Reset", "session_relaxation_calm", 10),
                PlanDay(4, "Gentle Rest & Mindful Breath", null, 5, restDay = true),
                PlanDay(5, "Evening Tension Release", "session_evening_unwind", 15),
                PlanDay(6, "Foundational Alignment Review", "session_beginner_foundation", 20),
                PlanDay(7, "Restorative Sanctuary Celebration", "session_restorative_sanctuary", 20)
            )
        ),
        YogaPlan(
            id = "plan_21day_practice",
            title = "21-Day Yoga Practice Challenge",
            subtitle = "Transform daily consistency into effortless rhythm",
            totalDays = 21,
            difficulty = DifficultyLevel.INTERMEDIATE,
            category = "Challenge",
            description = "Three progressive weeks blending Hatha stability, Vinyasa flow, flexibility, and active recovery days.",
            imageRes = R.drawable.img_pranayama_breath_1797593606192,
            days = (1..21).map { day ->
                when {
                    day % 7 == 0 -> PlanDay(day, "Mindful Rest & Reflection", null, 5, restDay = true)
                    day % 3 == 1 -> PlanDay(day, "Day $day: Morning Sun Awakening", "session_morning_sunrise", 15)
                    day % 3 == 2 -> PlanDay(day, "Day $day: Classic Hatha Equilibrium", "session_hatha_balance", 25)
                    else -> PlanDay(day, "Day $day: Flexibility Bloom", "session_flexibility_bloom", 25)
                }
            }
        ),
        YogaPlan(
            id = "plan_30day_consistency",
            title = "30-Day Yoga Consistency Challenge",
            subtitle = "A complete month of strength, calm, and mindful habit",
            totalDays = 30,
            difficulty = DifficultyLevel.INTERMEDIATE,
            category = "Challenge",
            description = "Commit to 30 intentional days balancing energizing flows, deep mobility, and scheduled restorative recovery.",
            imageRes = R.drawable.img_meditation_calm_1797593606759,
            days = (1..30).map { day ->
                when {
                    day % 7 == 0 -> PlanDay(day, "Restorative Recovery Day", "session_restorative_sanctuary", 15, restDay = true)
                    day % 4 == 1 -> PlanDay(day, "Day $day: Vinyasa Vitality", "session_vinyasa_vitality", 25)
                    day % 4 == 2 -> PlanDay(day, "Day $day: Core & Balance", "session_intermediate_core", 25)
                    day % 4 == 3 -> PlanDay(day, "Day $day: Flexibility Bloom", "session_flexibility_bloom", 20)
                    else -> PlanDay(day, "Day $day: Evening Tension Release", "session_evening_unwind", 15)
                }
            }
        ),
        YogaPlan(
            id = "plan_morning_yoga",
            title = "Morning Yoga Plan",
            subtitle = "7 bright sunrise routines for clarity and posture",
            totalDays = 7,
            difficulty = DifficultyLevel.BEGINNER,
            category = "Daily Plan",
            description = "Start each morning energized and unhurried with concise 15-minute spinal awakening flows.",
            imageRes = R.drawable.img_hero_morning_yoga_1797593607494,
            days = (1..7).map { day ->
                if (day == 6) PlanDay(day, "Slow Breath & Stretch Rest", null, 10, restDay = true)
                else PlanDay(day, "Morning Day $day Flow", "session_morning_sunrise", 15)
            }
        ),
        YogaPlan(
            id = "plan_evening_relax",
            title = "Evening Relaxation Plan",
            subtitle = "7 soothing bedtime sequences for deep calm",
            totalDays = 7,
            difficulty = DifficultyLevel.BEGINNER,
            category = "Daily Plan",
            description = "Unwind after busy evenings with floor stretches, restorative cushions, and restful breathing.",
            imageRes = R.drawable.img_meditation_calm_1797593606759,
            days = (1..7).map { day ->
                if (day % 2 == 0) PlanDay(day, "Restorative Sanctuary", "session_restorative_sanctuary", 20)
                else PlanDay(day, "Evening Tension Release", "session_evening_unwind", 15)
            }
        ),
        YogaPlan(
            id = "plan_flexibility",
            title = "Flexibility Practice Plan",
            subtitle = "14 days of mindful mobility for hips, spine & hamstrings",
            totalDays = 14,
            difficulty = DifficultyLevel.INTERMEDIATE,
            category = "Daily Plan",
            description = "Gradually open tight hips, hamstrings, and shoulders with safe, breath-led stretching.",
            imageRes = R.drawable.img_pranayama_breath_1797593606192,
            days = (1..14).map { day ->
                when {
                    day % 7 == 0 -> PlanDay(day, "Gentle Rest & Walk Day", null, 10, restDay = true)
                    day % 2 == 1 -> PlanDay(day, "Flexibility Bloom Day $day", "session_flexibility_bloom", 25)
                    else -> PlanDay(day, "Evening Unwind Mobility", "session_evening_unwind", 15)
                }
            }
        )
    )

    val wellnessArticles: List<WellnessArticle> = listOf(
        WellnessArticle(
            id = "art_balanced_plate",
            title = "Building a Balanced Mindful Plate",
            category = "Balanced Nutrition",
            readTimeMinutes = 4,
            summary = "Nourish an active yoga practice with colorful vegetables, whole grains, plant or lean proteins, and healthy fats—without restrictive dieting.",
            keyPoints = listOf(
                "Fill half your plate with vibrant seasonal vegetables and leafy greens.",
                "Include steady energy sources like oats, brown rice, quinoa, or millets.",
                "Add wholesome fats such as avocado, nuts, olive oil, or sesame seeds.",
                "Eat unhurriedly without screens to notice natural fullness cues."
            ),
            imageRes = R.drawable.img_nutrition_bowl_1797593606966
        ),
        WellnessArticle(
            id = "art_hydration_habits",
            title = "Smart Hydration Around Your Practice",
            category = "Hydration",
            readTimeMinutes = 3,
            summary = "Steady sipping throughout the day supports supple joints, concentration, and comfortable recovery.",
            keyPoints = listOf(
                "Start the day with a glass of plain or warm lemon water.",
                "Sip small amounts 30 minutes before practice rather than gulping right before poses.",
                "Enjoy water-rich foods like cucumber, oranges, and herbal teas.",
                "Keep a refillable glass bottle visible near your workspace."
            ),
            imageRes = R.drawable.img_nutrition_bowl_1797593606966
        ),
        WellnessArticle(
            id = "art_recipe_quinoa_bowl",
            title = "Warm Golden Quinoa & Avocado Bowl",
            category = "Healthy Recipe",
            readTimeMinutes = 5,
            summary = "A vibrant, satisfying post-yoga bowl packed with fiber, plant protein, and warming ginger-sesame flavor.",
            keyPoints = listOf(
                "Ready in 20 minutes with wholesome pantry staples",
                "Naturally balanced carbs, protein, and nourishing fats"
            ),
            recipeIngredients = listOf(
                "1 cup cooked quinoa or brown rice",
                "1 cup roasted sweet potato cubes",
                "2 handfuls fresh baby spinach",
                "1/2 ripe avocado, sliced",
                "1 tbsp toasted sesame seeds",
                "Dressing: 1 tbsp olive oil, juice of 1/2 lemon, pinch of turmeric & sea salt"
            ),
            recipeSteps = listOf(
                "Arrange warm cooked quinoa and fresh spinach in a wide ceramic bowl.",
                "Top with roasted sweet potato cubes and sliced avocado.",
                "Whisk olive oil, lemon juice, turmeric, and sea salt; drizzle over bowl.",
                "Finish with toasted sesame seeds and enjoy mindfully."
            ),
            imageRes = R.drawable.img_nutrition_bowl_1797593606966
        ),
        WellnessArticle(
            id = "art_recipe_golden_oats",
            title = "Spiced Cardamom & Berry Warm Oats",
            category = "Healthy Recipe",
            readTimeMinutes = 4,
            summary = "Comforting slow-release breakfast ideal 90 minutes before or shortly after morning yoga.",
            keyPoints = listOf(
                "Gentle on digestion with fragrant green cardamom",
                "Customizable with almonds, walnuts, or fresh seasonal fruit"
            ),
            recipeIngredients = listOf(
                "1/2 cup rolled oats",
                "1 cup milk or oat/almond milk",
                "1/4 tsp ground cardamom & pinch of cinnamon",
                "Fresh berries or sliced banana",
                "1 tbsp chopped almonds & drizzle of honey or maple syrup"
            ),
            recipeSteps = listOf(
                "Simmer rolled oats with milk, cardamom, and cinnamon for 5–7 minutes until creamy.",
                "Pour into a warm bowl and top with fruit, nuts, and a light drizzle of sweetness."
            ),
            imageRes = R.drawable.img_nutrition_bowl_1797593606966
        ),
        WellnessArticle(
            id = "art_sleep_ritual",
            title = "Creating a Restful Evening Wind-Down",
            category = "Sleep & Lifestyle",
            readTimeMinutes = 4,
            summary = "Simple, realistic evening habits that help your nervous system shift smoothly toward peaceful sleep.",
            keyPoints = listOf(
                "Dim bright overhead lights 45 minutes before bedtime.",
                "Pair 10 minutes of Restorative Yoga with warm caffeine-free chamomile or tulsi tea.",
                "Keep your sleep and wake times steady even on weekends.",
                "Write down tomorrow's top 3 priorities so your mind can let go."
            ),
            imageRes = R.drawable.img_meditation_calm_1797593606759
        )
    )
}
