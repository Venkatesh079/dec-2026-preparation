# Spring Boot interview preparation — 5+ years

Practical preparation from fundamentals to production design, with answers, examples, follow-up questions, and exercises.

| File | Contents |
| --- | --- |
| [Interview questions and answers](SPRING_BOOT_INTERVIEW_QUESTIONS.md) | 50 questions organized by difficulty, with code and practical tradeoffs |
| [NeetCode 250 Java guide](neetcode250/README.md) | 250 Java solutions across 18 topics, with explanations, dry runs, complexity, and follow-up questions |
| [Coding and scenario practice](CODING_AND_SCENARIO_PRACTICE.md) | 8 exercises, acceptance criteria, solution approaches, and a mock interview |

## How to use

1. Explain each answer aloud before reading it.
2. For each advanced question, add a real project example: problem, decision, tradeoff, and measured result.
3. Complete the exercises and discuss failure paths as well as the happy path.
4. Practice the 60-minute mock interview in the exercise file.

## Example conventions

Examples use modern Java syntax and Jakarta APIs, appropriate for Spring Boot 3.x/4.x applications. Imports, constructors, entities, and infrastructure are sometimes omitted where the question focuses on one concept. These are educational snippets, not a complete runnable application. Check dependency versions and annotation package locations against your project's Boot version, especially test modules and auto-configuration classes.

Official documentation links are included beside topics where framework behavior matters. Documentation checked November 30, 2026; unversioned Spring links can track newer releases over time.

## System design preparation

See the [system design study collection](system-design/README.md) for detailed concepts, Mermaid diagrams, and worked designs for e-commerce checkout, real-time chat, and video streaming. Includes sizing, APIs, data models, failure scenarios, tradeoffs, and interview exercises.

Detailed product walkthroughs: [TinyURL](system-design/06-TINYURL-END-TO-END.md) and [WhatsApp-style messaging](system-design/07-WHATSAPP-END-TO-END.md), covering components, APIs, databases, caching, end-to-end flows, scaling, security, and recovery.

## Core Java preparation

See the [Core Java interview guide](core-java/README.md) for 50 questions and answers with Java examples, covering fundamentals, OOP, collections, generics, streams, concurrency, and the JVM.
