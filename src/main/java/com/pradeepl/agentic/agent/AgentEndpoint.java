package com.pradeepl.agentic.agent;

import akka.javasdk.annotations.Acl;
import akka.javasdk.annotations.http.HttpEndpoint;
import akka.javasdk.annotations.http.Post;
import akka.javasdk.client.ComponentClient;

@Acl(allow = @Acl.Matcher(principal = Acl.Principal.INTERNET))
@HttpEndpoint("/agent")
public class AgentEndpoint {

  public record GoalRequest(String goal) {}

  private final ComponentClient client;

  public AgentEndpoint(ComponentClient client) {
    this.client = client;
  }

  /**
   * Execute a goal with default settings (5 steps)
   */
  @Post("/execute")
  public String executeGoal(GoalRequest req) {
    return client.forAgent()
      .inSession("autonomous-session")
      .method(MinimalAgent::executeGoal)
      .invoke(req.goal());
  }
}
