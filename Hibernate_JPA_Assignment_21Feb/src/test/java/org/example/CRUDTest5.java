package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.entity.Doctor;
import org.example.entity.Patient;

import java.time.LocalDate;
import java.util.List;

public class CRUDTest5 {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("dev");
        EntityManager em = emf.createEntityManager();

        try {
            System.out.println("--- Step 4: Persist Many-to-Many Relationships ---");
            em.getTransaction().begin();

            Doctor mehta = new Doctor();
            mehta.setName("Dr. Mehta");
            mehta.setSpecialization("Cardiology");
            Doctor singh = new Doctor();
            singh.setName("Dr. Singh");
            singh.setSpecialization("Neurology");

            Patient ali = new Patient();
            ali.setName("Ali Rizvi");
            ali.setDob(LocalDate.of(1990, 1, 1));
            ali.setAadharNumber("987654321001");
            Patient priya = new Patient();
            priya.setName("Priya Sharma");
            priya.setDob(LocalDate.of(1992, 2, 2));
            priya.setAadharNumber("987654321002");
            Patient raj = new Patient();
            raj.setName("Raj Kumaran");
            raj.setDob(LocalDate.of(1994, 3, 3));
            raj.setAadharNumber("987654321003");

            mehta.addPatient(ali);
            mehta.addPatient(priya);
            singh.addPatient(ali);
            singh.addPatient(raj);

            em.persist(mehta);
            em.persist(singh);
            em.getTransaction().commit();
            System.out.println("Treatment assignments persisted.");

            System.out.println("\n--- Step 5: Query Patients of Dr. Mehta (JOIN FETCH) ---");
            List<Patient> mehtaPatients = em.createQuery(
                    "SELECT p FROM Patient p JOIN p.doctors d WHERE d.name = :n", Patient.class)
                    .setParameter("n", "Dr. Mehta")
                    .getResultList();

            System.out.println("Patients of Dr. Mehta:");
            mehtaPatients.forEach(p -> System.out.println(" -> " + p.getName()));

            // Query reverse: Doctors treating Ali
            List<Doctor> aliDoctors = em.createQuery(
                    "SELECT d FROM Doctor d JOIN d.patients p WHERE p.name = :n", Doctor.class)
                    .setParameter("n", "Ali Rizvi")
                    .getResultList();
            System.out.println("Doctors treating Ali Rizvi:");
            aliDoctors.forEach(d -> System.out.println(" -> " + d.getName()));

            // 6. Discharge Patient
            System.out.println("\n--- Step 6: Discharge Ali from Dr. Mehta ---");
            em.getTransaction().begin();
            Doctor fetchedMehta = em.find(Doctor.class, mehta.getId());
            Patient fetchedAli = em.find(Patient.class, ali.getId());
            fetchedMehta.removePatient(fetchedAli);
            em.getTransaction().commit();
            System.out.println("Ali Rizvi discharged from Dr. Mehta's care.");

            // 8. LazyInitializationException Demonstration & Fix
            System.out.println("\n--- Step 8: LazyInitializationException Discovery ---");
            em.clear();
            Doctor lazyDoc = em.find(Doctor.class, singh.getId());
            em.close(); // Close session

            try {
                System.out.println("Attempting to access patients after closing EM...");
                System.out.println("Sing's Patient count: " + lazyDoc.getPatients().size());
            } catch (Exception e) {
                System.out.println("Caught Expected Exception: " + e.getClass().getSimpleName());
                // e.printStackTrace(); // Normally recorded
            }

            // Fix using JOIN FETCH
            System.out.println("\n--- Step 8 (Fix): Using JOIN FETCH ---");
            em = emf.createEntityManager();
            Doctor fixedDoc = em.createQuery(
                    "SELECT d FROM Doctor d JOIN FETCH d.patients WHERE d.id = :id", Doctor.class)
                    .setParameter("id", singh.getId())
                    .getSingleResult();
            em.close();
            System.out.println("Fixed Doc: " + fixedDoc.getName() + " | Patient Count (Post-close): "
                    + fixedDoc.getPatients().size());

        } finally {
            if (em.isOpen())
                em.close();
            emf.close();
        }
    }
}
