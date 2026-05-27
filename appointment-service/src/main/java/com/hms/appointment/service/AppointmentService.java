package com.hms.appointment.service;

import com.hms.appointment.client.DoctorClient;
import com.hms.appointment.client.PatientClient;
import com.hms.appointment.entity.Appointment;
import com.hms.appointment.entity.Appointment.Status;
import com.hms.appointment.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private PatientClient patientClient;

    @Autowired
    private DoctorClient doctorClient;

    public List<Appointment> getAllAppointments() {
        List<Appointment> appointments = appointmentRepository.findAll();
        // Har appointment mein patient aur doctor ka naam fetch karo
        appointments.forEach(this::enrichAppointment);
        return appointments;
    }

    public Optional<Appointment> getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .map(this::enrichAppointment);
    }

    public List<Appointment> getByPatientId(Long patientId) {
        List<Appointment> list = appointmentRepository.findByPatientId(patientId);
        list.forEach(this::enrichAppointment);
        return list;
    }

    public List<Appointment> getByDoctorId(Long doctorId) {
        List<Appointment> list = appointmentRepository.findByDoctorId(doctorId);
        list.forEach(this::enrichAppointment);
        return list;
    }

    public List<Appointment> getByDate(LocalDate date) {
        return appointmentRepository.findByAppointmentDate(date);
    }

    public List<Appointment> getByStatus(Status status) {
        return appointmentRepository.findByStatus(status);
    }

    public Appointment bookAppointment(Appointment appointment) {

        // Patient exist karta hai? — patient-service ko call karo
        var patient = patientClient.getPatientById(appointment.getPatientId());
        if (patient == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Patient not found");
        }

        // Doctor exist karta hai? — doctor-service ko call karo
        var doctor = doctorClient.getDoctorById(appointment.getDoctorId());
        if (doctor == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found");
        }

        // Time conflict check
        List<Appointment> conflicts = appointmentRepository
                .findByDoctorIdAndAppointmentDate(appointment.getDoctorId(), appointment.getAppointmentDate())
                .stream()
                .filter(a -> a.getAppointmentTime().equals(appointment.getAppointmentTime())
                        && a.getStatus() != Status.CANCELLED)
                .toList();

        if (!conflicts.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Doctor already has an appointment at that time!");
        }

        appointment.setStatus(Status.PENDING);
        return appointmentRepository.save(appointment);
    }

    public Appointment updateStatus(Long id, Status status) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Appointment not found with id: " + id));
        appointment.setStatus(status);
        return appointmentRepository.save(appointment);
    }

    public void deleteAppointment(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Appointment not found with id: " + id);
        }
        appointmentRepository.deleteById(id);
    }

    // Patient aur Doctor ka naam fetch karke appointment mein set karo
    private Appointment enrichAppointment(Appointment a) {
        try {
            var patient = patientClient.getPatientById(a.getPatientId());
            a.setPatientName(patient.name());
        } catch (Exception e) {
            a.setPatientName("Unknown Patient");
        }
        try {
            var doctor = doctorClient.getDoctorById(a.getDoctorId());
            a.setDoctorName(doctor.name());
        } catch (Exception e) {
            a.setDoctorName("Unknown Doctor");
        }
        return a;
    }
}