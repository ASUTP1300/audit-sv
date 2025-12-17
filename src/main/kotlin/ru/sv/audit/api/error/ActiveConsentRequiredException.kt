package ru.sv.audit.api.error

class ActiveConsentRequiredException : RuntimeException("Active consent is required for an ACTIVE audit mode.")
