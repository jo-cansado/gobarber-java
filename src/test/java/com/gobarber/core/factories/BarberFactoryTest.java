
package com.gobarber.core.factories;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.gobarber.core.controllers.barbers.CreateBarberController;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;

class BarberFactoryTest {

  @Test
  void shouldCreateBarberServiceAndController() {
    var module = BarberFactory.make(new InMemoryBarberRepository(), new InMemoryUserRepository());

    assertNotNull(module.createBarberService());
    assertInstanceOf(CreateBarberController.class, module.createBarberController());
  }
}
