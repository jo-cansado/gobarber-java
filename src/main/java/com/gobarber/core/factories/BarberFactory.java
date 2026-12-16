
package com.gobarber.core.factories;

import com.gobarber.core.controllers.barbers.CreateBarberController;
import com.gobarber.domain.interfaces.IBarberRepository;
import com.gobarber.domain.interfaces.IUserRepository;
import com.gobarber.domain.services.barbers.CreateBarberService;
import com.gobarber.domain.usecases.BarbersUsecase;
import com.gobarber.domain.usecases.UsersUsecase;

public final class BarberFactory {
  private BarberFactory() {}

  public record BarberModule(CreateBarberService createBarberService, CreateBarberController createBarberController) {}

  public static BarberModule make(IBarberRepository barbersRepository, IUserRepository usersRepository) {

    var barbersUsecase = new BarbersUsecase(barbersRepository);
    var usersUsecase = new UsersUsecase(usersRepository);

    var createBarberService = new CreateBarberService(barbersRepository, barbersUsecase, usersUsecase);

    var createBarberController = new CreateBarberController(createBarberService);

    return new BarberModule(createBarberService, createBarberController);
  }
}
