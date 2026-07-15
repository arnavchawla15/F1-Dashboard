# 🏎️ QUICK START GUIDE
## ApexAnalytics: F1 Strategic Command

---

## ⚡ ONE-COMMAND START

```powershell
$env:PATH = "C:\Maven\apache-maven-3.9.6\bin;" + $env:PATH; cd "c:\Users\Arnav\OneDrive\Desktop\Python\F1 Dashboard"; mvn javafx:run
```

**Expected Time to Launch:** ~5 seconds (after compilation)

---

## 🎮 APPLICATION WALKTHROUGH

### **Screen 1: Race Selection Launchpad**
1. Application opens with 7 F1 race options
2. Each race card shows:
   - Race name & location
   - Circuit length (km)
   - Total laps
   - Season year

**Action:** Click any race card to proceed to dashboard

---

### **Screen 2: Pit Wall Dashboard**

#### **Top Bar**
- 📅 **Live Clock:** Real-time current time
- 🌤️ **Weather:** Temperature & conditions
- 🔴 **Status:** LIVE/OFFLINE indicator
- 📊 **Mode:** Shows if API or Mock mode active

#### **Left Panel - Leaderboard**
| POS | DRIVER | TEAM | TIRE | GAP |
|-----|--------|------|------|-----|
| 1 | Max Verstappen | Red Bull | Soft | - |
| 2 | Sergio Pérez | Red Bull | Soft | +1.5s |
| ... | ... | ... | ... | ... |

**Updates:** Every frame in real-time

#### **Center Panel - Live Telemetry**
Shows 3 gauges for the current driver:
1. **SPEED** (in km/h)
2. **RPM** (engine revolutions)
3. **GEAR** (current transmission gear)

**Plus:** Strategy recommendation color-coded:
- 🟢 GREEN: All good
- 🟡 YELLOW: Plan pit soon
- 🔴 RED: Pit immediately

#### **Bottom Panel - Stint Visualizer**
Timeline showing:
- Driver name
- Tire compound (colored blocks)
- Lap ranges for each stint

**Example:**
```
Max Verstappen: [Soft 0-25] [Medium 26-50]
Sergio Pérez:   [Soft 0-30] [Hard 31-56]
```

---

## 🎨 UI THEME

### **Colors Used**
- **Dark Background:** #15151E (Carbon Fiber)
- **Accent Red:** #E10600 (F1 Red)
- **Bright Red:** #FF6B6B (Hover effects)
- **Text:** #FFFFFF (White)

### **Interactions**
- **Hover:** Cards get brighter red border
- **Click:** Immediate response
- **Animation:** Smooth live updates

---

## 🔧 DEVELOPMENT COMMANDS

### **Full Rebuild**
```bash
mvn clean compile package
```

### **Run with Debug Logging**
```bash
mvn javafx:run -Dlogback.debug=true
```

### **Package as JAR**
```bash
mvn package
```
*Output: `target/f1-dashboard-1.0.0.jar`*

### **View Logs**
```bash
cat logs/f1-dashboard.log
```

---

## 📱 SYSTEM REQUIREMENTS

| Component | Requirement |
|-----------|------------|
| **OS** | Windows 7+ / macOS 10.12+ / Linux (Ubuntu 18+) |
| **Java** | OpenJDK 17+ (Adoptium Temurin recommended) |
| **RAM** | 512MB minimum, 1GB recommended |
| **Display** | 1024x768 minimum (1400x900 optimal) |
| **Network** | Optional (Mock mode works offline) |

---

## 🌐 API STATUS

### **Online Mode** (Recommended)
```
✅ Connected to OpenF1 API
✅ Real race data streaming
✅ Live telemetry updates
```

### **Offline Mode** (Mock)
```
📊 OpenF1 API unreachable
✅ Mock data loaded
✅ Full demo functionality
✅ Perfect for presentations
```

**Auto-Detected:** Application automatically switches modes on startup

---

## 🐛 IF SOMETHING GOES WRONG

### **"mvn not found"**
```powershell
# Add Maven to PATH
$env:PATH = "C:\Maven\apache-maven-3.9.6\bin;" + $env:PATH
```

### **Port already in use**
```
No ports used (local app only) ✅
```

### **CSS warnings in console**
```
✅ Non-critical warnings - app works normally
Look for "Application started successfully"
```

### **Application crashes**
```
1. Check logs: cat logs/f1-dashboard.log
2. Verify Java: java -version
3. Rebuild: mvn clean compile
```

---

## 📊 MOCK DATA REFERENCE

### **Sample Drivers** (Demo Data)
```
1. Max Verstappen (Red Bull) - Lead position
2. Sergio Pérez (Red Bull)
3. Oscar Piastri (McLaren)
4. Lando Norris (McLaren)
5. Lewis Hamilton (Mercedes)
6. George Russell (Mercedes)
```

### **Race Sessions** (7 Options)
```
✓ Monza 2025       (5.580 km, 53 laps)
✓ Silverstone 2025 (5.891 km, 52 laps)
✓ Monaco 2024      (3.337 km, 78 laps)
✓ Spa 2025         (7.004 km, 44 laps)
✓ Singapore 2024   (5.065 km, 61 laps)
✓ Suzuka 2024      (5.807 km, 53 laps)
✓ Austin 2024      (5.513 km, 56 laps)
```

---

## 💾 FILE LOCATIONS

| File | Location | Purpose |
|------|----------|---------|
| Source Code | `src/main/java/` | Application logic |
| Styles | `src/main/resources/styles/f1-theme.css` | UI themes |
| Logs | `logs/f1-dashboard.log` | Application logs |
| Config | `pom.xml` | Maven build config |
| Compiled | `target/classes/` | Bytecode |

---

## 🚀 PERFORMANCE TIPS

### **Optimizations**
- Uses AnimationTimer for smooth 60 FPS updates
- Lazy loading of race sessions
- Efficient table rendering

### **Resource Usage**
- **Startup:** ~2 seconds
- **Memory:** ~250MB baseline
- **CPU:** Low idle, spikes on updates

---

## 📞 SUPPORT

### **Common Questions**

**Q: Can I modify the races?**
A: Yes! Edit `loadRaceSessions()` in `RaceSelectionLaunchpad.java`

**Q: How do I change the theme color?**
A: Edit hex codes in `src/main/resources/styles/f1-theme.css`

**Q: Can I export the data?**
A: Add export logic to `OpenF1DataService.java`

**Q: Does it work offline?**
A: Yes! Mock mode activates automatically.

---

## ✅ VERIFICATION

After launching, you should see:
- ✅ Dark window with F1 Red accents
- ✅ 7 race cards with gradients
- ✅ Smooth hover effects
- ✅ "Application started successfully" in logs
- ✅ No crashes after 5 seconds

---

## 📖 NEXT STEPS

1. ✅ **Verify Installation:** Run app once
2. 🎨 **Customize Theme:** Edit CSS colors
3. 🔌 **Connect Real API:** Get OpenF1 key
4. 📊 **Add More Drivers:** Expand mock data
5. 🚀 **Deploy:** Package as standalone JAR

---

**Happy Racing! 🏁**

