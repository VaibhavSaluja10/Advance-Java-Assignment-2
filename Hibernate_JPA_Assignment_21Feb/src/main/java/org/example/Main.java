package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.entity.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Main {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("dev");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            Department cardio = new Department();
            cardio.setName("Cardiology");
            cardio.setLocation("Building A, Floor 3");
            cardio.setHeadDoctorName("Dr. Vaibhav");
            em.persist(cardio);

            Doctor doctor = new Doctor();
            doctor.setName("Dr. Sahil");
            doctor.setSpecialization("Cardiologist");
            doctor.setLicenseNo("MC12345");
            cardio.addDoctor(doctor);
            em.persist(doctor);

            Patient patient = new Patient();
            patient.setName("Rohit Kumar");
            patient.setDob(LocalDate.of(1985, 10, 15));
            patient.setBloodGroup("A+");
            patient.setAadharNumber("987654321098");
            patient.setPhone("9998887776");

            MedicalRecord record = new MedicalRecord();
            record.setDiagnosis("Hypertension");
            record.setNotes("Regular checkup recommended.");
            record.setRecordDate(LocalDate.now());
            patient.setMedicalRecord(record);
            em.persist(patient);

            // 4. Link Doctor and Patient (Many-to-Many)
            doctor.addPatient(patient);

            // 5. Create Appointment with Prescription (One-to-One)
            Prescription prescription = new Prescription();
            prescription.setMedicines("Amlodipine");
            prescription.setDosage("5mg once daily");
            prescription.setIssuedDate(LocalDate.now());
            prescription.setActive(true);

            Appointment appointment = new Appointment();
            appointment.setAppointDate(LocalDateTime.now().plusDays(1));
            appointment.setStatus("SCHEDULED");
            appointment.setReason("Follow-up on hypertension");
            appointment.setPrescription(prescription);

            doctor.getAppointments().add(appointment);

            em.getTransaction().commit();

            System.out.println("--- All entities persisted successfully ---");

            // --- Read and Verify ---
            em.clear();

            Patient fetchedPatient = em.find(Patient.class, patient.getId());
            System.out.println("Patient: " + fetchedPatient.getName());
            System.out.println("Medical Record Diagnosis: " + fetchedPatient.getMedicalRecord().getDiagnosis());

            Doctor fetchedDoctor = em.find(Doctor.class, doctor.getId());
            System.out.println("Doctor: " + fetchedDoctor.getName() + " oversees " + fetchedDoctor.getPatients().size()
                    + " patients.");

            for (Patient p : fetchedDoctor.getPatients()) {
                System.out.println(" - Patient: " + p.getName());
            }

            System.out.println("Appointments for " + fetchedDoctor.getName() + ":");
            for (Appointment app : fetchedDoctor.getAppointments()) {
                System.out.println(" - " + app.getAppointDate() + " | Status: " + app.getStatus());
                if (app.getPrescription() != null) {
                    System.out.println("   Prescription: " + app.getPrescription().getMedicines());
                }
            }

            // --- Update Example ---
            em.getTransaction().begin();
            Patient pToUpdate = em.find(Patient.class, fetchedPatient.getId());
            pToUpdate.setPhone("1112223334");
            em.getTransaction().commit();
            System.out.println("Patient phone updated.");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }
}