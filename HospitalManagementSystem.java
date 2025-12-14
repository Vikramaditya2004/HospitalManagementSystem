package HospitalManagementSystem;

import java.sql.*;
import java.util.Date;
import java.util.Scanner;

public class HospitalManagementSystem {
    private static final String url = "jdbc:mysql://127.0.0.1:3306/hospital";
    private static final String username = "root";
    private static final String password = "2171";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        Scanner scanner = new Scanner(System.in);
        try {
            Connection connection = DriverManager.getConnection(url,username,password);
            Patient patient = new Patient(connection, scanner);
            Doctor doctor = new Doctor(connection);
            while (true){
                System.out.println("HOSPITAL MANAGEMENT SYSTEM");
                System.out.println("1. Add Patient");
                System.out.println("2. View Patients");
                System.out.println("3. View Doctors");
                System.out.println("4. Book Appoinment");
                System.out.println("5. Exit");
                System.out.print("Enter Your Choice: ");
                int choice = scanner.nextInt();
                switch (choice){
                    case 1:
                        //add patients
                        patient.addpatient();
                        System.out.println();
                        break;
                    case 2:
                        //view patients
                        patient.viewpatient();
                        System.out.println();
                        break;
                    case 3:
                        //view doctors
                        doctor.viewdoctor();
                        System.out.println();
                        break;
                    case 4:
                        //book appoinment
                        bookAppoinment(patient,doctor,connection,scanner);
                        System.out.println();
                        break;
                    case 5:
                        System.out.println("Thankyou for using Hospital Management System...");
                        return;
                    default:
                        System.out.println("Enter Valid Choice!!!");
                }
            }

        }catch (SQLException e){
           e.printStackTrace();
        }
    }
    public static void bookAppoinment(Patient patient, Doctor doctor, Connection connection, Scanner scanner){
        System.out.print("Enter patient id: ");
        int patientid = scanner.nextInt();
        System.out.print("Enter doctor id: ");
        int doctorid = scanner.nextInt();
        System.out.print("Enter appoinment date(YYYY-MM-DD): ");
        String appoinmentdate = scanner.next();
        if (patient.GetpatientById(patientid) && doctor.GetdoctorById(doctorid)){
            if (cheakdoctorsavaliability(doctorid, appoinmentdate, connection)){
                String appoinmentquery = "INSERT INTO appointments (patient_id, doctor_id, appoinment_date) VALUES (?, ?, ?)";
                try {
                    PreparedStatement preparedStatement = connection.prepareStatement(appoinmentquery);
                    preparedStatement.setInt(1,patientid);
                    preparedStatement.setInt(2,doctorid);
                    preparedStatement.setString(3,appoinmentdate);
                    int rowsaffected = preparedStatement.executeUpdate();
                    if (rowsaffected>0){
                        System.out.println("Appointment Booked...");
                    } else {
                        System.out.println("Failed to Book Appointment!!!");
                    }
                }catch (SQLException e){
                    e.printStackTrace();
                }
            }
        } else {
            System.out.println("Either patient or doctor doesn't exist!!!");
        }
    }
    public static boolean cheakdoctorsavaliability(int doctorid, String appointmentdate, Connection connection){
        String query = "SELECT COUNT(*) FROM appointments WHERE doctor_id = ? AND appoinment_date = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1, doctorid);
            preparedStatement.setString(2, appointmentdate);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int count = resultSet.getInt(1);
                if (count == 0) {
                    return true;
                } else {
                    return false;
                }
            }
        } catch (SQLException e){
            e.printStackTrace();
        }
        return false;
    }
}

