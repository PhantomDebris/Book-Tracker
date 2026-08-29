package com.example.model

enum class ReadingStatus(val displayName: String) {
    WANT_TO_READ("Want to Read"),
    READING("Currently Reading"),
    COMPLETED("Completed"),
    DID_NOT_FINISH("Did Not Finish");

    companion object {
        fun fromString(value: String): ReadingStatus {
            val normalized = value.trim().lowercase()
            return when {
                normalized.contains("read") && normalized.contains("current") -> READING
                normalized.contains("reading") -> READING
                normalized.contains("want") || normalized.contains("tbr") || normalized.contains("wish") -> WANT_TO_READ
                normalized.contains("complete") || normalized.contains("done") || normalized.contains("finish") && !normalized.contains("did not") -> COMPLETED
                normalized.contains("dnf") || normalized.contains("did not finish") || normalized.contains("dropped") -> DID_NOT_FINISH
                else -> WANT_TO_READ
            }
        }
    }
}

enum class BookFormat(val displayName: String) {
    PHYSICAL("Physical"),
    HARDCOVER("Hardcover"),
    PAPERBACK("Paperback"),
    EBOOK("E-Book / Kindle"),
    AUDIOBOOK("Audiobook"),
    NOT_ACQUIRED("Not Yet Acquired");

    companion object {
        fun fromString(value: String): BookFormat {
            val normalized = value.trim().lowercase()
            return when {
                normalized.contains("not yet") || normalized.contains("acquired") || normalized.contains("wish") -> NOT_ACQUIRED
                normalized.contains("audio") -> AUDIOBOOK
                normalized.contains("ebook") || normalized.contains("kindle") || normalized.contains("epub") || normalized.contains("pdf") -> EBOOK
                normalized.contains("hard") -> HARDCOVER
                normalized.contains("paper") -> PAPERBACK
                else -> PHYSICAL
            }
        }
    }
}
