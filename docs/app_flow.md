# FieldLog: App Flow & Offline Sync

This flowchart illustrates the offline-first architecture of the application. It demonstrates how data is captured, saved locally to provide instant UI feedback, and safely synced to the server in the background using `WorkManager`.

```mermaid
graph TD
    %% User Actions
    User((User)) -->|Taps '+'| Form[Add Visit Form]
    Form -->|Fills Details & Photo| SaveBtn{Tap 'Save'}

    %% Local Save Process (Immediate)
    SaveBtn -->|1. Save Locally| DB[(Room Database)]
    DB -->|Status: PENDING| UI[Home Screen]
    UI -->|Updates Instantly| User

    %% Background Process (Deferred)
    SaveBtn -->|2. Queue Sync Task| WM[WorkManager]
    WM -.->|Waits in background| NetworkCheck{Network Restored?}
    
    %% Sync Process
    NetworkCheck -->|Yes| API[Remote Server]
    
    %% Sync Results
    API -->|HTTP 200 OK| Success[Mark as SYNCED]
    API -->|HTTP Error/Timeout| Failure[Mark as FAILED]

    Success -->|Update Status| DB
    Failure -->|Update Status| DB
    
    %% Styling
    classDef default fill:#f9f9f9,stroke:#333,stroke-width:2px;
    classDef db fill:#FFCA28,stroke:#F57F17,stroke-width:2px;
    classDef wm fill:#34A853,stroke:#1B5E20,stroke-width:2px,color:white;
    classDef ui fill:#4285F4,stroke:#0D47A1,stroke-width:2px,color:white;
    
    class DB db;
    class WM wm;
    class UI,Form ui;
```
