package com.needora.app.data.model

enum class AwarenessTopic(
    val label: String,
    val shortLabel: String,
    val subtitle: String
) {
    PREPAREDNESS(
        label = "Disaster Preparedness",
        shortLabel = "Prepare",
        subtitle = "Get ready before trouble starts."
    ),
    RELIEF_PROCEDURES(
        label = "Relief Request Procedures",
        shortLabel = "Ask for Help",
        subtitle = "Post a clear request and follow its status."
    ),
    SAFETY(
        label = "Safety Information",
        shortLabel = "Stay Safe",
        subtitle = "Simple steps that protect you and others."
    ),
    RESPONSIBLE_ACTIONS(
        label = "Responsible Actions",
        shortLabel = "Do the Right Thing",
        subtitle = "Keep help fair, honest, and respectful."
    )
}

data class AwarenessSection(
    val heading: String,
    val points: List<String>
)

data class AwarenessLesson(
    val topic: AwarenessTopic,
    val intro: String,
    val sections: List<AwarenessSection>,
    val checklist: List<String>,
    val remember: String
)

object AwarenessLibrary {

    const val EMERGENCY_NUMBER_NOTE =
        "For fire, police, or ambulance in India, call 112. Call only for a real emergency."
    const val HELPER_NOTE =
        "Need help from a neighbor or volunteer? Post a clear relief request in the app."

    val quickSafetyTips: List<String> = listOf(
        "Save local emergency numbers in your phone.",
        "Keep water, medicines, and a flashlight in one bag.",
        "Charge your phone and power bank before a storm.",
        "Use the stairs, never the lift, during a fire.",
        "Move to higher ground if water rises.",
        "Check on children, elders, and neighbors when it is safe."
    )

