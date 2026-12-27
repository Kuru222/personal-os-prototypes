# Personal OS Prototypes

Prototypes for a personal assistant that builds context from a user's calls, location and notifications. Built by Gaurav Ghotar during an internship at Twinamics (Ezage Technologies).

| Part | What it does | Status |
|---|---|---|
| [`call-pipeline/`](call-pipeline) | Turns a call recording into a speaker-labelled transcript, summary, tasks and facts | Working prototype in Python |
| [`smart-context-app/`](smart-context-app) | Android app that saves location and notification history, with a dashboard and a combined timeline | Prototype in Kotlin |
| [`docs/call-capture.md`](docs/call-capture.md) | Which ways of recording a call are possible on Android and iOS | Research |
| [`docs/experiments.md`](docs/experiments.md) | What the first test runs showed, and what broke | Notes |

## How the parts fit

```
call recording -> call-pipeline     -> summary, tasks, facts ------------+
                                                                         +--> assistant context (planned)
phone          -> smart-context-app -> location, notification history ---+
```

The two prototypes run separately. The shared context layer hasn't been built.

## Start here

- Call pipeline: [setup steps](call-pipeline/README.md#setup)
- Android app: [how to run it](smart-context-app/README.md#run-it)

## Not built

These were designed or researched, but aren't in the code:

- Live call capture through a phone provider. The pipeline has a webhook for it, but it hasn't been connected to a real number.
- Recognising the user by voice.
