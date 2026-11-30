package edu.yeditepe.comp301.vehicle.controller;

import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.service.AppointmentService;
import org.springframework.web.bind.annotation.*;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;

import java.util.*;
import java.math.*;

@RestController
@RequestMapping("/api")
public class AppointmentController {

    private final AppointmentService s;

    public AppointmentController(AppointmentService s) {
        this.s = s;
    }

    @PostMapping("/appointments")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> createAppointment(
            @Valid @RequestBody AppointmentRequest request) {

        return appointmentResponse(s.createAppointment(request));
    }

    @GetMapping("/appointments/{id}")
    public Map<String, Object> getAppointment(@PathVariable Long id) {

        return appointmentResponse(s.getAppointment(id));
    }

    private Map<String, Object> appointmentResponse(
            ServiceAppointment appointment) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("id", appointment.getId());
        response.put("appointmentDate", appointment.getAppointmentDate());
        response.put("status", appointment.getStatus());
        response.put("estimatedTotal", appointment.getEstimatedTotal());
        response.put("customer", appointment.getCustomer());
        response.put("vehicle", appointment.getVehicle());
        response.put("items", appointment.getItems());

        return response;
    }

    @GetMapping("/customers/{id}/appointments")
    public List<ServiceAppointment> customer(@PathVariable Long id) {
        return s.byCustomer(id);
    }

    @GetMapping("/vehicles/{id}/appointments")
    public List<ServiceAppointment> vehicle(@PathVariable Long id) {
        return s.byVehicle(id);
    }

    @GetMapping("/customers/{id}/appointments/total")
    public BigDecimal total(@PathVariable Long id) {
        return s.totalForCustomer(id);
    }
}