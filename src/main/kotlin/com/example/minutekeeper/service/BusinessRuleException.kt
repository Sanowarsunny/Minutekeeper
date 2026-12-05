package com.example.minutekeeper.service

/** Thrown when a rule of the application is broken (example: "cannot delete the last admin"). */
class BusinessRuleException(message: String) : RuntimeException(message)
