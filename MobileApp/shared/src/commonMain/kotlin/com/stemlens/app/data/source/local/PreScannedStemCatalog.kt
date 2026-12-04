package com.stemlens.app.data.source.local

import com.stemlens.app.domain.model.EducationalContent
import com.stemlens.app.domain.model.GeminiPrebuiltVoice
import com.stemlens.app.domain.model.LearnerLevel
import com.stemlens.app.domain.model.QuizQuestion
import com.stemlens.app.domain.model.StemCategory
import com.stemlens.app.domain.model.StemComponent
import com.stemlens.app.domain.model.StemPersona
import com.stemlens.app.domain.model.StemSession
import com.stemlens.app.domain.model.VoiceAccent

data class PreScannedSubject(
    val id: String,
    val subjectName: String,
    val category: StemCategory,
    val subtitle: String,
    val bundledImageKey: String,
    val persona: StemPersona,
    val educationalContent: EducationalContent,
    val offlineQuiz: List<QuizQuestion>,
) {
    fun toSession(
        learnerLevel: LearnerLevel,
        nowMillis: Long,
    ): StemSession = StemSession(
        id = id,
        subjectName = subjectName,
        category = category,
        confidence = 1.0f,
        uncertaintyNote = null,
        originalImagePath = "$BUNDLED_IMAGE_PREFIX$bundledImageKey",
        cutoutImagePath = "$BUNDLED_IMAGE_PREFIX$bundledImageKey",
        hasSegmentationCutout = false,
        persona = persona,
        educationalContent = educationalContent,
        learnerLevel = learnerLevel,
        createdAtMillis = nowMillis,
        lastAccessedAtMillis = nowMillis,
    )

    companion object {
        const val BUNDLED_IMAGE_PREFIX = "bundled:"
    }
}

/**
 * Six curated, scientifically verified flagship STEM subjects shipped out of the box in Explore.
 * Learners can interact with their 2.5D floating stages, educational panels, components, and
 * offline quizzes immediately without needing to scan an object first.
 */
object PreScannedStemCatalog {

