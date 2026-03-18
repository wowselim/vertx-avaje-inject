package co.selim.vertx_avaje_inject.web;

import co.selim.vertx_avaje_inject.web.api.ErrorResponse;
import io.avaje.validation.ConstraintViolationException;
import io.vertx.core.Handler;
import io.vertx.ext.web.RoutingContext;
import jakarta.inject.Singleton;

import static co.selim.vertx_avaje_inject.web.Response.response;

@Singleton
public class ApiFailureHandler implements Handler<RoutingContext> {

  @Override
  public void handle(RoutingContext ctx) {
    if (ctx.response().ended()) {
      return;
    }

    Throwable failure = ctx.failure();
    if (failure instanceof ConstraintViolationException cve) {
      response(ctx)
        .status(400)
        .entity(new ErrorResponse(400, cve.violations().toString()))
        .send();
    } else {
      response(ctx)
        .status(500)
        .entity(new ErrorResponse(500, failure.getMessage()))
        .send();
    }
  }
}
