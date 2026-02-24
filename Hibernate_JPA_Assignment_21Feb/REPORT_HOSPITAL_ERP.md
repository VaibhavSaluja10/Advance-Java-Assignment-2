# Hospital ERP — Hibernate JPA Mapping Assignment Report

## Task 1: Patient → MedicalRecord (Unidirectional One-to-One)

### Schema Diagram
```text
Table: patients
+----------------+--------------+------+-----+---------+----------------+
| Field          | Type         | Null | Key | Default | Extra          |
+----------------+--------------+------+-----+---------+----------------+
| id             | bigint       | NO   | PRI | NULL    | auto_increment |
| name           | varchar(255) | YES  |     | NULL    |                |
| dob            | date         | YES  |     | NULL    |                |
| blood_group    | varchar(255) | YES  |     | NULL    |                |
| phone          | varchar(255) | YES  |     | NULL    |                |
| med_record_id  | bigint       | YES  | MUL | NULL    | FK reference   |
+----------------+--------------+------+-----+---------+----------------+

Table: medical_records
+-------------+--------------+------+-----+---------+----------------+
| Field       | Type         | Null | Key | Default | Extra          |
+-------------+--------------+------+-----+---------+----------------+
| id          | bigint       | NO   | PRI | NULL    | auto_increment |
| record_date | date         | YES  |     | NULL    |                |
| diagnosis   | varchar(255) | YES  |     | NULL    |                |
| notes       | varchar(255) | YES  |     | NULL    |                |
+-------------+--------------+------+-----+---------+----------------+
```

### Explanation
This relationship is **unidirectional** because the `Patient` entity contains a reference to `MedicalRecord`, but `MedicalRecord` does not contain any reference back to `Patient`. The foreign key (`med_record_id`) resides in the `patients` table. 

**Why Unidirectional?**
In many healthcare systems, a medical record is a standalone clinical document. While a patient "owns" it, the record itself doesn't necessarily need to know which patient it belongs to for auditing or archive purposes. From a JPA perspective, this simplifies the code by removing the need for a back-reference.

**Making it Bidirectional:**
To make it bidirectional, we would add a `@OneToOne(mappedBy = "medicalRecord") private Patient patient;` field in the `MedicalRecord` class. This would allow `record.getPatient()` navigation but would require careful management of both sides of the relationship in the Java code.

---

## Task 2: Department ↔ Doctor (Bidirectional One-to-Many)

### Schema Diagram
```text
Table: departments
+------------------+--------------+------+-----+---------+----------------+
| Field            | Type         | Null | Key | Default | Extra          |
+------------------+--------------+------+-----+---------+----------------+
| id               | bigint       | NO   | PRI | NULL    | auto_increment |
| name             | varchar(255) | YES  |     | NULL    |                |
| location         | varchar(255) | YES  |     | NULL    |                |
| head_doctor_name | varchar(255) | YES  |     | NULL    |                |
+------------------+--------------+------+-----+---------+----------------+

Table: doctors
+-----------------+--------------+------+-----+---------+----------------+
| Field           | Type         | Null | Key | Default | Extra          |
+-----------------+--------------+------+-----+---------+----------------+
| id              | bigint       | NO   | PRI | NULL    | auto_increment |
| name            | varchar(255) | YES  |     | NULL    |                |
| specialization  | varchar(255) | YES  |     | NULL    |                |
| license_no      | varchar(255) | YES  |     | NULL    |                |
| department_id   | bigint       | YES  | MUL | NULL    | FK reference   |
+-----------------+--------------+------+-----+---------+----------------+
```

### Schema & Owners
*   **FK Owner:** `Doctor` (contains `department_id`)
*   **Inverse Side:** `Department` (uses `mappedBy`)

**mappedBy Explanation:**
The `mappedBy` attribute in `Department` tells Hibernate that the `Doctor` entity is the "owner" of the relationship and manages the foreign key. Without `mappedBy`, Hibernate would try to create a join table, which is inefficient for 1:N.

