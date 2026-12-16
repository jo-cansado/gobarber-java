
package com.gobarber.core.factories;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.gobarber.core.controllers.appointments.CreateAppointmentController;
import com.gobarber.core.controllers.appointments.GetAppointmentsByDayController;
import com.gobarber.core.controllers.appointments.GetAppointmentsByPeriodController;
import com.gobarber.core.controllers.appointments.GetUserAppointmentsController;
import com.gobarber.inmemory.InMemoryAppointmentRepository;
import com.gobarber.inmemory.InMemoryBarberRepository;
import com.gobarber.inmemory.InMemoryUserRepository;

class AppointmentsFactoryTest {

  @Test
  void shouldCreateAllAppointmentServicesAndControllers() {
    var module = AppointmentsFactory.make(new InMemoryAppointmentRepository(), new InMemoryBarberRepository(),
        new InMemoryUserRepository());

    assertNotNull(module.createAppointmentService());
    assertNotNull(module.getAppointmentsByDayService());
    assertNotNull(module.getAppointmentsByPeriodService());
    assertNotNull(module.getUserAppointmentsService());

    assertInstanceOf(CreateAppointmentController.class, module.createAppointmentController());
    assertInstanceOf(GetAppointmentsByDayController.class, module.getAppointmentsByDayController());
    assertInstanceOf(GetAppointmentsByPeriodController.class, module.getAppointmentsByPeriodController());
    assertInstanceOf(GetUserAppointmentsController.class, module.getUserAppointmentsController());
  }
}
