package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.entity.Appointment;
import org.example.entity.Doctor;

import java.time.LocalDateTime;

public class CRUDTest3 {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("dev");
        EntityManager em = emf.createEntityManager();

        try {
            System.out.println("--- Step 3: Persist Doctor with 3 Appointments ---");
            em.getTransaction().begin();

            Doctor doc = new Doctor();
            doc.setName("Dr. Aryan Khan");
            doc.setSpecialization("General Surgeon");
            doc.setLicenseNo("MCI-12345");

            Appointment a1 = new Appointment();
            a1.setAppointDate(LocalDateTime.now().plusDays(1));
            a1.setStatus("SCHEDULED");
            a1.setReason("Eye checkup");

            Appointment a2 = new Appointment();
            a2.setAppointDate(LocalDateTime.now().plusDays(2));
            a2.setStatus("SCHEDULED");
            a2.setReason("Dimension check");

            Appointment a3 = new Appointment();
            a3.setAppointDate(LocalDateTime.now().plusDays(3));
            a3.setStatus("CANCELLED");
            a3.setReason("Time Loop issue");

            doc.getAppointments().add(a1);
            doc.getAppointments().add(a2);
            doc.getAppointments().add(a3);

            em.persist(doc);
            em.getTransaction().commit();
            System.out.println("Doctor and appointments persisted. Doctor ID: " + doc.getId());

            System.out.println("\n--- Step 4: Navigation Limitation ---");
            em.clear();
            Appointment fetchedAppt = em.find(Appointment.class, a1.getId());
            System.out.println("Fetched Appointment: " + fetchedAppt.getReason());
            System.out.println("Note: Cannot access Doctor from Appointment side because it is Unidirectional.");

            System.out.println("\n--- Step 5: Update Appointment Status via Dirty Checking ---");
            em.getTransaction().begin();
            Doctor fetchedDoc = em.find(Doctor.class, doc.getId());
            fetchedDoc.getAppointments().stream()
                    .filter(a -> a.getStatus().equals("SCHEDULED"))
                    .findFirst()
                    .ifPresent(a -> {
                        a.setStatus("COMPLETED");
                        System.out.println("Updated status of '" + a.getReason() + "' to COMPLETED.");
                    });
            em.getTransaction().commit();

        } finally {
            em.close();
            emf.close();
        }
    }
}
