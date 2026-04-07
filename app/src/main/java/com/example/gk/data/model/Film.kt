package com.example.gk.data.model

data class Film(
    var id: String = "",
    var title: String = "",
    var description: String = ""
) {
    constructor() : this("", "", "")
}
