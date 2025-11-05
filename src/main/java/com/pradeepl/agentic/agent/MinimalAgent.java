package com.pradeepl.agentic.agent;

import akka.javasdk.agent.Agent;
import akka.javasdk.annotations.Component;
import java.util.ArrayList;
import java.util.List;

/**
 * Minimal Autonomous Agent using Akka SDK Agent abstraction.
 *
 * Unlike the reactive copilot which waits for each prompt and returns a single response,
 * this autonomous agent receives a goal and uses the LLM to autonomously plan and execute
 * a multi-step Observe-Think-Act loop.
 *
 * Key Difference: The LLM acts as the "brain" to create a complete autonomous execution plan.
 */
@Component(id = "minimal-agent")
public class MinimalAgent extends Agent {

  /**
   * Agent state that persists across iterations
   */
  public static class AgentState {
    public String goal;
    public List<String> memory;
    public int currentStep;
    public int maxSteps;
    public boolean completed;

    public AgentState() {
      this.memory = new ArrayList<>();
      this.currentStep = 0;
      this.maxSteps = 5;
      this.completed = false;
    }

    public AgentState(String goal, int maxSteps) {
      this.goal = goal;
      this.memory = new ArrayList<>();
      this.currentStep = 0;
      this.maxSteps = maxSteps;
      this.completed = false;
    }
  }

  /**
   * Initialize the agent with a goal. This starts the autonomous loop.
   * This is the ONLY public method - Akka SDK Agents require exactly one public Effect method.
   *
   * The LLM is instructed to act as an autonomous agent planner that creates a complete
   * 5-step Observe-Think-Act execution plan to achieve the goal.
   *
   * @param goal The objective the agent should autonomously work toward
   * @return The agent's LLM-generated autonomous execution plan
   */
  public Effect<String> executeGoal(String goal) {
    // Build system message that instructs the LLM to act as an autonomous agent planner
    String systemPrompt = """
      You are an autonomous AI agent planner. You will receive a GOAL and must create a detailed 5-step plan
      to achieve it using the Observe-Think-Act pattern.

      For each of the 5 steps, provide:
      1. OBSERVE: What you observe/know at this step
      2. THINK: Your reasoning and which tool to use (search, knowledge_base, verify, synthesize, or finalize)
      3. ACT: The specific action to take

      Format your response as:
      Step 1:
      OBSERVE: [observation]
      THINK: [reasoning and tool selection]
      ACT: [specific action]

      Step 2:
      OBSERVE: [observation]
      THINK: [reasoning and tool selection]
      ACT: [specific action]

      ... (continue for all 5 steps)

      Be specific and make each step build on the previous ones.
      """;

    String userPrompt = "GOAL: " + goal + "\n\nCreate a detailed 5-step autonomous execution plan to achieve this goal.";

    // Call LLM to generate the complete autonomous execution plan
    return effects()
      .systemMessage(systemPrompt)
      .userMessage(userPrompt)
      .thenReply();
  }
}
