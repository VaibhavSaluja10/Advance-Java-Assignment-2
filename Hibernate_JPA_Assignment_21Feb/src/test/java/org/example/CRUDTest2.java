package org.example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.example.entity.Department;
import org.example.entity.Doctor;

import java.util.List;

public class CRUDTest2 {
    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("dev");
        EntityManager em = emf.createEntityManager();

        try {
            System.out.println("--- Step 4: Persist Departments and Doctors ---");
            em.getTransaction().begin();

            Department cardio = new Department();
            cardio.setName("Cardiology");
            cardio.setLocation("Block A, New Delhi");
            cardio.setHeadDoctorName("Dr. Iyer");

            Department neuro = new Department();
            neuro.setName("Neurology");
            neuro.setLocation("Block B, Mumbai");
            neuro.setHeadDoctorName("Dr. Reddy");

            Doctor d1 = new Doctor();
            d1.setName("Dr. Rajesh Khanna");
            d1.setSpecialization("Heart Surgeon");
            Doctor d2 = new Doctor();
            d2.setName("Dr. Sneha Patil");
            d2.setSpecialization("Cardiologist");
            Doctor d3 = new Doctor();
            d3.setName("Dr. Amit Trivedi");
            d3.setSpecialization("Neuro Surgeon");
            Doctor d4 = new Doctor();
            d4.setName("Dr. Pooja Deshmukh");
            d4.setSpecialization("Neurologist");

            cardio.addDoctor(d1);
            cardio.addDoctor(d2);
            neuro.addDoctor(d3);
            neuro.addDoctor(d4);

            em.persist(cardio);
            em.persist(neuro);
            em.getTransaction().commit();

            System.out.println("\n--- Step 5: Navigate Both Ways ---");
            em.clear();
            Department fetchedCardio = em.find(Department.class, cardio.getId());
            System.out.println("Department: " + fetchedCardio.getName());
            fetchedCardio.getDoctors().forEach(d -> System.out.println(" - Doctor: " + d.getName()));

            Doctor fetchedD1 = em.find(Doctor.class, d1.getId());
            System.out.println(
                    "Doctor: " + fetchedD1.getName() + " works in Dept: " + fetchedD1.getDepartment().getName());

            System.out.println("\n--- Step 6: Transfer Doctor Dr. Rajesh Khanna to Neurology ---");
            em.getTransaction().begin();
            Doctor smith = em.find(Doctor.class, d1.getId());
            Department oldDept = smith.getDepartment();
            Department newDept = em.find(Department.class, neuro.getId());

            oldDept.removeDoctor(smith);
            newDept.addDoctor(smith);

            em.getTransaction().commit();
            System.out.println("Dr. Rajesh Khanna transferred to Neurology.");

            System.out.println("\n--- Step 7: JPQL Query Cardiology Doctors ---");
            List<Doctor> cardioDoctors = em.createQuery(
                    "SELECT d FROM Doctor d WHERE d.department.name = :dname", Doctor.class)
                    .setParameter("dname", "Cardiology")
                    .getResultList();

            cardioDoctors.forEach(d -> System.out.println("Cardiology Doctor: " + d.getName()));

        } finally {
            em.close();
            emf.close();
        }
    }
}
