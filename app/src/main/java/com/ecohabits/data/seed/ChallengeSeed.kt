package com.ecohabits.data.seed

import com.ecohabits.domain.model.Category

data class ChallengeSeed(
    val title: String,
    val description: String,
    val category: Category,
    val points: Int,
    val durationDays: Int
)

/**
 * Starter catalogue shown on first launch. Keeping it as plain data makes it
 * easy to extend or replace with a remote source later.
 */
object ChallengeSeeds {

    val all: List<ChallengeSeed> = listOf(
        ChallengeSeed(
            title = "Walk instead of drive",
            description = "Swap short car trips for a 30-minute walk.",
            category = Category.MOBILITY,
            points = 20,
            durationDays = 7
        ),
        ChallengeSeed(
            title = "Cycle to work",
            description = "Take the bike for your commute or everyday errands.",
            category = Category.MOBILITY,
            points = 30,
            durationDays = 7
        ),
        ChallengeSeed(
            title = "Use public transport",
            description = "Leave the car at home and take the bus or train.",
            category = Category.MOBILITY,
            points = 25,
            durationDays = 14
        ),
        ChallengeSeed(
            title = "Car-free weekend",
            description = "Plan a weekend without using your car.",
            category = Category.MOBILITY,
            points = 35,
            durationDays = 3
        ),
        ChallengeSeed(
            title = "Take shorter showers",
            description = "Keep showers under five minutes and save hot water.",
            category = Category.ENERGY,
            points = 15,
            durationDays = 7
        ),
        ChallengeSeed(
            title = "Switch off standby",
            description = "Unplug devices fully instead of leaving them on standby.",
            category = Category.ENERGY,
            points = 25,
            durationDays = 14
        ),
        ChallengeSeed(
            title = "Swap to LED bulbs",
            description = "Replace the bulbs in your most-used rooms with LEDs.",
            category = Category.ENERGY,
            points = 30,
            durationDays = 3
        ),
        ChallengeSeed(
            title = "Lower the thermostat",
            description = "Turn the heating down by 1 °C and air rooms briefly.",
            category = Category.ENERGY,
            points = 30,
            durationDays = 14
        ),
        ChallengeSeed(
            title = "Buy regional and seasonal",
            description = "Choose food grown close to home and in season.",
            category = Category.CONSUMPTION,
            points = 20,
            durationDays = 7
        ),
        ChallengeSeed(
            title = "Skip single-use plastic",
            description = "Carry a bottle, bag and container to avoid packaging.",
            category = Category.CONSUMPTION,
            points = 30,
            durationDays = 14
        ),
        ChallengeSeed(
            title = "Buy second-hand first",
            description = "Check for a used option before buying something new.",
            category = Category.CONSUMPTION,
            points = 35,
            durationDays = 30
        ),
        ChallengeSeed(
            title = "Repair instead of replacing",
            description = "Fix one broken item or find a repair café nearby.",
            category = Category.CONSUMPTION,
            points = 25,
            durationDays = 30
        ),
        ChallengeSeed(
            title = "Go meat-free for a week",
            description = "Eat plant-based meals for seven days.",
            category = Category.NUTRITION,
            points = 40,
            durationDays = 7
        ),
        ChallengeSeed(
            title = "Vegetarian lunches",
            description = "Make lunch vegetarian and try a new recipe.",
            category = Category.NUTRITION,
            points = 25,
            durationDays = 7
        ),
        ChallengeSeed(
            title = "Plan meals to avoid waste",
            description = "Plan meals, shop with a list and use up leftovers.",
            category = Category.NUTRITION,
            points = 30,
            durationDays = 14
        ),
        ChallengeSeed(
            title = "Choose organic when possible",
            description = "Pick organic options for your most-used ingredients.",
            category = Category.NUTRITION,
            points = 20,
            durationDays = 14
        )
    )
}