    val lessons: List<AwarenessLesson> = listOf(
        AwarenessLesson(
            topic = AwarenessTopic.PREPAREDNESS,
            intro = "A little planning today can make a hard day much safer.",
            sections = listOf(
                AwarenessSection(
                    heading = "Make a simple family plan",
                    points = listOf(
                        "Pick one safe meeting place near your home.",
                        "Write down phone numbers for family and one contact in another city.",
                        "Agree who will check on children, elders, and pets."
                    )
                ),
                AwarenessSection(
                    heading = "Pack a go-bag",
                    points = listOf(
                        "Keep drinking water, dry food, and needed medicines.",
                        "Add a flashlight, spare batteries, a power bank, and a first-aid kit.",
                        "Store copies of ID papers and some cash in a dry pouch."
                    )
                ),
                AwarenessSection(
                    heading = "Know your area and stay informed",
                    points = listOf(
                        "Learn which places flood first and where the safe exits are.",
                        "Turn on phone alerts and listen to local news or radio.",
                        "Check your bag every three months and refresh old items."
                    )
                )
            ),
            checklist = listOf(
                "My family knows the meeting place.",
                "Emergency numbers are saved in my phone.",
                "My go-bag has water, food, and medicine.",
                "I know how to turn off gas, water, and power.",
                "I have a charged power bank ready."
            ),
            remember = "Small steps before a disaster make help faster and safer for everyone."
        ),
        AwarenessLesson(
            topic = AwarenessTopic.RELIEF_PROCEDURES,
            intro = "A clear request helps the right helper reach you sooner.",
            sections = listOf(
                AwarenessSection(
                    heading = "Write a clear request",
                    points = listOf(
                        "Use a short title that says what you need.",
                        "Give your area, street, or an easy landmark.",
                        "Say how many people need help and any time limit."
                    )
                ),
                AwarenessSection(
                    heading = "Choose the right urgency",
                    points = listOf(
                        "Urgent means immediate danger or a same-day deadline.",
                        "Today means it should be done today, but can wait a few hours.",
                        "Flexible means it can be done over the coming days."
                    )
                ),
                AwarenessSection(
                    heading = "Follow the four status steps",
                    points = listOf(
                        "Pending: your request is in and waiting for a review.",
                        "Under Review: a coordinator is checking the details.",
                        "Approved: a helper or support is being arranged.",
                        "Completed: the help is done and the request is closed."
                    )
                ),
                AwarenessSection(
                    heading = "Keep your request tidy",
                    points = listOf(
                        "Open Status History to see notes and update times.",
                        "Do not post the same need twice; update the existing one.",
                        "Confirm completion once help arrives so others can be helped."
                    )
                )
            ),
            checklist = listOf(
                "I wrote a clear title and location.",
                "I described what help is needed.",
                "I chose an honest urgency level.",
                "I checked my request status and history.",
                "I will confirm when the help is finished."
            ),
            remember = "Clear requests reach the right helper faster. Honest urgency keeps urgent cases visible."
        ),
        AwarenessLesson(
            topic = AwarenessTopic.SAFETY,
            intro = "Stay calm, move away from danger, and follow official advice.",
            sections = listOf(
                AwarenessSection(
                    heading = "During a flood",
                    points = listOf(
                        "Move to higher ground right away.",
                        "Do not walk or drive through moving water.",
                        "Boil or treat drinking water if supplies may be dirty."
                    )
                ),
                AwarenessSection(
                    heading = "During a fire",
                    points = listOf(
                        "Leave fast and stay low under smoke.",
                        "Use the stairs, not the lift.",
                        "Call for help from a safe place outside."
                    )
                ),
                AwarenessSection(
                    heading = "During an earthquake",
                    points = listOf(
                        "Drop, Cover, and Hold On under a strong table.",
                        "Stay away from windows and loose shelves.",
                        "Use the stairs after shaking stops and check for gas smells."
                    )
                ),
                AwarenessSection(
                    heading = "Storms, heat, and daily safety",
                    points = listOf(
                        "Stay indoors during heavy storms and keep away from power lines.",
                        "Drink water often and rest in shade during extreme heat.",
                        "Never touch a fallen wire or enter a damaged building."
                    )
                )
            ),
            checklist = listOf(
                "I know the nearest safe exit from my home.",
                "I know where to go for higher ground.",
                "I keep basic medicines and water close by.",
                "I never use a lift during a fire.",
                "I keep my phone charged when alerts are active."
            ),
            remember = "Your safety comes first. Help others only when it is safe for you."
        ),
        AwarenessLesson(
            topic = AwarenessTopic.RESPONSIBLE_ACTIONS,
            intro = "Relief support works best when everyone acts with care and honesty.",
            sections = listOf(
                AwarenessSection(
                    heading = "Share only true information",
                    points = listOf(
                        "Check official news before you forward a message.",
                        "Do not spread rumors, fake alerts, or misleading photos.",
                        "Report false information to a coordinator instead of sharing it."
                    )
                ),
                AwarenessSection(
                    heading = "Respect people and privacy",
                    points = listOf(
                        "Ask before taking a photo of someone in need.",
                        "Do not share another person's address or phone number.",
                        "Treat helpers, coordinators, and neighbors with respect."
                    )
                ),
                AwarenessSection(
                    heading = "Be honest and fair",
                    points = listOf(
                        "Ask only for what you truly need.",
                        "Do not mark a request Urgent just to get faster help.",
                        "Relief support is for real needs, never for resale or profit."
                    )
                ),
                AwarenessSection(
                    heading = "Close the loop",
                    points = listOf(
                        "Keep your contact details current so helpers can reach you.",
                        "Follow coordinator guidance and safety instructions.",
                        "Mark your request Completed once the help is done."
                    )
                )
            ),
            checklist = listOf(
                "I check news before sharing it.",
                "I ask before taking photos of others.",
                "I keep my contact details up to date.",
                "I close my request when help is done.",
                "I say thank you and treat everyone with dignity."
            ),
            remember = "Small honest actions protect trust and help every neighbor get fair support."
        )
    )

    fun lessonFor(topic: AwarenessTopic): AwarenessLesson =
        lessons.first { it.topic == topic }
}
