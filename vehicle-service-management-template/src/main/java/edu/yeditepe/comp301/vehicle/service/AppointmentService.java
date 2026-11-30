package edu.yeditepe.comp301.vehicle.service;

import edu.yeditepe.comp301.vehicle.client.PartsInventoryClient;
import edu.yeditepe.comp301.vehicle.entity.*;
import edu.yeditepe.comp301.vehicle.repository.*;
import org.springframework.stereotype.Service;
import edu.yeditepe.comp301.vehicle.dto.AppointmentRequest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.math.*;
import java.util.*;

@Service
public class AppointmentService {
    private final CustomerRepository customers;
    private final VehicleRepository vehicles;
    private final ServiceAppointmentRepository appointments;
    private final PartsInventoryClient inventory;

    public AppointmentService(CustomerRepository c, VehicleRepository v, ServiceAppointmentRepository a, PartsInventoryClient i) {
        customers = c;
        vehicles = v;
        appointments = a;
        inventory = i;
    } // TODO: create/retrieve appointment, validate customer/vehicle ownership, check every part remotely, calculate server-side totals and persist only if all stock checks pass.

    public List<ServiceAppointment> byCustomer(Long id) {
        return appointments.findByCustomerIdJpql(id);
    }

    public List<ServiceAppointment> byVehicle(Long id) {
        return appointments.findByVehicleOrdered(id);
    }

    public BigDecimal totalForCustomer(Long id) {
        return appointments.totalByCustomer(id);
    }

    @Transactional
    public ServiceAppointment createAppointment(AppointmentRequest r) {

        Customer customer = customers.findById(r.customerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Customer not found"));

        Vehicle vehicle = vehicles.findById(r.vehicleId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Vehicle not found"));

        if (!vehicle.getCustomer().getId().equals(customer.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vehicle does not belong to customer");
        }

        ServiceAppointment appointment = new ServiceAppointment(
                r.appointmentDate(),
                "CREATED",
                customer,
                vehicle
        );

        BigDecimal total = BigDecimal.ZERO;

        for (AppointmentRequest.ItemRequest item : r.items()) {

            PartsInventoryClient.PartResponse part =
                    inventory.getPart(item.partId());

            PartsInventoryClient.AvailabilityResponse availability =
                    inventory.checkAvailability(
                            item.partId(), item.quantity());

            if (!availability.available()) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient stock");
            }

            BigDecimal subtotal = part.unitPrice()
                    .multiply(BigDecimal.valueOf(item.quantity()));

            total = total.add(subtotal);

            AppointmentItem appointmentItem = new AppointmentItem(
                    item.description(),
                    item.partId(),
                    item.quantity(),
                    part.unitPrice()
            );

            appointment.addItem(appointmentItem);
        }

        appointment.setEstimatedTotal(total);

        return appointments.save(appointment);
    }

    @Transactional(readOnly = true)
    public ServiceAppointment getAppointment(Long id) {

        ServiceAppointment appointment = appointments.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Appointment not found"));

        appointment.getItems().size();

        return appointment;
    }
}