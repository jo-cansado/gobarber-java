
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
import com.gobarber.inmemory.InMemoryAppointmentRepository;
import com.gobarber.domain.usecases.AppointmentsUsecase;
import com.gobarber.domain.services.appointments.GetAppointmentsByDayService;

class GetAppointmentsByDayControllerTest {
  private InMemoryAppointmentRepository appointmentsRepository;
  private GetAppointmentsByDayController sut;

  @BeforeEach
  void setUp() {
    appointmentsRepository = new InMemoryAppointmentRepository();

    var service = new GetAppointmentsByDayService(appointmentsRepository,
        new AppointmentsUsecase(appointmentsRepository));

    sut = new GetAppointmentsByDayController(service);
  }

  private void createAppointment(String userId, Instant date) {
    var factory = new Appointments.Factory();

    var createdAt = Instant.parse("2024-01-01T00:00:00Z");

    var result = factory.create(new Appointments.CreateProps("barber-id", userId, date, createdAt, createdAt));

    var appointment = ((Either.Right<AppError, Appointments>) result).value();
    appointmentsRepository.save(appointment);
  }

  @Test
  void shouldReturnAppointmentsFromRequestedDay() {
    createAppointment("user-id", Instant.parse("2024-06-03T12:00:00Z"));
    createAppointment("user-id", Instant.parse("2024-06-04T02:00:00Z"));
    createAppointment("user-id", Instant.parse("2024-06-04T03:00:00Z"));

    var response = sut.execute(new HttpRequest(Map.of("day", "2024-06-03")));

    assertEquals(200, response.statusCode());

    var data = (GetAppointmentsByDayService.Response) response.body();
    assertEquals(2, data.output().appointments().size());
  }

  @Test
  void shouldReturnEmptyListWhenThereAreNoAppointments() {
    var response = sut.execute(new HttpRequest(Map.of("day", "2024-06-03")));

    assertEquals(200, response.statusCode());

    var data = (GetAppointmentsByDayService.Response) response.body();
    assertTrue(data.output().appointments().isEmpty());
  }
}
