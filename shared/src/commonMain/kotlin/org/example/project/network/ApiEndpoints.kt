package org.example.project.network

object ApiEndpoints {
    const val LOGIN = "auth/login"
    const val REGISTER = "auth/signup"
    const val SEND_OTP = "auth/send-otp"
    const val VERIFY_OTP = "auth/verify-otp"
    const val FORGOT_PASSWORD = "forgot-password"
    const val REFRESH_TOKEN = "auth/refresh"
    const val LOGOUT = "auth/logout"
    const val GET_STATES = "states-list"
    const val USER = "user"
    const val USER_VEHICLES = "user/vehicles"
    const val VEHICLE_TYPES = "vehicle/vehicle-types"
    const val VEHICLE_BRANDS = "vehicle/vehicle-brands"
    const val VEHICLE_MODELS = "vehicle/vehicle-models"
    const val GENERIC_CONTENT = "generic/app-policy"
    const val ADD_VEHICLE_INFO = "vehicle/add-info"
    const val VEHICLE_INFO_TYPES = "vehicle/work-types-list"
    const val VEHICLE_INFO_LIST = "vehicle/info-list"
    const val VEHICLE_INFO_DETAILS = "vehicle/info-details"
    const val UPDATE_VEHICLE_INFO_STATUS = "vehicle/update-info-status"
}
