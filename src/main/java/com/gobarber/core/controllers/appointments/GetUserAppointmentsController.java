
package com.gobarber.core.controllers.appointments;

import java.util.Map;

import com.gobarber.app.ports.HttpRequest;
import com.gobarber.app.ports.HttpResponse;
import com.gobarber.core.bases.Controller;
import com.gobarber.domain.services.appointments.GetUserAppointmentsService;
import com.gobarber.domain.shared.AppError;

public class GetUserAppointmentsController extends Controller<GetUserAppointmentsService> {
  public GetUserAppointmentsController(GetUserAppointmentsService service) {
    super(service);
  }

  @Override
  public HttpResponse execute(HttpRequest request) {
    try {
      var serviceRequest = new GetUserAppointmentsService.Request(request.body().get("userId"));

      var result = this.service.handle(serviceRequest);

      return this.evaluate(result, 200);
    } catch (AppError error) {
      return HttpResponse.status(error.status, Map.of("error", error.getMessage()));
    } catch (Exception exception) {
      return HttpResponse.status(500, Map.of("error", "Internal Server Error"));
    }
  }
}
