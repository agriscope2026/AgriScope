package com.example.myapplication

object LocationData {
    val provinces = listOf(
        "Abra",
        "Apayao",
        "Benguet",
        "Ifugao",
        "Kalinga",
        "Mountain Province"
    )
    
    val municipalities = mapOf(
        "Abra" to listOf("Bangued", "Bucay", "Daguioman", "Danglas", "Dolores", "La Paz", "Lacub", "Lagangilang", "Lagayan", "Langiden", "Licuan-Baay", "Luba", "Malibcong", "Manabo", "Peñarrubia", "Pidigan", "Pilar", "Sallapadan", "San Isidro", "San Juan", "San Quintin", "Tayum", "Tineg", "Tubo", "Villaviciosa"),
        "Apayao" to listOf("Calanasan", "Conner", "Flora", "Kabugao", "Luna", "Pudtol", "Santa Marcela"),
        "Benguet" to listOf("Atok", "Bakun", "Bokod", "Buguias", "Itogon", "Kabayan", "Kapangan", "Kibungan", "La Trinidad", "Mankayan", "Sablan", "Tuba", "Tublay", "Baguio City"),
        "Ifugao" to listOf("Aguinaldo", "Alfonso Lista", "Asipulo", "Banaue", "Hingyon", "Hungduan", "Kiangan", "Lagawe", "Lamut", "Mayoyao", "Tinoc"),
        "Kalinga" to listOf("Balbalan", "Lubuagan", "Pasil", "Pinukpuk", "Rizal", "Tabuk City", "Tanudan", "Tinglayan"),
        "Mountain Province" to listOf("Barlig", "Bauko", "Besao", "Bontoc", "Natonin", "Paracelis", "Sabangan", "Sadanga", "Sagada", "Tadian")
    )
    
    val barangays = mapOf(
        // Benguet - Major Highland Vegetable Areas
        "Atok" to listOf("Abiang", "Calasipan", "Cattubo", "Ngalin", "Paoay", "Pasdong", "Poblacion", "Sankalan", "Topdac"),
        "Buguias" to listOf("Abatan", "Amam-o", "Bacun-Ebew", "Buyacaoan", "Calamagan", "Catlubong", "Loo", "Natubleng", "Poblacion"),
        "La Trinidad" to listOf("Alapang", "Alno", "Ambiong", "Balili", "Beckel", "Bineng", "Cruz", "Lubas", "Pico", "Poblacion", "Puguis", "Shilan", "Tawang", "Wangal"),
        "Mankayan" to listOf("Balili", "Bedbed", "Bulalacao", "Cabiten", "Colalo", "Guinaoang", "Poblacion", "Sapid", "Tabio", "Taneg"),
        "Kibungan" to listOf("Bad-ayan", "Banarel", "Madaymen", "Palina", "Poblacion", "Sagpat", "Tacadang"),
        "Bakun" to listOf("Ampusongan", "Bagu", "Dalipey", "Gambang", "Kayapa", "Poblacion", "Sinacbat"),
        
        // Mountain Province
        "Bauko" to listOf("Abatan", "Bagnen Oriente", "Bagnen Proper", "Guinzadan Central", "Guinzadan Norte", "Guinzadan Sur", "Mount Data", "Mabaay", "Poblacion", "Sadsadan"),
        "Sagada" to listOf("Aguid", "Ambasing", "Bangaan", "Dagdag", "Demang", "Fidelisan", "Madongo", "Poblacion", "Tanulong"),
        "Bontoc" to listOf("Bayyo", "Bontoc Ili", "Can-eo", "Guinaang", "Mainit", "Maligcong", "Poblacion", "Talubin"),
        
        // Ifugao
        "Banaue" to listOf("Amganad", "Batad", "Bocos", "Cambulo", "Poblacion", "Tam-an", "Viewpoint"),
        "Tinoc" to listOf("Ahin", "Ap-apid", "Binablayan", "Danggo", "Gumahang", "Luhong", "Poblacion", "Tukucan"),
        "Lagawe" to listOf("Abinuan", "Boliwong", "Burnay", "Cudog", "Poblacion East", "Poblacion West"),

        // Kalinga
        "Tabuk City" to listOf("Agbannawag", "Appas", "Bulanao", "Dagupan Centro", "Ipil", "Lacnog", "Nambaran"),
        
        // Abra
        "Bangued" to listOf("Angad", "Cosili East", "Poblacion", "Santa Rosa"),
        
        // Apayao
        "Luna" to listOf("Capagaypayan", "Poblacion", "Quirino", "San Isidro")
    )

    val tradingPosts = listOf(
        "BAPTC (Benguet Agri-Pinoy Trading Center)",
        "La Trinidad Vegetable Trading Post",
        "Baguio City Public Market",
        "Sadsadan Trading Post",
        "Abatan Market (Buguias)",
        "Abatan Market (Bauko)",
        "Tabuk City Trading Center",
        "Banaue Public Market",
        "Bambang Nueva Vizcaya Trading Post (Nearby Route)"
    )
}