    val all: List<PreScannedSubject> = listOf(
        PreScannedSubject(
            id = "preset_heart",
            subjectName = "Human Heart",
            category = StemCategory.BIOLOGY,
            subtitle = "Four-chambered muscular pump driving human circulation",
            bundledImageKey = "specimen_heart",
            persona = StemPersona(
                characterName = "Cor the Human Heart",
                greeting = "[excited] Hi there! I'm Cor, your human heart! [chuckles] I beat around a hundred thousand times every single day to keep oxygen-rich blood flowing to every cell in your body. Ask me anything about my four chambers or how I keep you moving!",
                speakingStyle = "energetic, warm, caring, and enthusiastic",
                personalityTraits = listOf("energetic", "friendly", "caring", "enthusiastic"),
                voiceName = GeminiPrebuiltVoice.PUCK.voiceName,
                accentCode = VoiceAccent.GHANAIAN_ENGLISH.code,
                voicePitch = GeminiPrebuiltVoice.PUCK.fallbackPitch,
                voiceCadence = GeminiPrebuiltVoice.PUCK.fallbackCadence,
            ),
            educationalContent = EducationalContent(
                overview = "The human heart is a fist-sized, four-chambered muscular organ located slightly left of the center of the chest. It acts as a double pump that drives blood through both the lungs and the rest of the body.",
                purposeAndImportance = "Every living cell needs oxygen and nutrients to produce energy and must clear away carbon dioxide. Without the heart's continuous rhythmic pumping, tissues would run out of oxygen within minutes.",
                howItWorks = "Oxygen-poor blood enters the right atrium, moves into the right ventricle, and is pumped to the lungs to pick up oxygen. Freshly oxygenated blood returns to the left atrium, enters the thick-walled left ventricle, and is propelled through the aorta to the entire body.",
                components = listOf(
                    StemComponent(
                        name = "Right Atrium & Right Ventricle",
                        role = "Pulmonary circulation pump",
                        explanation = "Collects oxygen-poor blood returning from the body via the vena cava and pumps it through the pulmonary artery to the lungs.",
                        funFact = "The right ventricle has thinner walls than the left because the lungs are right next door.",
                    ),
                    StemComponent(
                        name = "Left Atrium & Left Ventricle",
                        role = "Systemic circulation pump",
                        explanation = "Receives oxygen-rich blood from the lungs and contracts forcefully to send blood all the way from your brain to your toes.",
                        funFact = "The left ventricle's muscular wall is roughly three times thicker than the right ventricle's.",
                    ),
                    StemComponent(
                        name = "Heart Valves",
                        role = "One-way blood flow gates",
                        explanation = "Four valves (tricuspid, pulmonary, mitral, and aortic) snap open and shut with every beat to stop blood from flowing backward.",
                        funFact = "The classic 'lub-dub' sound heard through a stethoscope is caused by these valves closing.",
                    ),
                    StemComponent(
                        name = "Aorta",
                        role = "Main arterial highway",
                        explanation = "The largest artery in the human body, carrying high-pressure oxygenated blood out of the left ventricle to branching arteries.",
                    ),
                ),
                scientificFacts = listOf(
                    "An average adult heart pumps about 5 liters of blood per minute at rest.",
                    "A specialized cluster of cells called the sinoatrial (SA) node acts as the heart's natural pacemaker.",
                    "Coronary arteries wrap around the heart's surface to supply the heart muscle itself with oxygen.",
                ),
                analogies = listOf(
                    "Think of the heart as two side-by-side water pumps: the right side runs a short loop to the lungs, while the left side powers the long loop through the whole body.",
                ),
                keyConcepts = listOf("Double Circulation", "Heart Valves", "SA Node Pacemaker", "Oxygen Transport"),
                suggestedQuestions = listOf(
                    "Why do you have four chambers instead of two?",
                    "What makes the lub-dub sound?",
                    "What happens to you when someone exercises?",
                    "How do your valves stop blood from flowing backward?",
                ),
            ),
            offlineQuiz = listOf(
                QuizQuestion(
                    id = "heart_q1",
                    question = "Which chamber has the thickest muscular wall because it pumps blood to the entire body?",
                    options = listOf("Right Atrium", "Right Ventricle", "Left Atrium", "Left Ventricle"),
                    correctOptionIndex = 3,
                    explanation = "The left ventricle must generate high pressure to push oxygenated blood through the aorta to all organs and limbs.",
                    conceptTag = "Left Ventricle",
                ),
                QuizQuestion(
                    id = "heart_q2",
                    question = "What causes the familiar 'lub-dub' heartbeat sound?",
                    options = listOf(
                        "Air rushing into the lungs",
                        "Heart valves closing to prevent backflow",
                        "Blood entering the veins",
                        "Ribs expanding during breathing",
                    ),
                    correctOptionIndex = 1,
                    explanation = "The two sounds come from the atrioventricular valves closing ('lub') followed by the semilunar valves closing ('dub').",
                    conceptTag = "Heart Valves",
                ),
                QuizQuestion(
                    id = "heart_q3",
                    question = "Where does the right ventricle send oxygen-poor blood?",
                    options = listOf("Directly to the brain", "To the lungs", "To the aorta", "To the digestive tract"),
                    correctOptionIndex = 1,
                    explanation = "The right ventricle pumps deoxygenated blood through the pulmonary artery to the lungs for gas exchange.",
                    conceptTag = "Pulmonary Loop",
                ),
                QuizQuestion(
                    id = "heart_q4",
                    question = "What is the primary role of the sinoatrial (SA) node?",
                    options = listOf(
                        "Filtering waste from blood",
                        "Initiating electrical impulses that set heart rhythm",
                        "Storing extra oxygen",
                        "Closing the aortic valve",
                    ),
                    correctOptionIndex = 1,
                    explanation = "The SA node is the heart's natural pacemaker, generating regular electrical signals that trigger coordinated contractions.",
                    conceptTag = "Pacemaker",
                ),
            ),
        ),
        PreScannedSubject(
            id = "preset_microscope",
            subjectName = "Compound Microscope",
            category = StemCategory.BIOLOGY,
            subtitle = "Dual-lens optical instrument revealing cells and microbes",
            bundledImageKey = "specimen_microscope",
            persona = StemPersona(
                characterName = "Opti the Microscope",
                greeting = "Ah, hello explorer! I'm Opti, a compound optical microscope. [whispers] Look closely... [excited] By teaming up two glass lens systems and a focused beam of light, I reveal living cells and tiny worlds invisible to the naked eye!",
                speakingStyle = "curious, intelligent, observant, and precise",
                personalityTraits = listOf("curious", "intelligent", "observant", "precise"),
                voiceName = GeminiPrebuiltVoice.KORE.voiceName,
                accentCode = VoiceAccent.BRITISH_ENGLISH.code,
                voicePitch = GeminiPrebuiltVoice.KORE.fallbackPitch,
                voiceCadence = GeminiPrebuiltVoice.KORE.fallbackCadence,
            ),
            educationalContent = EducationalContent(
                overview = "A compound light microscope uses a light source and two sets of glass lenses—the objective lens and the eyepiece (ocular) lens—to magnify tiny specimens up to 1,000 times.",
                purposeAndImportance = "Microscopes unlocked cell theory, microbiology, and modern medicine by allowing scientists and students to observe bacteria, plant cells, and tissue structures directly.",
                howItWorks = "Light passes up through the condenser and a thin specimen on the stage. The objective lens creates a magnified real image inside the body tube, and the eyepiece lens magnifies that image a second time for your eye.",
                components = listOf(
                    StemComponent(
                        name = "Eyepiece (Ocular Lens)",
                        role = "Final magnification lens (typically 10x)",
                        explanation = "The lens you look through at the top of the microscope; it magnifies the intermediate image produced by the objective lens.",
                    ),
                    StemComponent(
                        name = "Objective Lenses",
                        role = "Primary magnifying lenses (4x, 10x, 40x)",
                        explanation = "Mounted on a rotating nosepiece just above the slide. Total magnification equals eyepiece power multiplied by objective power.",
                        funFact = "A 10x eyepiece paired with a 40x objective produces 400x total magnification.",
                    ),
                    StemComponent(
                        name = "Stage & Stage Clips",
                        role = "Specimen holding platform",
                        explanation = "Supports the glass microscope slide flat over the light opening so the specimen stays centered and steady.",
                    ),
                    StemComponent(
                        name = "Coarse & Fine Focus Knobs",
                        role = "Sharp image focusing",
                        explanation = "Move the stage up or down to bring the specimen into the exact focal plane—use coarse focus on low power and fine focus on high power.",
                    ),
                ),
                scientificFacts = listOf(
                    "Total magnification is calculated as: Eyepiece Magnification × Objective Magnification.",
                    "Images seen through a compound microscope appear inverted (upside down and reversed left-to-right).",
                    "Resolution—the ability to distinguish two closely spaced points—is just as important as magnification.",
                ),
                analogies = listOf(
                    "Think of a compound microscope as a two-stage relay race for light: the objective lens runs the first magnification leg, then hands the enlarged image to the eyepiece to zoom in even further.",
                ),
                keyConcepts = listOf("Total Magnification", "Optical Resolution", "Focal Plane", "Light Transmission"),
                suggestedQuestions = listOf(
                    "How do I calculate total magnification?",
                    "Why should I never use the coarse knob on high power?",
                    "Why does the specimen look upside down?",
                    "What does the diaphragm under the stage do?",
                ),
            ),
            offlineQuiz = listOf(
                QuizQuestion(
                    id = "micro_q1",
                    question = "If you use a 10x eyepiece with a 40x objective lens, what is the total magnification?",
                    options = listOf("50x", "400x", "40x", "4,000x"),
                    correctOptionIndex = 1,
                    explanation = "Total magnification is the product of both lenses: 10 × 40 = 400x.",
                    conceptTag = "Total Magnification",
                ),
                QuizQuestion(
                    id = "micro_q2",
                    question = "Which knob should you use to sharpen the image once you switch to the 40x high-power objective?",
                    options = listOf("Coarse focus knob", "Fine focus knob", "Nosepiece ring", "Stage clip"),
                    correctOptionIndex = 1,
                    explanation = "The fine focus knob makes tiny adjustments so you don't accidentally crash the high-power lens into the glass slide.",
                    conceptTag = "Safe Focusing",
                ),
                QuizQuestion(
                    id = "micro_q3",
                    question = "Why must a specimen on a light microscope slide be very thin?",
                    options = listOf(
                        "So light can pass through it to reach the objective lens",
                        "So it weighs less on the stage",
                        "To keep the eyepiece cool",
                        "To prevent the lens from rotating",
                    ),
                    correctOptionIndex = 0,
                    explanation = "Compound light microscopes rely on transmitted light passing through the specimen from below.",
                    conceptTag = "Light Transmission",
                ),
                QuizQuestion(
                    id = "micro_q4",
                    question = "What does optical resolution measure?",
                    options = listOf(
                        "The brightness of the lamp",
                        "The ability to distinguish two very close points as separate",
                        "The physical height of the microscope",
                        "The number of lenses on the nosepiece",
                    ),
                    correctOptionIndex = 1,
                    explanation = "High resolution keeps magnified details crisp instead of turning them into a blurry enlargement.",
                    conceptTag = "Resolution",
                ),
            ),
        ),
        PreScannedSubject(
            id = "preset_circuit",
            subjectName = "Electric Battery & Circuit",
            category = StemCategory.PHYSICS,
            subtitle = "Closed electrical loop converting chemical energy into light",
            bundledImageKey = "specimen_circuit",
            persona = StemPersona(
                characterName = "Volt the Simple Circuit",
                greeting = "[excited] Hey there! I'm Volt, an electric battery and closed circuit! [chuckles] Inside my cell, chemical reactions build up an electrical push called voltage... close my switch and watch electrons race through the wires to light up the bulb!",
                speakingStyle = "confident, energetic, and practical",
                personalityTraits = listOf("confident", "energetic", "practical"),
                voiceName = GeminiPrebuiltVoice.FENRIR.voiceName,
                accentCode = VoiceAccent.NIGERIAN_ENGLISH.code,
                voicePitch = GeminiPrebuiltVoice.FENRIR.fallbackPitch,
                voiceCadence = GeminiPrebuiltVoice.FENRIR.fallbackCadence,
            ),
            educationalContent = EducationalContent(
                overview = "A simple electric circuit connects a power source (battery), conductive wires, a switch, and a load (light bulb) into a continuous closed loop so electric current can flow.",
                purposeAndImportance = "Every electronic device—from flashlights and phones to electric vehicles and power grids—relies on the exact same principles of voltage, current, and resistance.",
                howItWorks = "Chemical reactions inside the battery build up excess electrons at the negative terminal (anode). When the switch closes, electrons flow through the conductor and bulb filament toward the positive terminal (cathode), converting electrical energy into light and heat.",
                components = listOf(
                    StemComponent(
                        name = "Dry-Cell Battery",
                        role = "Electrical energy source",
                        explanation = "Converts stored chemical energy into electrical potential difference (voltage), pushing charges around the circuit.",
                    ),
                    StemComponent(
                        name = "Copper Wires",
                        role = "Low-resistance conductive path",
                        explanation = "Copper atoms have loosely bound outer electrons that move easily, carrying electric current with minimal energy loss.",
                    ),
                    StemComponent(
                        name = "Light Bulb (Load)",
                        role = "Energy converter",
                        explanation = "Uses electrical energy to produce light (and some heat) as current passes through its resistive element or LED.",
                    ),
                    StemComponent(
                        name = "Switch",
                        role = "Circuit gatekeeper",
                        explanation = "Opens or closes the conductive path; an open gap stops current everywhere in a series loop.",
                    ),
                ),
                scientificFacts = listOf(
                    "Ohm's Law relates voltage (V), current (I), and resistance (R): V = I × R.",
                    "Electric current only flows when the circuit forms an unbroken closed loop.",
                    "A short circuit bypasses the load, allowing dangerously high current to heat up wires and the battery.",
                ),
                analogies = listOf(
                    "Think of voltage as water pressure in a pipe, current as the flow rate of water, and resistance as a narrow section of the pipe that slows the flow.",
                ),
                keyConcepts = listOf("Ohm's Law", "Closed Loop", "Voltage vs. Current", "Conductors & Insulators"),
                suggestedQuestions = listOf(
                    "What is the difference between voltage and current?",
                    "Why does the bulb turn off immediately when the switch opens?",
                    "What happens if I add a second battery in series?",
                    "Why are wires made of copper coated in plastic?",
                ),
            ),
            offlineQuiz = listOf(
                QuizQuestion(
                    id = "circuit_q1",
                    question = "What must be true for electric current to flow through a simple circuit?",
                    options = listOf(
                        "The switch must be open",
                        "The circuit must form a complete, unbroken closed loop",
                        "The wires must be made of plastic",
                        "There must be no load connected",
                    ),
                    correctOptionIndex = 1,
                    explanation = "Charges need a continuous conductive path from one terminal of the battery back to the other.",
                    conceptTag = "Closed Loop",
                ),
                QuizQuestion(
                    id = "circuit_q2",
                    question = "According to Ohm's Law (V = I × R), what happens to current if resistance increases while voltage stays constant?",
                    options = listOf("Current increases", "Current decreases", "Current stays the same", "Voltage drops to zero"),
                    correctOptionIndex = 1,
                    explanation = "Because I = V / R, increasing resistance opposes charge flow and lowers the current.",
                    conceptTag = "Ohm's Law",
                ),
                QuizQuestion(
                    id = "circuit_q3",
                    question = "What energy conversion happens inside a battery powering a circuit?",
                    options = listOf(
                        "Light energy to sound energy",
                        "Chemical energy to electrical energy",
                        "Thermal energy to nuclear energy",
                        "Magnetic energy to gravitational energy",
                    ),
                    correctOptionIndex = 1,
                    explanation = "Electrochemical reactions inside the cell release energy that drives electrical current.",
                    conceptTag = "Energy Conversion",
                ),
                QuizQuestion(
                    id = "circuit_q4",
                    question = "Why is copper wire wrapped in plastic insulation?",
                    options = listOf(
                        "Plastic conducts electricity faster than copper",
                        "Plastic prevents accidental contact and short circuits",
                        "Plastic increases the battery voltage",
                        "Copper cannot carry current without plastic",
                    ),
                    correctOptionIndex = 1,
                    explanation = "Plastic is an electrical insulator that keeps current safely inside the copper conductor.",
                    conceptTag = "Insulators",
                ),
            ),
        ),
        PreScannedSubject(
            id = "preset_water_molecule",
            subjectName = "Water Molecule (H₂O)",
            category = StemCategory.CHEMISTRY,
            subtitle = "Polar covalent molecule essential to life on Earth",
            bundledImageKey = "specimen_water_molecule",
            persona = StemPersona(
                characterName = "Hydro the Water Molecule",
                greeting = "Hello friend! I'm Hydro, an H2O molecule—one oxygen atom sharing electrons with two hydrogen atoms at a 104.5-degree angle. [chuckles] That bent little shape gives me superpowers like surface tension and floating ice!",
                speakingStyle = "friendly, thoughtful, and expressive",
                personalityTraits = listOf("friendly", "thoughtful", "expressive"),
                voiceName = GeminiPrebuiltVoice.AOEDE.voiceName,
                accentCode = VoiceAccent.AMERICAN_ENGLISH.code,
                voicePitch = GeminiPrebuiltVoice.AOEDE.fallbackPitch,
                voiceCadence = GeminiPrebuiltVoice.AOEDE.fallbackCadence,
            ),
            educationalContent = EducationalContent(
                overview = "A water molecule consists of two hydrogen atoms covalently bonded to a single oxygen atom in a bent V-shape with a bond angle of approximately 104.5°.",
                purposeAndImportance = "Water's polarity makes it the 'universal solvent', enabling biochemical reactions inside cells, stabilizing Earth's climate, and allowing ice to float so aquatic life survives winter.",
                howItWorks = "Oxygen pulls shared electrons much more strongly than hydrogen (higher electronegativity). This makes the oxygen end slightly negative and the hydrogen ends slightly positive, causing neighboring water molecules to attract one another via hydrogen bonds.",
                components = listOf(
                    StemComponent(
                        name = "Oxygen Atom",
                        role = "Electronegative central atom",
                        explanation = "Has 6 valence electrons; shares two with hydrogen atoms while keeping two lone pairs that push the bonds into a bent angle.",
                    ),
                    StemComponent(
                        name = "Two Hydrogen Atoms",
                        role = "Partially positive partners",
                        explanation = "Each hydrogen shares its single electron with oxygen, leaving its proton slightly exposed with a partial positive charge (δ+).",
                    ),
                    StemComponent(
                        name = "Polar Covalent Bonds",
                        role = "Unequal electron sharing",
                        explanation = "Hold the oxygen and hydrogen atoms together inside the molecule while creating a permanent electrical dipole.",
                    ),
                    StemComponent(
                        name = "Hydrogen Bonds (Between Molecules)",
                        role = "Intermolecular attractions",
                        explanation = "Weak attractions between the positive hydrogen of one H₂O and the negative oxygen of a neighbor, giving water high boiling point and cohesion.",
                    ),
                ),
                scientificFacts = listOf(
                    "Water's bent bond angle is 104.5° due to repulsion from oxygen's two lone electron pairs.",
                    "Solid ice is about 9% less dense than liquid water because hydrogen bonds lock molecules into an open hexagonal lattice.",
                    "Water has an unusually high specific heat capacity, helping oceans regulate global temperatures.",
                ),
                analogies = listOf(
                    "Imagine each water molecule as a tiny magnet with a slightly negative oxygen 'pole' and two slightly positive hydrogen 'ears' that gently stick to neighboring molecules.",
                ),
                keyConcepts = listOf("Molecular Polarity", "Covalent Bonding", "Hydrogen Bonds", "Density of Ice"),
                suggestedQuestions = listOf(
                    "Why are you bent instead of a straight line?",
                    "Why does ice float on liquid water?",
                    "Why are you called the universal solvent?",
                    "How do hydrogen bonds create surface tension?",
                ),
            ),
            offlineQuiz = listOf(
                QuizQuestion(
                    id = "water_q1",
                    question = "Why is a water molecule (H₂O) bent at roughly 104.5° instead of being linear?",
                    options = listOf(
                        "Hydrogen atoms repel oxygen completely",
                        "Two lone pairs of electrons on oxygen push the O–H bonds together",
                        "Gravity bends the bonds downward",
                        "Water only bends when frozen",
                    ),
                    correctOptionIndex = 1,
                    explanation = "Oxygen's two unshared electron pairs occupy space and repel the bonded hydrogen pairs into a bent geometry.",
                    conceptTag = "Molecular Geometry",
                ),
                QuizQuestion(
                    id = "water_q2",
                    question = "What makes water a polar molecule?",
                    options = listOf(
                        "Oxygen pulls shared electrons more strongly than hydrogen, creating partial charges",
                        "Hydrogen steals electrons completely from oxygen",
                        "It only exists near Earth's poles",
                        "It has no electrons",
                    ),
                    correctOptionIndex = 0,
                    explanation = "Unequal electron sharing due to oxygen's higher electronegativity creates a partial negative end and partial positive ends.",
                    conceptTag = "Polarity",
                ),
                QuizQuestion(
                    id = "water_q3",
                    question = "Why does ice float on liquid water?",
                    options = listOf(
                        "Ice traps air bubbles inside every molecule",
                        "Hydrogen bonds arrange frozen water into an open crystal lattice that is less dense than liquid water",
                        "Water loses mass when it freezes",
                        "Cold oxygen atoms repel gravity",
                    ),
                    correctOptionIndex = 1,
                    explanation = "The open hexagonal lattice of ice spreads molecules farther apart than in liquid water, lowering its density.",
                    conceptTag = "Density of Ice",
                ),
                QuizQuestion(
                    id = "water_q4",
                    question = "Which attraction between neighboring water molecules gives water surface tension?",
                    options = listOf("Ionic bonds", "Hydrogen bonds", "Metallic bonds", "Nuclear forces"),
                    correctOptionIndex = 1,
                    explanation = "Hydrogen bonds pull surface water molecules together tightly, creating a cohesive 'skin' on the surface.",
                    conceptTag = "Hydrogen Bonding",
                ),
            ),
        ),
        PreScannedSubject(
            id = "preset_prism",
            subjectName = "Triangular Glass Prism",
            category = StemCategory.MATHEMATICS,
            subtitle = "3D geometric polyhedron that bends and disperses light",
            bundledImageKey = "specimen_prism",
            persona = StemPersona(
                characterName = "Prism the Triangular Prism",
                greeting = "[thoughtful] Greetings! I'm Prism—a classic three-dimensional triangular polyhedron made of optical glass. [excited] My exact angles combine geometry with physics, splitting ordinary white light into a crisp rainbow spectrum!",
                speakingStyle = "calm, articulate, and luminous",
                personalityTraits = listOf("calm", "articulate", "analytical"),
                voiceName = GeminiPrebuiltVoice.ZEPHYR.voiceName,
                accentCode = VoiceAccent.INDIAN_ENGLISH.code,
                voicePitch = GeminiPrebuiltVoice.ZEPHYR.fallbackPitch,
                voiceCadence = GeminiPrebuiltVoice.ZEPHYR.fallbackCadence,
            ),
            educationalContent = EducationalContent(
                overview = "A triangular prism is a three-dimensional polyhedron with two parallel congruent triangular bases and three rectangular lateral faces—5 faces, 9 edges, and 6 vertices in total.",
                purposeAndImportance = "Triangular prisms connect 3D solid geometry (volume, surface area, and cross-sections) with real-world optics used in spectrometers, binoculars, and cameras.",
                howItWorks = "Geometrically, its volume is Base Area × Length. Optically, when white light crosses its angled glass faces, shorter wavelengths (violet) bend more than longer wavelengths (red) according to Snell's Law, separating white light into a spectrum.",
                components = listOf(
                    StemComponent(
                        name = "Triangular Bases (2)",
                        role = "Uniform cross-section shape",
                        explanation = "Two congruent, parallel triangles at opposite ends. Slicing the prism parallel to these bases always yields the exact same triangle.",
                    ),
                    StemComponent(
                        name = "Rectangular Lateral Faces (3)",
                        role = "Refracting side surfaces",
                        explanation = "Connect corresponding edges of the two triangular bases. In optics, light enters one rectangular face and exits another.",
                    ),
                    StemComponent(
                        name = "Apex Angle",
                        role = "Angle between refracting faces",
                        explanation = "Typically 60° in an equilateral optical prism; this angle determines how strongly entering light rays are deviated.",
                    ),
                    StemComponent(
                        name = "Vertices & Edges",
                        role = "6 corners and 9 line segments",
                        explanation = "Satisfies Euler's polyhedron formula: Faces (5) + Vertices (6) − Edges (9) = 2.",
                    ),
                ),
                scientificFacts = listOf(
                    "A triangular prism always has 5 faces, 6 vertices, and 9 edges (F + V − E = 2).",
                    "Volume of any triangular prism = (½ × base × triangle height) × prism length.",
                    "Violet light bends more than red light in glass because glass has a slightly higher refractive index for shorter wavelengths.",
                ),
                analogies = listOf(
                    "Think of a triangular prism like a loaf of sliced bread shaped like a triangle: every slice has the exact same triangular cross-section.",
                ),
                keyConcepts = listOf("Euler's Formula", "Volume & Surface Area", "Refraction", "Light Dispersion"),
                suggestedQuestions = listOf(
                    "How do I calculate your volume and surface area?",
                    "Why does violet light bend more than red light?",
                    "How does Euler's formula work on your faces and edges?",
                    "Where are prisms used in everyday technology?",
                ),
            ),
            offlineQuiz = listOf(
                QuizQuestion(
                    id = "prism_q1",
                    question = "How many faces, edges, and vertices does a triangular prism have?",
                    options = listOf(
                        "4 faces, 6 edges, 4 vertices",
                        "5 faces, 9 edges, 6 vertices",
                        "6 faces, 12 edges, 8 vertices",
                        "5 faces, 8 edges, 5 vertices",
                    ),
                    correctOptionIndex = 1,
                    explanation = "It has 2 triangular bases + 3 rectangular sides = 5 faces, 9 edges, and 6 vertices (5 + 6 − 9 = 2).",
                    conceptTag = "Polyhedron Properties",
                ),
                QuizQuestion(
                    id = "prism_q2",
                    question = "What is the formula for the volume of a triangular prism?",
                    options = listOf(
                        "Base × Height × Length",
                        "(½ × Triangle Base × Triangle Height) × Length",
                        "⅓ × Base Area × Height",
                        "π × r² × Length",
                    ),
                    correctOptionIndex = 1,
                    explanation = "Volume equals the area of the triangular cross-section (½ × b × h) multiplied by the prism's length.",
                    conceptTag = "Volume Formula",
                ),
                QuizQuestion(
                    id = "prism_q3",
                    question = "Why does a glass prism separate white light into a rainbow?",
                    options = listOf(
                        "Glass paints colors onto the light",
                        "Different wavelengths of light refract (bend) by slightly different amounts",
                        "Light bounces off only one corner",
                        "White light slows down to zero speed inside glass",
                    ),
                    correctOptionIndex = 1,
                    explanation = "Dispersion occurs because shorter wavelengths (violet/blue) slow down and bend more than longer wavelengths (red).",
                    conceptTag = "Dispersion",
                ),
                QuizQuestion(
                    id = "prism_q4",
                    question = "If you slice a triangular prism straight across parallel to its base, what 2D shape do you get?",
                    options = listOf("A rectangle", "A circle", "A congruent triangle", "A pentagon"),
                    correctOptionIndex = 2,
                    explanation = "Prisms have a uniform cross-section parallel to their bases.",
                    conceptTag = "Cross-Sections",
                ),
            ),
        ),
        PreScannedSubject(
            id = "preset_gears",
            subjectName = "Planetary Gear System",
            category = StemCategory.ENGINEERING,
            subtitle = "Compact gear train delivering high torque and variable ratios",
            bundledImageKey = "specimen_gears",
            persona = StemPersona(
                characterName = "Torque the Planetary Gear Set",
                greeting = "G'day, welcome to the workshop! I'm Torque, a planetary gear system. [chuckles] My planet gears orbit a central sun gear inside an outer ring, letting machines pack huge mechanical advantage into a compact space!",
                speakingStyle = "grounded, hands-on, and witty",
                personalityTraits = listOf("grounded", "hands-on", "witty", "confident"),
                voiceName = GeminiPrebuiltVoice.CHARON.voiceName,
                accentCode = VoiceAccent.AUSTRALIAN_ENGLISH.code,
                voicePitch = GeminiPrebuiltVoice.CHARON.fallbackPitch,
                voiceCadence = GeminiPrebuiltVoice.CHARON.fallbackCadence,
            ),
            educationalContent = EducationalContent(
                overview = "A planetary (epicyclic) gear system arranges one or more outer 'planet' gears revolving around a central 'sun' gear, all enclosed within an internally toothed 'ring' gear.",
                purposeAndImportance = "Because load is shared evenly across multiple planet gears, planetary gearboxes deliver high torque and smooth power transmission in automatic car transmissions, wind turbines, e-bikes, and robotics.",
                howItWorks = "Holding one of the three elements (sun, carrier, or ring) stationary while driving another changes both the speed ratio and rotation direction. Locking any two elements together produces a direct 1:1 drive.",
                components = listOf(
                    StemComponent(
                        name = "Sun Gear",
                        role = "Central input/output gear",
                        explanation = "Sits at the exact center of the assembly and meshes simultaneously with all surrounding planet gears.",
                    ),
                    StemComponent(
                        name = "Planet Gears (3)",
                        role = "Load-sharing orbiting gears",
                        explanation = "Spin on their own axes while orbiting the sun gear, splitting mechanical forces so the gearbox stays strong and compact.",
                    ),
                    StemComponent(
                        name = "Ring Gear (Annulus)",
                        role = "Outer internal-tooth ring",
                        explanation = "Surrounds the planet gears with inward-facing teeth, keeping the gear train coaxial and balanced.",
                    ),
                    StemComponent(
                        name = "Planet Carrier",
                        role = "Connecting frame arm",
                        explanation = "Holds the shafts of the planet gears evenly spaced and transfers their orbital motion to an output shaft.",
                    ),
                ),
                scientificFacts = listOf(
                    "Gear ratio compares output torque to speed: reducing rotational speed multiplies output torque proportionally (minus friction losses).",
                    "Sharing load across three planet gears roughly triples torque capacity compared to a single-mesh spur gear pair of the same size.",
                    "Input and output shafts remain coaxial (aligned on the same centerline), saving space in compact machines.",
                ),
                analogies = listOf(
                    "Just like planets orbiting the Sun in our solar system, the planet gears spin on their own axes while revolving around the central sun gear.",
                ),
                keyConcepts = listOf("Gear Ratio", "Torque vs. Speed", "Load Sharing", "Mechanical Advantage"),
                suggestedQuestions = listOf(
                    "How do gears trade speed for torque?",
                    "Why use three planet gears instead of just one?",
                    "Where are planetary gears used in real life?",
                    "What happens if you hold the ring gear still and spin the sun gear?",
                ),
            ),
            offlineQuiz = listOf(
                QuizQuestion(
                    id = "gears_q1",
                    question = "Why can a planetary gear set handle much more torque than a single pair of spur gears of the same size?",
                    options = listOf(
                        "It has no teeth",
                        "The load is shared across multiple planet gears meshing at once",
                        "It creates extra energy out of nowhere",
                        "It only spins in one direction",
                    ),
                    correctOptionIndex = 1,
                    explanation = "Distributing force across several planet gears reduces stress on each individual tooth.",
                    conceptTag = "Load Sharing",
                ),
                QuizQuestion(
                    id = "gears_q2",
                    question = "In a gear reduction (output spins slower than input), what happens to output torque?",
                    options = listOf(
                        "Output torque decreases",
                        "Output torque increases proportionally",
                        "Output torque becomes zero",
                        "Output torque stays unchanged",
                    ),
                    correctOptionIndex = 1,
                    explanation = "Power = Torque × Angular Speed; slowing the output speed multiplies torque proportionally (minus small friction losses).",
                    conceptTag = "Torque vs. Speed",
                ),
                QuizQuestion(
                    id = "gears_q3",
                    question = "Which component holds the planet gears evenly spaced and carries their orbital rotation?",
                    options = listOf("The sun gear", "The planet carrier", "The ring teeth", "The flywheel"),
                    correctOptionIndex = 1,
                    explanation = "The planet carrier links the planet gear axles together and acts as a rotating input or output arm.",
                    conceptTag = "Planet Carrier",
                ),
                QuizQuestion(
                    id = "gears_q4",
                    question = "What is a major packaging advantage of a planetary gear train?",
                    options = listOf(
                        "Input and output shafts stay coaxial on the same centerline",
                        "It requires no lubrication",
                        "It never experiences friction",
                        "It works without a ring gear",
                    ),
                    correctOptionIndex = 0,
                    explanation = "Coaxial input and output shafts allow planetary gearboxes to fit cleanly inside transmissions, drills, and robotic joints.",
                    conceptTag = "Coaxial Design",
                ),
            ),
        ),
    )

    fun findById(id: String): PreScannedSubject? = all.firstOrNull { it.id == id }

    fun getOfflineQuiz(sessionId: String): List<QuizQuestion>? = findById(sessionId)?.offlineQuiz
}
