package com.hms.patient;

import com.hms.patient.entity.Patient;
import com.hms.patient.repository.PatientRepository;
import com.hms.patient.service.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    private Patient patient;

    @BeforeEach
    void setUp() {
        patient = new Patient();
        patient.setId(1L);
        patient.setName("Atul Sharma");
        patient.setAge(25);
        patient.setDisease("Fever");
        patient.setPhone("9999999999");
        patient.setAddress("Nagpur");
    }

    // ─── TEST 1: Get all patients ──────────────────────────
    @Test
    void getAllPatients_shouldReturnList() {
        when(patientRepository.findAll()).thenReturn(Arrays.asList(patient));

        List<Patient> result = patientService.getAllPatients();

        assertEquals(1, result.size());
        assertEquals("Atul Sharma", result.get(0).getName());
        verify(patientRepository, times(1)).findAll();
    }

    // ─── TEST 2: Get patient by ID — found ────────────────
    @Test
    void getPatientById_whenExists_shouldReturnPatient() {
        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));

        Optional<Patient> result = patientService.getPatientById(1L);

        assertTrue(result.isPresent());
        assertEquals("Atul Sharma", result.get().getName());
    }

    // ─── TEST 3: Get patient by ID — not found ────────────
    @Test
    void getPatientById_whenNotExists_shouldReturnEmpty() {
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        Optional<Patient> result = patientService.getPatientById(99L);

        assertFalse(result.isPresent());
    }

    // ─── TEST 4: Create a patient ─────────────────────────
    @Test
    void createPatient_shouldReturnSavedPatient() {
        when(patientRepository.save(patient)).thenReturn(patient);

        Patient result = patientService.createPatient(patient);

        assertNotNull(result);
        assertEquals("Atul Sharma", result.getName());
        assertEquals("Fever", result.getDisease());
        verify(patientRepository, times(1)).save(patient);
    }

    // ─── TEST 5: Delete a patient — success ───────────────
    @Test
    void deletePatient_shouldCallRepository() {
        when(patientRepository.existsById(1L)).thenReturn(true);
        doNothing().when(patientRepository).deleteById(1L);

        assertDoesNotThrow(() -> patientService.deletePatient(1L));
        verify(patientRepository, times(1)).deleteById(1L);
    }

    // ─── TEST 6: Delete patient — not found ───────────────
    @Test
    void deletePatient_whenNotExists_shouldThrowException() {
        when(patientRepository.existsById(99L)).thenReturn(false);

        assertThrows(Exception.class, () -> patientService.deletePatient(99L));
        verify(patientRepository, never()).deleteById(99L);
    }

    // ─── TEST 7: Update a patient — success ───────────────
    @Test
    void updatePatient_whenExists_shouldReturnUpdatedPatient() {
        Patient updated = new Patient();
        updated.setName("Prashik Meshram");
        updated.setAge(30);
        updated.setDisease("Cold");
        updated.setPhone("8888888888");
        updated.setAddress("Mumbai");

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(patientRepository.save(any(Patient.class))).thenReturn(patient);

        Patient result = patientService.updatePatient(1L, updated);

        assertNotNull(result);
        verify(patientRepository, times(1)).findById(1L);
        verify(patientRepository, times(1)).save(any(Patient.class));
    }

    // ─── TEST 8: Update patient — not found ───────────────
    @Test
    void updatePatient_whenNotExists_shouldThrowException() {
        when(patientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(Exception.class, () -> patientService.updatePatient(99L, patient));
        verify(patientRepository, never()).save(any(Patient.class));
    }
}