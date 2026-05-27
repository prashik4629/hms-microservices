package com.hms.appointment.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "patient-service")
public interface PatientClient {

    @GetMapping("/api/patients/{id}")
    PatientResponse getPatientById(@PathVariable Long id);

    record PatientResponse(Long id, String name, int age, String disease, String phone, String address) {}
}