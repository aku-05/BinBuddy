package com.example.binbuddy.model

// Owner: Akyikat – data for the About screen (required by the project)
data class TeamMember(val name: String, val studentNumber: String, val section: String)

object AppInfo {
    val team = listOf(
        TeamMember("Pedro Tobar Baires", "1202679", "Section 3"),
        TeamMember("Kamolchanok Sirikulwattananon", "1196216", "Section 3"),
        TeamMember("Javier Onofre Chable", "1225299", "Section 3"),
        TeamMember("Akyikat Kurmanbekobva", "1203007", "Section 3")
    )
}
