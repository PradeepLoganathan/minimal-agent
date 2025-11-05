# Minimal Autonomous Agent

A minimal implementation of an autonomous AI agent using Akka SDK Agent abstraction with **real LLM integration**. This demonstrates how an LLM acts as the "brain" to autonomously plan and execute multi-step tasks.

## Overview

This project shows how to build an autonomous agent using Akka SDK that:

- **Receives a goal once** and uses the LLM to autonomously plan execution
- **LLM acts as the reasoning engine** - generates a complete Observe-Think-Act execution plan
- **Same framework as SimpleCopilot** - both use Akka SDK Agent, but with different control flows
- **Demonstrates goal-driven autonomy** - the LLM breaks down the goal into multiple steps

## Key Difference from Reactive Copilot

Both the [Simple Copilot](https://github.com/PradeepLoganathan/simple-copilot) and this Autonomous Agent use the same **Akka SDK Agent abstraction**:

| Aspect | Reactive Copilot | Autonomous Agent |
|--------|-----------------|------------------|
| **LLM Role** | Answer questions | Plan autonomous execution |
| **Input** | Single prompt | Goal statement |
| **Output** | Single response | Multi-step execution plan |
| **Control Flow** | Request → Response | Goal → LLM Plans → 5-step output |
| **Autonomy** | User-driven | LLM-driven |

**Simple Copilot** (SimpleCopilot.java):
```java
public Effect<String> ask(String prompt) {
    return effects()
      .systemMessage("You are a helpful AI assistant.")
      .userMessage(prompt)
      .thenReply();
}
```

**Autonomous Agent** (MinimalAgent.java):
```java
public Effect<String> executeGoal(String goal) {
    return effects()
      .systemMessage("You are an autonomous AI agent planner...")  // Instructs LLM to plan
      .userMessage("GOAL: " + goal + "\\nCreate a 5-step plan...")
      .thenReply();  // LLM returns autonomous execution plan
}
```

## How It Works

### 1. User Provides a Goal
```bash
curl -X POST http://localhost:9000/agent/execute \
  -H "Content-Type: application/json" \
  -d '{"goal": "Research and create a guide on building autonomous AI agents"}'
```

### 2. LLM Plans Autonomously

The system prompt instructs the LLM to act as an autonomous agent planner:

```
You are an autonomous AI agent planner. Create a detailed 5-step plan
using the Observe-Think-Act pattern.

For each step:
- OBSERVE: What you observe/know at this step
- THINK: Your reasoning and which tool to use
- ACT: The specific action to take
```

### 3. LLM Returns Execution Plan

The LLM autonomously generates:

```
Step 1:
OBSERVE: Initial analysis - goal requires breaking down research into components
THINK: Use search tool to gather foundational knowledge about autonomous agents
ACT: Execute search for "autonomous AI agent architectures and patterns"

Step 2:
OBSERVE: Search results contain 5 relevant papers on agent architectures
THINK: Query knowledge base to cross-reference with existing agent frameworks
ACT: Query for "ReAct, AutoGPT, LangChain agent patterns"

Step 3:
...
```

## Running the Agent

### Prerequisites

- JDK 21 or later
- Maven 3.6+
- **OpenAI API Key**

### Setup

1. Set your OpenAI API key:
```bash
export OPENAI_API_KEY=your-key-here
```

2. Build and run:
```bash
mvn clean compile exec:java
```

### Test

```bash
curl -X POST http://localhost:9000/agent/execute \
  -H "Content-Type: application/json" \
  -d '{"goal": "Create a step-by-step plan to implement an autonomous AI agent"}'
```

### Example Output

The LLM will generate a structured 5-step plan like:

```
Step 1:
OBSERVE: Starting with goal analysis - need to decompose implementation into phases
THINK: Use search tool to find architectural patterns for autonomous agents
ACT: Search for "autonomous agent architecture patterns ActorModel ReAct"

Step 2:
OBSERVE: Found 3 relevant architectural approaches: ReAct, AutoGPT, Actor-based
THINK: Query knowledge base for implementation details of each pattern
ACT: Query "ReAct pattern implementation" and "Actor model for agents"

Step 3:
OBSERVE: Knowledge base returned implementation examples and best practices
THINK: Verify which pattern best fits our requirements using comparison tool
ACT: Compare patterns based on: scalability, tool integration, state management

Step 4:
OBSERVE: Actor model scores highest for our requirements (distributed, stateful)
THINK: Synthesize findings into structured implementation guide
ACT: Create outline: 1) Architecture 2) State Management 3) Tool Integration

Step 5:
OBSERVE: Complete outline with all key components identified
THINK: Finalize by adding code examples and deployment considerations
ACT: Generate comprehensive guide with Akka SDK code samples
```

## Implementation Details

### Why This Approach?

This implementation demonstrates **LLM-powered autonomous planning** while keeping the code minimal:

✅ **Real LLM Integration** - Uses Akka SDK's `effects()` API to call OpenAI
✅ **Autonomous Behavior** - LLM generates the full execution plan without human prompts
✅ **Same Framework** - Direct comparison with SimpleCopilot
✅ **Educational** - Shows how LLM acts as the "reasoning engine"

### Production Considerations

For a fully autonomous agent that executes tools in real-time, you would:

1. **Parse LLM Plan** - Extract each OBSERVE/THINK/ACT step
2. **Execute Tools** - Call actual APIs, databases, search engines
3. **Iterate** - Feed tool results back to LLM for next step (requires async workflows)
4. **State Management** - Use Akka SDK's persistence for long-running tasks

Example production architecture:
```
Goal → LLM Plans Step 1 → Execute Tools → Feed Results →
       LLM Plans Step 2 → Execute Tools → Feed Results → ...
```

This requires workflow orchestration (Akka Workflows, Temporal, etc.) beyond this minimal example.

## Architecture

```
MinimalAgent (extends Agent)
├── executeGoal(String goal) → Entry point
│   ├── Builds system prompt (instructs LLM to plan autonomously)
│   ├── Builds user prompt (provides goal)
│   └── Calls effects().systemMessage().userMessage().thenReply()
│
└── LLM Response → 5-step Observe-Think-Act execution plan
```

## Related Resources

- [Blog Post: Agentic AI - From Copilots to Agents](https://pradeeploganathan.com/blog/agentic-ai/agentic-ai-from-copilots-to-agents/)
- [Simple Copilot Implementation](https://github.com/PradeepLoganathan/simple-copilot) - Compare with the reactive pattern
- [Akka SDK Documentation](https://doc.akka.io/java/index.html)
- [Akka SDK Agent Guide](https://doc.akka.io/java/agents.html)

## License

MIT
