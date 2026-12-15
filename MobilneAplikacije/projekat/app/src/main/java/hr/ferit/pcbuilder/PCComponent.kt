package hr.ferit.pcbuilder

data class PCComponent(
    val id: Int,
    val name: String,
    val category: String,
    val selectedPart: String = "",
    val price: Double = 0.0
)