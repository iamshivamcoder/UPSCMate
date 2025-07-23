package com.example.upscmate.ui.screens.syllabus.data

object PolitySyllabus {
    val subject = Subject(
        title = "Indian Polity",
        description = "Comprehensive coverage of Indian Constitution, Political System, Governance, and Administration",
        sections = listOf(
            Section(
                title = "Indian Constitution",
                description = "Constitutional framework, features, and amendments",
                topics = listOf(
                    Topic(
                        title = "Making of the Constitution",
                        description = "Constitutional development and assembly debates",
                        keyPoints = listOf(
                            "Constituent Assembly",
                            "Sources of Constitution",
                            "Important committees",
                            "Adoption process"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Constitutional Development",
                                content = listOf(
                                    "Government of India Acts",
                                    "Constituent Assembly formation",
                                    "Important members and their roles",
                                    "Major debates and decisions",
                                    "Timeline of adoption"
                                ),
                                concepts = listOf(
                                    "Cabinet Mission Plan",
                                    "Objective Resolution",
                                    "Provincial autonomy",
                                    "Federal structure"
                                ),
                                examples = listOf(
                                    "Drafting Committee under BR Ambedkar",
                                    "Integration of princely states",
                                    "Language debate",
                                    "Fundamental rights discussions"
                                )
                            ),
                            Subtopic(
                                title = "Basic Structure",
                                content = listOf(
                                    "Fundamental features",
                                    "Kesavananda Bharati case",
                                    "Basic structure doctrine",
                                    "Non-amendable features",
                                    "Important amendments"
                                ),
                                concepts = listOf(
                                    "Constitutional supremacy",
                                    "Rule of law",
                                    "Separation of powers",
                                    "Federalism"
                                )
                            )
                        )
                    ),
                    Topic(
                        title = "Fundamental Rights",
                        description = "Rights guaranteed by the Constitution",
                        keyPoints = listOf(
                            "Six categories of rights",
                            "Restrictions and limitations",
                            "Constitutional remedies",
                            "Judicial interpretations"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Right to Equality",
                                content = listOf(
                                    "Article 14: Equality before law",
                                    "Article 15: Prohibition of discrimination",
                                    "Article 16: Equality in public employment",
                                    "Article 17: Abolition of untouchability",
                                    "Article 18: Abolition of titles"
                                ),
                                concepts = listOf(
                                    "Reasonable classification",
                                    "Protective discrimination",
                                    "Creamy layer concept",
                                    "Test of arbitrariness"
                                ),
                                examples = listOf(
                                    "Reservation policies",
                                    "Gender equality cases",
                                    "Affirmative action",
                                    "Public employment rules"
                                )
                            ),
                            Subtopic(
                                title = "Right to Freedom",
                                content = listOf(
                                    "Article 19: Six freedoms",
                                    "Article 20: Protection in criminal cases",
                                    "Article 21: Right to life",
                                    "Article 21A: Right to education",
                                    "Article 22: Protection against arrest"
                                ),
                                concepts = listOf(
                                    "Reasonable restrictions",
                                    "Due process of law",
                                    "Personal liberty",
                                    "Preventive detention"
                                )
                            )
                        )
                    )
                )
            ),
            Section(
                title = "Government Structure",
                description = "Union and State government organization and functions",
                topics = listOf(
                    Topic(
                        title = "Union Executive",
                        description = "President, Vice President, and Council of Ministers",
                        keyPoints = listOf(
                            "Constitutional provisions",
                            "Powers and functions",
                            "Election process",
                            "Relationship between organs"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "President of India",
                                content = listOf(
                                    "Election process",
                                    "Qualifications",
                                    "Powers and functions",
                                    "Constitutional position",
                                    "Relationship with Council of Ministers"
                                ),
                                concepts = listOf(
                                    "Electoral college",
                                    "Discretionary powers",
                                    "Pardoning power",
                                    "Emergency powers"
                                ),
                                examples = listOf(
                                    "Presidential ordinances",
                                    "Exercise of veto power",
                                    "Appointment of PM",
                                    "Dissolution of Lok Sabha"
                                )
                            ),
                            Subtopic(
                                title = "Prime Minister and Council",
                                content = listOf(
                                    "Appointment of PM",
                                    "Council of Ministers",
                                    "Cabinet committees",
                                    "Collective responsibility",
                                    "Functions and powers"
                                ),
                                concepts = listOf(
                                    "Collective responsibility",
                                    "Individual responsibility",
                                    "Aid and advice",
                                    "Cabinet decisions"
                                )
                            )
                        )
                    ),
                    Topic(
                        title = "Parliament",
                        description = "Structure, functions, and procedures",
                        keyPoints = listOf(
                            "Composition",
                            "Powers and functions",
                            "Parliamentary procedures",
                            "Committees system"
                        ),
                        subtopics = listOf(
                            Subtopic(
                                title = "Legislative Process",
                                content = listOf(
                                    "Types of bills",
                                    "Stages of legislation",
                                    "Money bills",
                                    "Joint sitting",
                                    "Presidential assent"
                                ),
                                concepts = listOf(
                                    "Money vs Financial bills",
                                    "Cut motions",
                                    "Quorum",
                                    "Division of votes"
                                )
                            )
                        )
                    )
                )
            )
        )
    )
}