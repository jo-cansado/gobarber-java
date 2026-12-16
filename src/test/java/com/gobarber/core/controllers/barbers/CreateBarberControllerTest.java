
package com.gobarber.core.controllers.barbers;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.domain.entities.User;
import com.gobarber.domain.shared.AppError;
import com.gobarber.domain.shared.Either;
import com.gobarber.domain.services.barbers.CreateBarberService;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;
import com.gobarber.shared.BaseTest;
import com.gobarber.core.factories.BarberFactory;

class CreateBarberControllerTest extends BaseTest<CreateBarberController> {
  private InMemoryBarberRepository barbersRepository;
  private InMemoryUserRepository usersRepository;
  private final User.Factory userFactory = new User.Factory();

  @BeforeEach
  void setUp() {
    barbersRepository = new InMemoryBarberRepository();
    usersRepository = new InMemoryUserRepository();

    sut = BarberFactory.make(barbersRepository, usersRepository).createBarberController();
  }

  private User registerUser() {
    var userOrError = userFactory.create(new User.CreateProps(name, email, password, location));
    var user = ((Either.Right<AppError, User>) userOrError).value();
    return usersRepository.save(user);
  }

  @Test
  void shouldReturn201AndBarberResponseWhenRequestIsValid() {
    var user = registerUser();

    var request = new HttpRequest(Map.of("name", barberName, "location", barberLocation, "description", description,
        "openAtNight", "true", "openOnWeekends", "true", "userId", user.getId()));

    var response = sut.execute(request);

    assertEquals(201, response.statusCode());
    assertInstanceOf(CreateBarberService.Response.class, response.body());

    var data = (CreateBarberService.Response) response.body();

    assertEquals(barberName, data.output().name());
    assertEquals(barberLocation, data.output().location());
    assertEquals(description, data.output().description());
    assertEquals(user.getId(), data.output().userId());
    assertEquals(1, barbersRepository.items.size());
  }

  @Test
  void shouldReturn406WhenBarberNameIsInvalid() {
    var user = registerUser();

    var request = new HttpRequest(Map.of("name", invalidName, "location", barberLocation, "description", description,
        "openAtNight", "true", "openOnWeekends", "false", "userId", user.getId()));

    var response = sut.execute(request);

    assertEquals(406, response.statusCode());
    assertTrue(barbersRepository.items.isEmpty());
  }

  @Test
  void shouldReturn404WhenUserDoesNotExist() {
    var request = new HttpRequest(Map.of("name", barberName, "location", barberLocation, "description", description,
        "openAtNight", "true", "openOnWeekends", "false", "userId", "invalid-user"));

    var response = sut.execute(request);

    assertEquals(404, response.statusCode());
    assertTrue(barbersRepository.items.isEmpty());
  }
}
