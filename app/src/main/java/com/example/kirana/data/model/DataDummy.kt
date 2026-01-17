package com.example.kirana.model

object DataDummy {
    fun generateDummyPlaces(): List<TourismPlace> {
        return listOf(
            TourismPlace(
                id = "1",
                name = "Monumen Nasional (Monas)",
                description = "Ikon kota Jakarta yang menjulang tinggi.",
                latitude = -6.175392,
                longitude = 106.827153,
                photoUrl = "https://dummyimage.com/300/09f/fff.png&text=Monas"
            ),
            TourismPlace(
                id = "2",
                name = "Kota Tua Jakarta",
                description = "Kawasan bersejarah dengan bangunan kolonial.",
                latitude = -6.137644,
                longitude = 106.817124,
                photoUrl = "https://dummyimage.com/300/09f/fff.png&text=Kota+Tua"
            ),
            TourismPlace(
                id = "3",
                name = "Taman Impian Jaya Ancol",
                description = "Taman rekreasi terbesar di Jakarta Utara.",
                latitude = -6.125556,
                longitude = 106.845472,
                photoUrl = "https://dummyimage.com/300/09f/fff.png&text=Ancol"
            ),
            TourismPlace(
                id = "4",
                name = "TMII (Taman Mini)",
                description = "Miniatur kebudayaan Indonesia yang lengkap.",
                latitude = -6.302445,
                longitude = 106.895155,
                photoUrl = "https://dummyimage.com/300/09f/fff.png&text=TMII"
            ),
            TourismPlace(
                id = "5",
                name = "Kebun Binatang Ragunan",
                description = "Kebun binatang luas di Jakarta Selatan.",
                latitude = -6.312459,
                longitude = 106.819894,
                photoUrl = "https://dummyimage.com/300/09f/fff.png&text=Ragunan"
            )
        )
    }
}