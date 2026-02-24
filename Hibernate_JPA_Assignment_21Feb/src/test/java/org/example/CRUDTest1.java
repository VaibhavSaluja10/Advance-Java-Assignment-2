package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.entity.MedicalRecord;
import org.example.entity.Patient;

import java.time.LocalDate;

//Patient ↔ MedicalRecord (One-to-One)
public class CRUDTest1 {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("dev");
        EntityManager em = emf.createEntityManager();

        try {
            System.out.println("--- Step 3: Persist ---");
            em.getTransaction().begin();
            MedicalRecord record = new MedicalRecord();
            record.setDiagnosis("Flu");
            record.setNotes("Rest 3 days");
            record.setRecordDate(LocalDate.now());

            Patient patient = new Patient();
            patient.setName("Rahul Sharma");
            patient.setDob(LocalDate.of(1995, 5, 20));
            patient.setBloodGroup("O+");
            patient.setAadharNumber("123456789012");
            patient.setPhone("+91 98765 43210");
            patient.setMedicalRecord(record);

            em.persist(patient);
            em.getTransaction().commit();
            System.out.println("Patient and MedicalRecord persisted. Patient ID: " + patient.getId());

            // 4. Read
            System.out.println("\n--- Step 4: Read ---");
            em.clear();
            Patient fetchedPatient = em.find(Patient.class, patient.getId());
            System.out.println("Patient Name: " + fetchedPatient.getName());
            if (fetchedPatient.getMedicalRecord() != null) {
                System.out.println("Diagnosis: " + fetchedPatient.getMedicalRecord().getDiagnosis());
            }

            MedicalRecord fetchedRecord = em.find(MedicalRecord.class, record.getId());
            System.out.println("MedicalRecord Diagnosis: " + fetchedRecord.getDiagnosis());
            System.out.println("Note: Unidirectional mapping confirmed (No getPatient() in MedicalRecord)");

            // 5. Update
            System.out.println("\n--- Step 5: Update ---");
            em.getTransaction().begin();
            Patient pToUpdate = em.find(Patient.class, patient.getId());
            pToUpdate.getMedicalRecord().setNotes("Updated: Follow-up required");
            em.getTransaction().commit();
            System.out.println("MedicalRecord notes updated via dirty checking.");

            // 6. Cascade Delete
            System.out.println("\n--- Step 6: Cascade Delete ---");
            em.getTransaction().begin();
            Patient pToDelete = em.find(Patient.class, patient.getId());
            Long recordId = pToDelete.getMedicalRecord().getId();
            em.remove(pToDelete);
            em.getTransaction().commit();

            MedicalRecord deletedRecord = em.find(MedicalRecord.class, recordId);
            if (deletedRecord == null) {
                System.out.println("Patient and associated MedicalRecord successfully deleted.");
            } else {
                System.out.println("Fails: MedicalRecord still exists!");
            }

        } finally {
            em.close();
            emf.close();
        }
    }
}
