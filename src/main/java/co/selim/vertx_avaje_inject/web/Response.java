package co.selim.vertx_avaje_inject.web;

import io.avaje.jsonb.Jsonb;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.http.Cookie;
import io.vertx.core.http.HttpHeaders;
import io.vertx.core.http.HttpServerResponse;
import io.vertx.ext.web.RoutingContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Response {

  private static final CharSequence APPLICATION_JSON = HttpHeaders.createOptimized("application/json; charset=utf-8");
  private static final CharSequence TEXT_PLAIN = HttpHeaders.createOptimized("text/plain; charset=utf-8");

  private final RoutingContext routingContext;
  private int statusCode = 200;
  private Object entity;
  private CharSequence contentType;
  private final Map<CharSequence, CharSequence> headers = new HashMap<>();
  private final List<Cookie> cookies = new ArrayList<>();

  private Response(RoutingContext routingContext) {
    this.routingContext = routingContext;
  }

  public static Response response(RoutingContext routingContext) {
    return new Response(routingContext);
  }

  public Response status(int statusCode) {
    this.statusCode = statusCode;
    return this;
  }

  public Response entity(Object entity) {
    this.entity = entity;
    return this;
  }

  public Response contentType(CharSequence contentType) {
    this.contentType = contentType;
    return this;
  }

  public Response header(CharSequence name, CharSequence value) {
    headers.put(name, value);
    return this;
  }

  public Response cookie(Cookie cookie) {
    cookies.add(cookie);
    return this;
  }

  public void send() {
    HttpServerResponse response = routingContext.response();

    response.setStatusCode(statusCode);

    headers.forEach(response::putHeader);
    cookies.forEach(response::addCookie);

    if (entity == null) {
      response.end();
      return;
    }

    if (contentType == null) {
      if (entity instanceof String) {
        contentType = TEXT_PLAIN;
      } else {
        contentType = APPLICATION_JSON;
      }
    }

    response.putHeader(HttpHeaders.CONTENT_TYPE, contentType);

    if (entity instanceof String) {
      response.end((String) entity);
    } else if (entity instanceof byte[] bytes) {
      response.end(Buffer.buffer(bytes));
    } else if (APPLICATION_JSON.equals(contentType)) {
      response.end(Jsonb.instance().toJson(entity));
    } else {
      response.end(entity.toString());
    }
  }
}
