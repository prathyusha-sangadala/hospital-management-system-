package com.example;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/patients")
public class HospitalServlet extends HttpServlet {

    private static class PatientRecord {
        final int id;
        final String patientName;
        final int age;
        final String department;
        final String doctor;
        final String appointmentDate;
        final String symptoms;
        String status;

        PatientRecord(int id, String patientName, int age, String department,
                      String doctor, String appointmentDate, String symptoms, String status) {
            this.id = id;
            this.patientName = patientName;
            this.age = age;
            this.department = department;
            this.doctor = doctor;
            this.appointmentDate = appointmentDate;
            this.symptoms = symptoms;
            this.status = status;
        }
    }

    private static final List<PatientRecord> RECORDS = new CopyOnWriteArrayList<>();
    private static final AtomicInteger ID_GEN = new AtomicInteger(5001);

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String action = req.getParameter("action");

        if ("discharge".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null) {
                try {
                    int id = Integer.parseInt(idStr);
                    for (PatientRecord r : RECORDS) {
                        if (r.id == id) {
                            r.status = "Discharged";
                            break;
                        }
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            resp.sendRedirect("patients");
            return;
        }

        if ("delete".equals(action)) {
            String idStr = req.getParameter("id");
            if (idStr != null) {
                try {
                    int id = Integer.parseInt(idStr);
                    RECORDS.removeIf(r -> r.id == id);
                } catch (NumberFormatException ignored) {
                }
            }
            resp.sendRedirect("patients");
            return;
        }

        String patientName = req.getParameter("patientName");
        String ageStr = req.getParameter("age");
        String department = req.getParameter("department");
        String doctor = req.getParameter("doctor");
        String appointmentDate = req.getParameter("appointmentDate");
        String symptoms = req.getParameter("symptoms");

        try {
            int age = Integer.parseInt(ageStr);
            if (patientName != null && !patientName.isBlank()
                    && department != null && !department.isBlank()
                    && doctor != null && !doctor.isBlank()
                    && appointmentDate != null && !appointmentDate.isBlank()
                    && age > 0) {
                RECORDS.add(new PatientRecord(
                        ID_GEN.getAndIncrement(),
                        patientName.trim(),
                        age,
                        department.trim(),
                        doctor.trim(),
                        appointmentDate.trim(),
                        (symptoms == null || symptoms.isBlank()) ? "General Checkup" : symptoms.trim(),
                        "Admitted / Active"
                ));
            }
        } catch (NumberFormatException ignored) {
        }

        resp.sendRedirect("patients");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");

        long activeCount = RECORDS.stream().filter(r -> "Admitted / Active".equals(r.status)).count();

        try (PrintWriter out = resp.getWriter()) {
            out.println("<!DOCTYPE html><html lang='en'><head><meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Hospital Patient &amp; Appointment Registry</title>");
            out.println("<style>");
            out.println("body{font-family:system-ui,-apple-system,sans-serif;background:#f1f5f9;color:#0f172a;margin:0;padding:2rem 1rem;}");
            out.println(".wrap{max-width:980px;margin:0 auto;background:#fff;padding:2rem;border-radius:12px;box-shadow:0 4px 16px rgba(0,0,0,.07);}");
            out.println(".top{display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:1rem;margin-bottom:1.25rem;}");
            out.println(".badge{background:#dbeafe;color:#1e40af;padding:.45rem .9rem;border-radius:8px;font-weight:700;font-size:.9rem;}");
            out.println("table{width:100%;border-collapse:collapse;margin-top:1rem;}");
            out.println("th,td{padding:.75rem;text-align:left;border-bottom:1px solid #e2e8f0;font-size:.92rem;}");
            out.println("th{background:#f8fafc;color:#475569;font-size:.8rem;text-transform:uppercase;}");
            out.println(".status-active{background:#dcfce7;color:#166534;padding:.25rem .6rem;border-radius:6px;font-weight:600;font-size:.8rem;}");
            out.println(".status-done{background:#e2e8f0;color:#475569;padding:.25rem .6rem;border-radius:6px;font-weight:600;font-size:.8rem;}");
            out.println(".btn{display:inline-block;background:#0284c7;color:#fff;text-decoration:none;padding:.65rem 1.2rem;border-radius:8px;font-weight:600;border:none;cursor:pointer;}");
            out.println(".btn-sm{padding:.38rem .7rem;font-size:.8rem;border-radius:6px;border:none;color:#fff;cursor:pointer;}");
            out.println(".btn-warn{background:#f59e0b;} .btn-del{background:#ef4444;}");
            out.println(".actions{display:flex;gap:.4rem;}");
            out.println("</style></head><body><div class='wrap'>");
            out.println("<div class='top'><h2>Hospital Patient &amp; Appointment Dashboard</h2>");
            out.println("<div class='badge'>Active Patients: " + activeCount + " / Total: " + RECORDS.size() + "</div></div>");

            if (RECORDS.isEmpty()) {
                out.println("<p style='color:#64748b;'>No patient records registered yet. Register a patient appointment to view the live registry.</p>");
            } else {
                out.println("<table><thead><tr><th>Patient ID</th><th>Name</th><th>Age</th><th>Department</th><th>Doctor</th><th>Date</th><th>Reason</th><th>Status</th><th>Actions</th></tr></thead><tbody>");
                for (PatientRecord r : RECORDS) {
                    boolean isActive = "Admitted / Active".equals(r.status);
                    String statusClass = isActive ? "status-active" : "status-done";
                    out.printf("<tr><td>#P-%d</td><td><strong>%s</strong></td><td>%d</td><td>%s</td><td>%s</td><td>%s</td><td>%s</td><td><span class='%s'>%s</span></td>",
                            r.id, escapeHtml(r.patientName), r.age, escapeHtml(r.department),
                            escapeHtml(r.doctor), escapeHtml(r.appointmentDate), escapeHtml(r.symptoms),
                            statusClass, escapeHtml(r.status));
                    out.println("<td><div class='actions'>");
                    if (isActive) {
                        out.println("<form action='patients' method='post' style='margin:0;'>"
                                + "<input type='hidden' name='action' value='discharge'>"
                                + "<input type='hidden' name='id' value='" + r.id + "'>"
                                + "<button class='btn-sm btn-warn' type='submit'>Discharge</button></form>");
                    }
                    out.println("<form action='patients' method='post' style='margin:0;'>"
                            + "<input type='hidden' name='action' value='delete'>"
                            + "<input type='hidden' name='id' value='" + r.id + "'>"
                            + "<button class='btn-sm btn-del' type='submit'>Remove</button></form>");
                    out.println("</div></td></tr>");
                }
                out.println("</tbody></table>");
            }

            out.println("<div style='margin-top:1.5rem;'><a class='btn' href='index.html'>+ Register New Patient</a></div>");
            out.println("</div></body></html>");
        }
    }

    private String escapeHtml(String input) {
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;");
    }
}
