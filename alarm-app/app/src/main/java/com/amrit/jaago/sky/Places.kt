package com.amrit.jaago.sky

/** A city with a sunrise. */
data class Place(val name: String, val region: String, val latitude: Double, val longitude: Double)

object Places {

    val all: List<Place> = listOf(
        Place("Agartala", "Tripura", 23.83, 91.28),
        Place("Agra", "Uttar Pradesh", 27.18, 78.02),
        Place("Ahmedabad", "Gujarat", 23.03, 72.58),
        Place("Aizawl", "Mizoram", 23.73, 92.72),
        Place("Ajmer", "Rajasthan", 26.45, 74.64),
        Place("Aligarh", "Uttar Pradesh", 27.88, 78.08),
        Place("Amritsar", "Punjab", 31.63, 74.87),
        Place("Ayodhya", "Uttar Pradesh", 26.80, 82.20),
        Place("Azamgarh", "Uttar Pradesh", 26.07, 83.18),
        Place("Bareilly", "Uttar Pradesh", 28.37, 79.43),
        Place("Bengaluru", "Karnataka", 12.97, 77.59),
        Place("Bhagalpur", "Bihar", 25.24, 86.97),
        Place("Bhopal", "Madhya Pradesh", 23.26, 77.41),
        Place("Bhubaneswar", "Odisha", 20.30, 85.82),
        Place("Bilaspur", "Chhattisgarh", 22.08, 82.14),
        Place("Chandigarh", "Union Territory", 30.73, 76.78),
        Place("Chennai", "Tamil Nadu", 13.08, 80.27),
        Place("Coimbatore", "Tamil Nadu", 11.02, 76.96),
        Place("Cuttack", "Odisha", 20.46, 85.88),
        Place("Darbhanga", "Bihar", 26.15, 85.90),
        Place("Daman", "Daman and Diu", 20.40, 72.83),
        Place("Dehradun", "Uttarakhand", 30.32, 78.03),
        Place("Delhi", "National Capital Territory", 28.61, 77.21),
        Place("Dhanbad", "Jharkhand", 23.80, 86.43),
        Place("Dibrugarh", "Assam", 27.47, 94.91),
        Place("Faridabad", "Haryana", 28.41, 77.31),
        Place("Gangtok", "Sikkim", 27.33, 88.61),
        Place("Gaya", "Bihar", 24.80, 85.00),
        Place("Ghaziabad", "Uttar Pradesh", 28.67, 77.42),
        Place("Gorakhpur", "Uttar Pradesh", 26.76, 83.37),
        Place("Gurugram", "Haryana", 28.46, 77.03),
        Place("Guwahati", "Assam", 26.14, 91.74),
        Place("Gwalior", "Madhya Pradesh", 26.22, 78.18),
        Place("Haridwar", "Uttarakhand", 29.95, 78.16),
        Place("Hyderabad", "Telangana", 17.39, 78.49),
        Place("Imphal", "Manipur", 24.82, 93.94),
        Place("Indore", "Madhya Pradesh", 22.72, 75.86),
        Place("Itanagar", "Arunachal Pradesh", 27.08, 93.61),
        Place("Jabalpur", "Madhya Pradesh", 23.18, 79.95),
        Place("Jaipur", "Rajasthan", 26.91, 75.79),
        Place("Jammu", "Jammu and Kashmir", 32.73, 74.86),
        Place("Jamshedpur", "Jharkhand", 22.80, 86.20),
        Place("Jhansi", "Uttar Pradesh", 25.45, 78.57),
        Place("Jodhpur", "Rajasthan", 26.24, 73.02),
        Place("Kanpur", "Uttar Pradesh", 26.45, 80.33),
        Place("Kavaratti", "Lakshadweep", 10.57, 72.64),
        Place("Kochi", "Kerala", 9.93, 76.27),
        Place("Kohima", "Nagaland", 25.67, 94.11),
        Place("Kolkata", "West Bengal", 22.57, 88.36),
        Place("Kota", "Rajasthan", 25.18, 75.84),
        Place("Leh", "Ladakh", 34.15, 77.58),
        Place("Lucknow", "Uttar Pradesh", 26.85, 80.95),
        Place("Ludhiana", "Punjab", 30.90, 75.85),
        Place("Madurai", "Tamil Nadu", 9.93, 78.12),
        Place("Mangaluru", "Karnataka", 12.91, 74.86),
        Place("Meerut", "Uttar Pradesh", 28.98, 77.71),
        Place("Mumbai", "Maharashtra", 19.08, 72.88),
        Place("Muzaffarpur", "Bihar", 26.12, 85.39),
        Place("Mysuru", "Karnataka", 12.30, 76.64),
        Place("Nagpur", "Maharashtra", 21.15, 79.09),
        Place("Nashik", "Maharashtra", 20.00, 73.79),
        Place("Noida", "Uttar Pradesh", 28.54, 77.39),
        Place("Panaji", "Goa", 15.49, 73.83),
        Place("Patna", "Bihar", 25.59, 85.14),
        Place("Prayagraj", "Uttar Pradesh", 25.44, 81.85),
        Place("Puducherry", "Union Territory", 11.94, 79.81),
        Place("Pune", "Maharashtra", 18.52, 73.86),
        Place("Raipur", "Chhattisgarh", 21.25, 81.63),
        Place("Rajkot", "Gujarat", 22.30, 70.80),
        Place("Ranchi", "Jharkhand", 23.34, 85.31),
        Place("Shillong", "Meghalaya", 25.58, 91.89),
        Place("Shimla", "Himachal Pradesh", 31.10, 77.17),
        Place("Siliguri", "West Bengal", 26.73, 88.40),
        Place("Sri Vijaya Puram", "Andaman and Nicobar", 11.67, 92.74),
        Place("Srinagar", "Jammu and Kashmir", 34.08, 74.80),
        Place("Surat", "Gujarat", 21.17, 72.83),
        Place("Thiruvananthapuram", "Kerala", 8.52, 76.94),
        Place("Tiruchirappalli", "Tamil Nadu", 10.79, 78.70),
        Place("Udaipur", "Rajasthan", 24.59, 73.71),
        Place("Vadodara", "Gujarat", 22.31, 73.18),
        Place("Varanasi", "Uttar Pradesh", 25.32, 82.97),
        Place("Vijayawada", "Andhra Pradesh", 16.51, 80.65),
        Place("Visakhapatnam", "Andhra Pradesh", 17.69, 83.22)
    )

    val default: Place = all.first { it.name == "Delhi" }

    fun byName(name: String?): Place = all.firstOrNull { it.name == name } ?: default

    fun search(query: String): List<Place> {
        val q = query.trim()
        if (q.isEmpty()) return all
        return all.filter { it.name.contains(q, ignoreCase = true) || it.region.contains(q, ignoreCase = true) }
            .sortedBy { !it.name.startsWith(q, ignoreCase = true) }
    }
}
