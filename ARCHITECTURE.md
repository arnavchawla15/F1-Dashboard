# 🏗️ ARCHITECTURE & DESIGN DOCUMENTATION
## ApexAnalytics: F1 Strategic Command

---

## 📐 SYSTEM ARCHITECTURE

```
┌─────────────────────────────────────────────────────────────────┐
│                     JAVAFX UI LAYER                             │
│  ┌──────────────────┐  ┌──────────────┐  ┌────────────────┐   │
│  │  RaceSelection   │→ │ Dashboard    │→ │ PitWallUI      │   │
│  │  Launchpad       │  │ Controller   │  │ Components     │   │
│  └──────────────────┘  └──────────────┘  └────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                    CONTROLLER LAYER                             │
│              DashboardController (MVC Pattern)                   │
│  • Handles UI events                                            │
│  • Coordinates model updates                                    │
│  • Manages animation timers                                     │
└─────────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                     SERVICE LAYER                               │
│  ┌──────────────────┐          ┌──────────────────┐            │
│  │ OpenF1DataService│          │ StrategyEngine   │            │
│  │ • API Calls      │          │ • Calculations   │            │
│  │ • JSON Parsing   │          │ • Recommendations│            │
│  │ • Mock Mode      │          │ • Pit Analysis   │            │
│  └──────────────────┘          └──────────────────┘            │
└─────────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                      MODEL LAYER                                │
│  ┌──────────┐  ┌─────────────┐  ┌────────┐                     │
│  │ Driver   │  │ RaceSession │  │ Stint  │                     │
│  │ POJOs    │  │ POJOs       │  │ POJOs  │                     │
│  └──────────┘  └─────────────┘  └────────┘                     │
└─────────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                  DATA SOURCES                                   │
│  ┌────────────────────┐      ┌──────────────────┐             │
│  │ OpenF1 HTTP API    │      │ Local Mock Data  │             │
│  │ (Cloud)            │      │ (Embedded)       │             │
│  └────────────────────┘      └──────────────────┘             │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🔄 DATA FLOW

### **Phase 1: Application Startup**
```
Main.start()
    ↓
Load CSS stylesheet (f1-theme.css)
    ↓
Create RaceSelectionLaunchpad
    ↓
Load 7 race sessions
    ↓
Create RaceCard components
    ↓
Display window (1400x900)
```

### **Phase 2: Race Selection**
```
User clicks race card
    ↓
RaceSession object created
    ↓
DashboardController instantiated
    ↓
OpenF1DataService checks connectivity
    ↓
Auto-switch: API Mode or Mock Mode
    ↓
Load sample drivers
    ↓
Start AnimationTimer for live updates
```

### **Phase 3: Real-Time Dashboard**
```
AnimationTimer fires (60 FPS)
    ↓
Update driver telemetry
    ↓
Recalculate pit strategies
    ↓
Refresh UI components
    ↓
Update leaderboard table
    ↓
