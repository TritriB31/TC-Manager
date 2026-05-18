package com.tcmanager

data class UserData(
    val id: String? = null,
    val email: String? = null,
    val phone: String? = null

) {
    constructor(email: String?, phone: String?) :
            this(null, email, phone)
}
