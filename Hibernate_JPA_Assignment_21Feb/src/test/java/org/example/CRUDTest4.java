package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.entity.Appointment;
import org.example.entity.Prescription;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class CRUDTest4 {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("dev");
        EntityManager em = emf.createEntityManager();

        try {
            System.out.println("--- Step 3: Persist Appointment WITH Prescription ---");
            em.getTransaction().begin();

            Prescription p1 = new Prescription();
            p1.setMedicines("Paracetamol, Ibuprofen");
            p1.setDosage("500mg, twice a day");
            p1.setIssuedDate(LocalDate.now());
            p1.setActive(true);

            Appointment appt1 = new Appointment();
            appt1.setAppointDate(LocalDateTime.now());
            appt1.setStatus("COMPLETED");
            appt1.setReason("Fever");
            appt1.setPrescription(p1);

            em.persist(appt1);
            em.getTransaction().commit();
            System.out.println("Appointment 1 persisted with Prescription.");

            // Persist without Prescription (optional=true)
            System.out.println("\n--- Step 4: Persist Appointment WITHOUT Prescription ---");
            em.getTransaction().begin();

            Appointment appt2 = new Appointment();
            appt2.setAppointDate(LocalDateTime.now().plusHours(1));
            appt2.setStatus("SCHEDULED");
            appt2.setReason("General Checkup");
            appt2.setPrescription(null); // Optional

            em.persist(appt2);
            em.getTransaction().commit();
            System.out.println("Appointment 2 persisted without Prescription (optional=true).");

            System.out.println("\n--- Step 5: Null-safe Read ---");
            em.clear();

            Long[] ids = { appt1.getId(), appt2.getId() };
            for (Long id : ids) {
                Appointment a = em.find(Appointment.class, id);
                System.out.println("Appointment ID: " + a.getId() + " | Reason: " + a.getReason());
                if (a.getPrescription() != null) {
                    System.out.println(" -> Prescription: " + a.getPrescription().getMedicines());
                } else {
                    System.out.println(" -> No Prescription issued.");
                }
            }

        } finally {
            em.close();
            emf.close();
        }
    }
}