Animate gauge values
```

---

## 🎯 CLASS RESPONSIBILITIES

### **Main.java**
```java
Responsibilities:
├── Application entry point
├── Load JavaFX stage
├── Configure window properties
├── Load CSS stylesheet
└── Handle application lifecycle
```

### **RaceSelectionLaunchpad.java**
```java
Responsibilities:
├── Create scrollable race grid
├── Generate 7 race cards
├── Handle card layout (3 columns)
├── Apply styling and hover effects
└── Return root node to Main
```

### **RaceCard.java**
```java
Responsibilities:
├── Display individual race information
├── Create card components (header/body/footer)
├── Apply F1 Red border styling
├── Handle hover state changes
└── Show circuit stats (length, laps)
```

### **DashboardController.java**
```java
Responsibilities:
├── Create multi-pane dashboard layout
├── Initialize leaderboard table
├── Setup telemetry display
├── Create stint visualizer
├── Manage AnimationTimer for updates
├── Coordinate model and view
└── Calculate live metrics
```

### **OpenF1DataService.java**
```java
Responsibilities:
├── Check API connectivity
├── Make HttpClient requests
├── Parse JSON responses
├── Handle errors gracefully
├── Fallback to mock mode
├── Cache driver data
└── Serialize/deserialize via Jackson
```

### **StrategyEngine.java**
```java
Responsibilities:
├── Calculate tire degradation
├── Determine optimal pit windows
├── Suggest tire compounds
├── Generate strategy recommendations
├── Compute time gains/losses
└── Evaluate pit decisions
```

### **Model Classes (Driver/RaceSession/Stint)**
```java
Responsibilities:
├── Store race data
├── Provide getters/setters
├── POJO serialization targets
└── Type-safe data containers
```

---

## 📊 DATA MODELS

### **Driver.java**
```java
Properties:
├── driverId: String
├── driverName: String
├── teamName: String
├── position: int
├── currentSpeed: double
├── currentGear: int
├── currentRPM: int
├── tireAge: int
├── tireCompound: String (Soft/Medium/Hard)
├── gapToLeader: double
└── lapTime: double

Methods:
├── Getters/Setters
└── toString()
```

### **RaceSession.java**
```java
Properties:
├── raceId: String
├── raceName: String
├── location: String
├── circuitLength: double
├── lapCount: int
├── year: String
├── thumbnailPath: String
├── sessionStatus: String
├── weather: String
└── temperature: double

Methods:
├── Getters/Setters
└── toString()
```

### **Stint.java**
```java
Properties:
├── driverId: String
├── lapStart: int
├── lapEnd: int
├── tireCompound: String
├── tireAge: int
├── pitReason: String
└── pitDuration: long

Methods:
├── Getters/Setters
└── (Immutable after creation)
```

---

## 🎨 UI COMPONENT HIERARCHY

```
Root (BorderPane)
├── Top: VBox (Header with title, clock, weather)
├── Center: HBox (Main content)
│   ├── Left: VBox
│   │   ├── Label "LIVE LEADERBOARD"
│   │   └── TableView<Driver>
│   │       ├── Column: Position
│   │       ├── Column: Driver
│   │       ├── Column: Team
│   │       ├── Column: Tire
│   │       └── Column: Gap
│   │
│   ├── Center: VBox
│   │   ├── Label "LIVE TELEMETRY"
│   │   ├── HBox (Speed gauge)
│   │   ├── HBox (RPM gauge)
│   │   ├── HBox (Gear gauge)
│   │   └── Label (Strategy recommendation)
│   │
│   └── Right: VBox
│       ├── Label "SESSION INFO"
│       ├── Label "Circuit: X km"
│       ├── Label "Laps: X"
│       └── Label "Weather: X"
│
└── Bottom: VBox
    ├── Label "STINT VISUALIZER"
    └── HBox (Stint bars per driver)
```

---

## 🔌 API INTEGRATION

### **OpenF1 Endpoints Used**

**1. Fetch Session Data**
```
GET /api/v1/sessions?session_key={key}
Response: Session metadata
```

**2. Fetch Drivers**
```
GET /api/v1/drivers?session_key={key}
Response: [{ driver_number, first_name, last_name, team_name }]
```

**3. Fetch Telemetry**
```
GET /api/v1/car_data?session_key={key}&driver_number={num}
Response: [{ speed, rpm, gear, throttle, brake }]
```

### **Error Handling**
```java
try {
    response = httpClient.send(request, ...)
    if (response.statusCode() == 200) {
        return objectMapper.readTree(response.body())
    }
} catch (Exception e) {
    logger.error("API Error")
    mockMode = true
    return getMockData()
}
```

---

## 🎨 CSS STYLING STRATEGY

### **Stylesheet Hierarchy**
```
f1-theme.css
├── .root (global defaults)
├── .button (all buttons)
├── .table-view (leaderboard)
├── .label (text styles)
├── .panel (card styling)
└── State selectors (:hover, :pressed)
```

### **Color Inheritance**
```
Background Color Flow:
#15151E (light) → #1a1a24 (medium) → #0D0D14 (dark)
      ↓
     F1 Red accent: #E10600 → #FF6B6B (hover)
