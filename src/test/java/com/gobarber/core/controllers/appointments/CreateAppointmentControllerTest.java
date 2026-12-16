
package com.gobarber.core.controllers.appointments;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.domain.entities.Barber;
import com.gobarber.domain.entities.User;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.services.appointments.CreateAppointmentService;
import com.gobarber.inmemory.InMemoryAppointmentRepository;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.shared.BaseTest;
import com.gobarber.core.factories.AppointmentsFactory;

class CreateAppointmentControllerTest extends BaseTest<CreateAppointmentController> {
  private InMemoryAppointmentRepository appointmentsRepository;
  private InMemoryBarberRepository barbersRepository;
  private InMemoryUserRepository usersRepository;

  private final User.Factory userFactory = new User.Factory();
  private final Barber.Factory barberFactory = new Barber.Factory();

  @BeforeEach
  void setUp() {
    appointmentsRepository = new InMemoryAppointmentRepository();
    barbersRepository = new InMemoryBarberRepository();
    usersRepository = new InMemoryUserRepository();

    sut = AppointmentsFactory.make(appointmentsRepository, barbersRepository, usersRepository)
        .createAppointmentController();
  }

  private User registerUser() {
    var userOrError = userFactory.create(new User.CreateProps(name, email, password, location));
    var user = ((Either.Right<AppError, User>) userOrError).value();
    return usersRepository.save(user);
  }

  private Barber registerBarber(String ownerUserId) {
    var barberOrError = barberFactory
        .create(new Barber.CreateProps(barberName, barberLocation, description, true, true, ownerUserId));
    var barber = ((Either.Right<AppError, Barber>) barberOrError).value();
    return barbersRepository.save(barber);
  }

  @Test
  void shouldReturn201AndAppointmentResponseWhenRequestIsValid() {
    var user = registerUser();
    var barber = registerBarber(user.getId());
    var solicitedDate = Instant.now().plus(1, ChronoUnit.DAYS);

    var request = new HttpRequest(
        Map.of("barberId", barber.getId(), "userId", user.getId(), "solicitedDate", solicitedDate.toString()));

    var response = sut.execute(request);

    assertEquals(201, response.statusCode());
    assertInstanceOf(CreateAppointmentService.Response.class, response.body());

    var data = (CreateAppointmentService.Response) response.body();

    assertEquals(barber.getId(), data.output().barberId());
    assertEquals(user.getId(), data.output().userId());
    assertEquals(solicitedDate, data.output().solicitedDate());
    assertEquals(1, appointmentsRepository.items.size());
  }

  @Test
  void shouldReturn406WhenSolicitedDateIsInThePast() {
    var user = registerUser();
    var barber = registerBarber(user.getId());
    var pastDate = Instant.now().minus(1, ChronoUnit.DAYS);

    var request = new HttpRequest(
        Map.of("barberId", barber.getId(), "userId", user.getId(), "solicitedDate", pastDate.toString()));

    var response = sut.execute(request);

    assertEquals(406, response.statusCode());
    assertTrue(appointmentsRepository.items.isEmpty());
  }

  @Test
  void shouldReturn404WhenBarberDoesNotExist() {
    var user = registerUser();
    var solicitedDate = Instant.now().plus(1, ChronoUnit.DAYS);

    var request = new HttpRequest(
        Map.of("barberId", "invalid-barber", "userId", user.getId(), "solicitedDate", solicitedDate.toString()));

    var response = sut.execute(request);

    assertEquals(404, response.statusCode());
    assertTrue(appointmentsRepository.items.isEmpty());
  }
}
