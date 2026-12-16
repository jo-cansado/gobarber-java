
package com.gobarber.core.controllers.appointments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.domain.entities.Appointments;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.services.appointments.GetUserAppointmentsService;
import com.gobarber.domain.usecases.AppointmentsUsecase;
import com.gobarber.inmemory.InMemoryAppointmentRepository;

class GetUserAppointmentsControllerTest {
  private InMemoryAppointmentRepository appointmentsRepository;
  private GetUserAppointmentsController sut;

  @BeforeEach
  void setUp() {
    appointmentsRepository = new InMemoryAppointmentRepository();

    var service = new GetUserAppointmentsService(appointmentsRepository,
        new AppointmentsUsecase(appointmentsRepository));

    sut = new GetUserAppointmentsController(service);
  }

  private void createAppointment(String userId, Instant date) {
    var factory = new Appointments.Factory();
    var createdAt = Instant.parse("2024-01-01T00:00:00Z");

    var result = factory.create(new Appointments.CreateProps("barber-id", userId, date, createdAt, createdAt));

    var appointment = ((Either.Right<AppError, Appointments>) result).value();
    appointmentsRepository.save(appointment);
  }

  @Test
  void shouldReturnOnlyAppointmentsFromRequestedUser() {
    createAppointment("user-id", Instant.parse("2024-06-03T12:00:00Z"));
    createAppointment("user-id", Instant.parse("2024-06-04T12:00:00Z"));
    createAppointment("another-user", Instant.parse("2024-06-03T12:00:00Z"));

    var response = sut.execute(new HttpRequest(Map.of("userId", "user-id")));

    assertEquals(200, response.statusCode());

    var data = (GetUserAppointmentsService.Response) response.body();
    var appointments = data.output().appointments();

    assertEquals(2, appointments.size());
    assertTrue(appointments.stream().allMatch(appointment -> appointment.userId.equals("user-id")));
  }

  @Test
  void shouldReturnEmptyCollectionWhenUserHasNoAppointments() {
    var response = sut.execute(new HttpRequest(Map.of("userId", "user-id")));

    assertEquals(200, response.statusCode());

    var data = (GetUserAppointmentsService.Response) response.body();
    assertTrue(data.output().appointments().isEmpty());
  }
}