**Importance of Helper Methods:**
Methods like `addDoctor(Doctor d)` are critical. They ensure that when a doctor is added to a department's list, the doctor's department reference is also updated. Without this, the Java objects would be out of sync with the database state.

---

## Task 3: Doctor → Appointment (Unidirectional One-to-Many)

### Schema Diagram
```text
Table: appointments
+-----------------+---------------+------+-----+---------+----------------+
| Field           | Type          | Null | Key | Default | Extra          |
+-----------------+---------------+------+-----+---------+----------------+
| id              | bigint        | NO   | PRI | NULL    | auto_increment |
| appoint_date    | datetime(6)   | YES  |     | NULL    |                |
| status          | varchar(255)  | YES  |     | NULL    |                |
| reason          | varchar(255)  | YES  |     | NULL    |                |
| doctor_id       | bigint        | YES  | MUL | NULL    | FK reference   |
| prescription_id | bigint        | YES  | MUL | NULL    | FK reference   |
+-----------------+---------------+------+-----+---------+----------------+
```

### Comparison: Uni vs Bi 1:N
*   **Uni 1:N (Task 3):** Uses `@JoinColumn` on the collection in the Parent (`Doctor`). The FK is in the child table (`appointments`), but the Child entity has no `Doctor` field.
*   **Bi 1:N (Task 2):** Uses `@ManyToOne` in the Child and `mappedBy` in the Parent.

**Scenario for Uni 1:N:** 
Useful for "Log" or "History" entities where you want a list of events (like Appointments) but don't want the event itself to be cluttered with back-references or logic related to the parent.

---

## Task 4: Appointment → Prescription (Unidirectional One-to-One)

### Schema Diagram
```text
Table: prescriptions
+-------------+--------------+------+-----+---------+----------------+
| Field       | Type         | Null | Key | Default | Extra          |
+-------------+--------------+------+-----+---------+----------------+
| id          | bigint       | NO   | PRI | NULL    | auto_increment |
| medicines   | varchar(255) | YES  |     | NULL    |                |
| dosage      | varchar(255) | YES  |     | NULL    |                |
| issued_date | date         | YES  |     | NULL    |                |
| is_active   | bit(1)       | NO   |     | NULL    |                |
+-------------+--------------+------+-----+---------+----------------+
```

### Optional vs Mandatory
*   **optional = true (Default):** The FK column can be NULL. SQL: `prescription_id BIGINT NULL`.
*   **optional = false:** The FK column is NOT NULL. SQL: `prescription_id BIGINT NOT NULL`.

**Clinical Scenario:**
A prescription should be **optional** for a "General Checkup" appointment where no medicine is needed. However, it should be **mandatory** for a "Pharmacy Pickup" or "Chemotherapy Session" appointment.

---

## Task 5: Doctor ↔ Patient (Bidirectional Many-to-Many)

### Schema Diagram (Join Table)
```text
Table: patient_doctors
+------------+--------+------+-----+---------+-------+
| Field      | Type   | Null | Key | Default | Extra |
+------------+--------+------+-----+---------+-------+
| doctor_id  | bigint | NO   | MUL | NULL    | FK    |
| patient_id | bigint | NO   | MUL | NULL    | FK    |
+------------+--------+------+-----+---------+-------+
```

### Cascade Dangers
Using `CascadeType.REMOVE` (or `ALL`) on a Many-to-Many relationship is extremely dangerous. If you delete a `Doctor`, Hibernate would attempt to delete all `Patients` associated with that doctor. In a real hospital, discharging a doctor should **never** delete the patients!

### Joining Table Entity
We use a simple `@JoinTable` (`patient_doctors`) because we only need to map the association. If we needed to track extra data (e.g., `appointmentDate` or `treatmentCost` specifically for that link), we would promote the join table to a full `@Entity` with `@ManyToOne` references to both sides.

### LazyInitializationException fix
By using `JOIN FETCH` in JPQL (e.g., `SELECT d FROM Doctor d JOIN FETCH d.patients`), we tell Hibernate to load the associated patients in the same initial SQL query, preventing the exception when the session is closed later.
