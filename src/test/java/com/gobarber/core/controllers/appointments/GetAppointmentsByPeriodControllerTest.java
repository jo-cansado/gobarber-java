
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
import com.gobarber.domain.services.appointments.GetAppointmentsByPeriodService;
import com.gobarber.domain.usecases.AppointmentsUsecase;
import com.gobarber.inmemory.InMemoryAppointmentRepository;

class GetAppointmentsByPeriodControllerTest {
  private InMemoryAppointmentRepository appointmentsRepository;
  private GetAppointmentsByPeriodController sut;

  @BeforeEach
  void setUp() {
    appointmentsRepository = new InMemoryAppointmentRepository();

    var service = new GetAppointmentsByPeriodService(appointmentsRepository,
        new AppointmentsUsecase(appointmentsRepository));

    sut = new GetAppointmentsByPeriodController(service);
  }

  private void createAppointment(Instant date) {
    var factory = new Appointments.Factory();
    var createdAt = Instant.parse("2024-01-01T00:00:00Z");

    var result = factory.create(new Appointments.CreateProps("barber-id", "user-id", date, createdAt, createdAt));

    var appointment = ((Either.Right<AppError, Appointments>) result).value();
    appointmentsRepository.save(appointment);
  }

  @Test
  void shouldReturnAppointmentsWithinRequestedPeriod() {
    createAppointment(Instant.parse("2024-06-03T00:00:00Z"));
    createAppointment(Instant.parse("2024-06-05T12:00:00Z"));
    createAppointment(Instant.parse("2024-06-10T00:00:00Z"));

    var response = sut.execute(new HttpRequest(Map.of("start", "2024-06-03T00:00:00Z", "end", "2024-06-10T00:00:00Z")));

    assertEquals(200, response.statusCode());

    var data = (GetAppointmentsByPeriodService.Response) response.body();
    assertEquals(2, data.output().appointments().size());
  }

  @Test
  void shouldReturnEmptyQueueWhenThereAreNoAppointmentsInPeriod() {
    var response = sut.execute(new HttpRequest(Map.of("start", "2024-06-03T00:00:00Z", "end", "2024-06-10T00:00:00Z")));

    assertEquals(200, response.statusCode());

    var data = (GetAppointmentsByPeriodService.Response) response.body();
    assertTrue(data.output().appointments().isEmpty());
  }
}