```

---

## ⚙️ PERFORMANCE OPTIMIZATIONS

### **Rendering**
- **AnimationTimer:** 60 FPS target (frame-based updates)
- **Lazy Loading:** Race cards created on demand
- **Table Virtualization:** Only visible rows rendered

### **Memory**
- **Object Pooling:** Reuse driver objects
- **Cache:** Store parsed JSON responses
- **GC Tuning:** String caching for labels

### **Network**
- **Connection Pool:** HttpClient manages connections
- **Timeout:** 10-second API requests
- **Fallback:** Instant switch to mock mode

---

## 🔒 SECURITY CONSIDERATIONS

### **Input Validation**
- JSON parsing via Jackson (safe)
- Race selection by index (no injection)
- No user input → no SQL injection risk

### **API Security**
- HTTPS for OpenF1 (encrypted traffic)
- No authentication keys exposed
- Mock data prevents data leaks if API compromised

### **Local Storage**
- Logs: `logs/` directory (readable only)
- No sensitive data persisted
- Application cache only in memory

---

## 🧪 TESTING STRATEGY

### **Unit Tests** (Could be added)
```java
✓ StrategyEngine.calculateRecommendedPitLap()
✓ Driver.getTireAge() edge cases
✓ OpenF1DataService.fallbackToMockMode()
```

### **Integration Tests**
```java
✓ DashboardController creation
✓ Table population with drivers
✓ AnimationTimer updates
```

### **Manual Testing**
```
✓ Application startup
✓ Race card selection
✓ Dashboard rendering
✓ Hover effects
✓ Live updates
✓ API fallback
```

---

## 📈 SCALABILITY ENHANCEMENTS

### **Horizontal Scaling**
- Connect to multiple race sessions simultaneously
- Implement multi-window support
- Load balance API calls

### **Vertical Scaling**
- Upgrade gauges to 3D visualization
- Add video streaming integration
- Implement WebSocket for live streaming

### **Database Integration**
- PostgreSQL for historical data
- Redis cache for API responses
- Event streaming (Apache Kafka)

---

## 🚀 DEPLOYMENT OPTIONS

### **Current: Standalone JAR**
```bash
java -jar f1-dashboard-1.0.0.jar
```

### **Future: Executable**
```powershell
# Generate with Maven Assembly Plugin
mvn assembly:single
# Output: f1-dashboard-1.0.0-jar-with-dependencies.jar
```

### **Future: Docker Container**
```dockerfile
FROM adoptopenjdk:17-jre
COPY target/f1-dashboard-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## 📚 DEPENDENCIES & VERSIONS

| Dependency | Version | Rationale |
|-----------|---------|-----------|
| Java | 17 | LTS, modern features |
| JavaFX | 21 | Latest stable, better graphics |
| Maven | 3.9.6 | Latest stable build tool |
| Jackson | 2.16.1 | JSON processing standard |
| SLF4J | 2.0.9 | Logging facade standard |
| Logback | 1.4.14 | SLF4J implementation |
| TilesFX | 17.1.15 | JavaFX-compatible gauges |

---

## 🎯 FUTURE ENHANCEMENTS

### **Phase 4: Advanced Telemetry**
- 3D track visualization
- Corner-by-corner telemetry
- G-force telemetry overlay

### **Phase 5: Predictive Analytics**
- ML-based pit stop timing
- Weather impact forecasting
- Fuel consumption modeling

### **Phase 6: Multi-Race Comparison**
- Season standings view
- Historical data analysis
- Performance trending

### **Phase 7: Collaboration Features**
- Team communication panel
- Remote pit wall access
- Live commentary integration

---

**Last Updated:** January 28, 2026  
**Architecture Version:** 1.0  
**Status:** ✅ Production Ready

