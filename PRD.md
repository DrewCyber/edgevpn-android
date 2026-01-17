# EdgeVPN Android - Product Requirements Document

## 1. Executive Summary

EdgeVPN Android is a native Android application that provides a mobile interface to the EdgeVPN decentralized networking library. The app enables users to create secure peer-to-peer VPN connections, forward services, transfer files, and manage network services directly from their Android devices.

**Configuration Architecture**: The app uses two separate profile systems:
- **Config Profiles**: Network-specific profiles containing connection tokens and Main parameters (API, DNS, services)
- **Advanced Profiles**: Performance profiles containing Advanced libp2p parameters with automatic selection based on network conditions (WiFi/Mobile + Battery/Charging)

### 1.1 Goals
- Bring EdgeVPN functionality to Android platform using gomobile bindings
- Support both VPN and non-VPN modes of operation
- Provide intuitive UI for complex networking configurations with two-tier profile system
- Enable mobile-first use cases (file sharing, service forwarding on mobile)
- Optimize performance automatically based on network conditions and power state

### 1.2 Non-Goals
- iOS support (separate initiative)
- Modifying core EdgeVPN library behavior
- Supporting desktop/tablet-specific layouts (initial release)
- Wizard-style setup (moved to post-launch)
- Embedded WebView dashboard (moved to post-launch)

---

## 2. Scope & Phasing

### Scope 1: Port Forwarding + API (MVP)
**Target:** First working release
- Join network without VPN interface
- Config profile management (create, edit, duplicate, delete)
- Service forwarding (service-add, service-connect) per profile
- API dashboard for network monitoring
- Default Advanced profile with standard parameters

### Scope 2: VPN Service + Advanced Profiles
**Target:** Core VPN functionality
- Full VPN mode with TUN interface
- Android VpnService integration
- IP address management
- Network routing
- Advanced profile management with network condition mapping
- Manual and automatic Advanced profile selection

### Scope 3: Additional Features + Auto-Switching
**Target:** Feature parity with CLI
- DNS server
- File transfer (send/receive)
- Egress proxy
- Automatic Advanced profile switching based on network type and power state
- Advanced profile presets (WiFi/Mobile + Battery/Charging)
- Profile import/export

---

## 3. User Personas

### 3.1 Primary: Mobile Power User
- Developer or tech enthusiast
- Needs to access services on private network from mobile
- Wants to avoid complex CLI on Android terminal apps
- Values security and privacy

### 3.2 Secondary: Remote Worker
- Needs access to internal network services
- May not be highly technical
- Requires reliable, simple connection
- Battery life conscious

---

## 4. Functional Requirements

## 4.1 Configuration Management

**Reference**: See [context/help-params-categorized.txt](context/help-params-categorized.txt) for parameter categorization (Hidden, Main, Advanced, Ignored)

### 4.1.1 Token/Config Input
**Priority:** P0 (Scope 1)

- **FR-CFG-001**: App MUST accept EdgeVPN token (base64 encoded config)
- **FR-CFG-002**: App MUST accept EdgeVPN config file (YAML)
- **FR-CFG-003**: App MUST support multiple configuration profiles
- **FR-CFG-004**: App MUST allow generation of new tokens/configs
- **FR-CFG-005**: App MUST support file import for token/config
- **FR-CFG-006**: App SHOULD support clipboard paste for token
- **FR-CFG-007**: App MUST validate token/config before saving
- **FR-CFG-008**: QR code scanning/generation (moved to Scope 3)

### 4.1.2 Config Profile Management ("Config" Screen)
**Priority:** P0 (Scope 1)

**Concept**: Config profiles contain network token + Main-type parameters from the categorization. Each profile represents a specific EdgeVPN network with its services and settings. Users select which network to connect to by choosing a profile.

- **FR-CFG-010**: Users can create, edit, delete, and duplicate Config profiles
- **FR-CFG-011**: Each Config profile has a user-friendly name
- **FR-CFG-012**: Users can switch between Config profiles
- **FR-CFG-013**: Config profile includes:
  - Network token/config (required)
  - Main-type parameters (API, address, DNS, egress, router - see categorization)
  - List of saved service configurations (service-add/service-connect)
- **FR-CFG-014**: Last active Config profile is remembered
- **FR-CFG-015**: Profile duplication creates a copy with "(Copy)" suffix in name
- **FR-CFG-016**: Each profile maintains its own list of services
- **FR-CFG-017**: Deleting a profile requires confirmation
- **FR-CFG-018**: Profile name must be unique

### 4.1.3 Advanced Profile Management ("Advanced" Screen)
**Priority:** P1 (Scope 2)

**Concept**: Advanced profiles contain Advanced-type parameters from the categorization. These profiles are independent from Config profiles and are mapped to network type (WiFi/GSM) + power state (Battery/Charging) combinations.

- **FR-CFG-030**: Users can create, edit, delete Advanced profiles
- **FR-CFG-031**: Advanced profile includes all Advanced-type parameters (libp2p, DHT, ledger, etc.)
- **FR-CFG-032**: Advanced profiles have mapping to conditions:
  - Network type: WiFi or Mobile Data (GSM)
  - Power state: Battery or Charging
  - 4 possible combinations: WiFi+Battery, WiFi+Charging, GSM+Battery, GSM+Charging
- **FR-CFG-033**: One default Advanced profile with standard values from help.example
- **FR-CFG-034**: Automatic profile switching based on network type and power state (Scope 3)
- **FR-CFG-035**: Manual override to select specific Advanced profile (Scope 2)
- **FR-CFG-036**: Advanced profiles are independent of Config profiles
- **FR-CFG-037**: When no custom profile matches current conditions, use default profile
- **FR-CFG-038**: Advanced profile name must be unique
- **FR-CFG-039**: Display current active Advanced profile in status

---

## 4.2 Parameter Configuration Screens

**Architecture**: Two separate types of profiles with different purposes:
1. **Config Screen**: Network-specific profiles ("Main" parameters)
2. **Advanced Screen**: Performance/connectivity profiles ("Advanced" parameters)

### 4.2.1 Config Screen (Main Parameters)
**Priority:** P0 (Scope 1)

**Purpose**: Configure network connection settings. Each Config profile represents a specific EdgeVPN network.

**Reference**: "Main" type parameters from [context/help-params-categorized.txt](context/help-params-categorized.txt)

#### UI Elements:

- **FR-PAR-001**: Config profile name (user-friendly, required, unique)
- **FR-PAR-002**: Network token/config input (required)
  - Text field with paste button
  - File import button
  - "Generate New Token" button
- **FR-PAR-003**: Connection mode switches:
  - Enable VPN (toggle)
  - Enable Port Forwarding (toggle)
  - Both can be enabled simultaneously
- **FR-PAR-004**: VPN virtual address (default: 10.1.0.1/24) - shown if VPN enabled
- **FR-PAR-005**: API settings:
  - Enable API (toggle, default: false)
  - API listen address (default: 127.0.0.1:8080)
- **FR-PAR-006**: DNS settings:
  - DNS listening address (default: empty/disabled)
  - Enable DNS forwarding (toggle, default: true)
  - DNS forward servers (list, default: 8.8.8.8:53, 1.1.1.1:53)
- **FR-PAR-007**: Network routing:
  - Enable egress (toggle, default: false)
  - Router node (optional, peer ID to route all packets through)
- **FR-PAR-008**: Services section:
  - List of saved service-add configurations
  - List of saved service-connect configurations
  - Add/Edit/Delete service buttons
- **FR-PAR-009**: Action buttons:
  - Save Config Profile
  - Duplicate Config Profile
  - Delete Config Profile
  - Connect (using this profile)

### 4.2.2 Advanced Screen (Advanced Parameters)
**Priority:** P1 (Scope 2)

**Purpose**: Configure low-level networking and performance parameters. Advanced profiles are independent from Config profiles and automatically selected based on network conditions.

**Reference**: \"Advanced\" type parameters from [context/help-params-categorized.txt](context/help-params-categorized.txt)

#### Profile Mapping:

- **FR-PAR-010**: Advanced profile name (user-friendly, required, unique)
- **FR-PAR-011**: Profile mapping configuration:
  - Network type: WiFi / Mobile Data (GSM) / Any
  - Power state: Battery / Charging / Any
  - Priority (for conflict resolution)
- **FR-PAR-012**: Default profile indicator (one profile must be default)
- **FR-PAR-013**: Active profile indicator (shows currently active profile)

#### Discovery Settings (collapsible section)
- **FR-PAR-020**: Enable/disable mDNS (default: true)
- **FR-PAR-021**: Enable/disable DHT (default: true)
- **FR-PAR-022**: DHT discovery interval (default: 720s)
- **FR-PAR-023**: Bootstrap peers list (multiselect)
- **FR-PAR-024**: Listen multiaddresses override
- **FR-PAR-025**: DHT announce multiaddresses
- **FR-PAR-026**: Discovery interval (default: 720s)

#### Network Behavior (collapsible section)
- **FR-PAR-030**: Enable/disable DHCP (default: false)
- **FR-PAR-031**: Enable/disable transient connections (default: false)
- **FR-PAR-032**: Enable/disable autorelay (default: true)
- **FR-PAR-033**: Autorelay discovery interval (default: 5m)
- **FR-PAR-034**: Autorelay static only (default: false)
- **FR-PAR-035**: Autorelay static peers list
- **FR-PAR-036**: Enable/disable holepunch (default: true)
- **FR-PAR-037**: Enable/disable NAT service (default: true)
- **FR-PAR-038**: Enable/disable NAT mapping (default: true)
- **FR-PAR-039**: Low profile mode (default: true)
- **FR-PAR-040**: Timeout (default: 15s)
- **FR-PAR-041**: MTU (default: 1200)
- **FR-PAR-042**: Packet MTU (default: 1420)
- **FR-PAR-043**: Channel buffer size (default: 0)

#### Ledger/Blockchain (collapsible section)
- **FR-PAR-050**: Ledger announce interval (default: 10s)
- **FR-PAR-051**: Ledger sync interval (default: 10s)
- **FR-PAR-052**: Ledger state directory path

#### Connection Limits (collapsible section)
- **FR-PAR-060**: Max connections (default: 0 = unlimited)
- **FR-PAR-061**: Connection high water mark (default: 0)
- **FR-PAR-062**: Connection low water mark (default: 0)
- **FR-PAR-063**: Enable resource management (default: false)
- **FR-PAR-064**: Resource limit scope (default: system)
- **FR-PAR-065**: Resource limit config file path
- **FR-PAR-066**: Limit config streams (default: 200)
- **FR-PAR-067**: Limit config streams inbound (default: 30)
- **FR-PAR-068**: Limit config streams outbound (default: 30)
- **FR-PAR-069**: Limit config connections (default: 200)
- **FR-PAR-070**: Limit config connections inbound (default: 30)
- **FR-PAR-071**: Limit config connections outbound (default: 30)
- **FR-PAR-072**: Limit config FD (default: 30)

#### NAT & Rate Limiting (collapsible section)
- **FR-PAR-080**: Enable NAT rate limit (default: true)
- **FR-PAR-081**: NAT rate limit global (default: 10)
- **FR-PAR-082**: NAT rate limit peer (default: 10)
- **FR-PAR-083**: NAT rate limit interval (default: 60s)

#### Security & Peering (collapsible section)
- **FR-PAR-090**: Whitelist peers (multiselect)
- **FR-PAR-091**: Blacklist peers/CIDR (multiselect)
- **FR-PAR-092**: Static peer table (ip:peerid format)
- **FR-PAR-093**: Concurrency (default: 8)

#### Health Checks (collapsible section)
- **FR-PAR-100**: Aliveness healthcheck interval (default: 120s)
- **FR-PAR-101**: Aliveness healthcheck scrub interval (default: 600s)
- **FR-PAR-102**: Aliveness healthcheck max interval (default: 900s)

#### Logging (collapsible section)
- **FR-PAR-110**: Log level (info/debug/warn/error, default: info)
- **FR-PAR-111**: Libp2p log level (default: fatal)
- **FR-PAR-112**: Debug mode (default: false)

#### Action Buttons:
- **FR-PAR-120**: Save Advanced Profile
- **FR-PAR-121**: Duplicate Advanced Profile
- **FR-PAR-122**: Delete Advanced Profile
- **FR-PAR-123**: Reset to Defaults

### 4.2.3 Advanced Profile Presets (Future)
**Priority:** P2 (Scope 3)

Pre-configured Advanced profiles for common scenarios:

- **FR-PAR-130**: \"WiFi - High Performance\" preset
  - Higher connection limits, more aggressive discovery
- **FR-PAR-131**: \"WiFi - Battery Saver\" preset  
  - Moderate limits, standard discovery intervals
- **FR-PAR-132**: \"Mobile Data - Low Bandwidth\" preset
  - Lower MTU, reduced connections, longer intervals
- **FR-PAR-133**: \"Mobile Data - Battery Critical\" preset
  - Minimal connections, maximum intervals, low profile mode
- **FR-PAR-134**: Users can create profiles from presets
- **FR-PAR-135**: Users can customize preset-based profiles

### 4.2.4 Profile Import/Export
**Priority:** P2 (Scope 3)

- **FR-PAR-140**: Export Config profile (with services) to file
- **FR-PAR-141**: Export Advanced profile to file
- **FR-PAR-142**: Import Config profile from file
- **FR-PAR-143**: Import Advanced profile from file
- **FR-PAR-144**: Share profile via Android share sheet

---

## 4.3 Service Management (Scope 1)

### 4.3.1 Port Forwarding - Expose Service
**Priority:** P0 (Scope 1)

- **FR-SVC-001**: Add service exposure (service-add)
- **FR-SVC-002**: Specify service name (unique identifier)
- **FR-SVC-003**: Specify service address (IP:port)
- **FR-SVC-004**: List active exposed services
- **FR-SVC-005**: Stop/remove exposed service
- **FR-SVC-006**: Save service configurations for reuse

### 4.3.2 Port Forwarding - Connect to Service
**Priority:** P0 (Scope 1)

- **FR-SVC-010**: Connect to network service (service-connect)
- **FR-SVC-011**: Select service from discovered services list
- **FR-SVC-012**: Specify local bind address (IP:port)
- **FR-SVC-013**: List active service connections
- **FR-SVC-014**: Disconnect from service
- **FR-SVC-015**: Save connection configurations for reuse

### 4.3.3 Service Discovery
**Priority:** P1 (Scope 1)

- **FR-SVC-020**: Automatically discover available services on network
- **FR-SVC-021**: Show service details (name, provider peer, status)
- **FR-SVC-022**: Filter services by name/type
- **FR-SVC-023**: Quick connect to discovered service

---

## 4.4 Network Connection

### 4.4.1 Port Forwarding Mode (Scope 1)
**Priority:** P0

- **FR-NET-001**: Start network node WITHOUT VPN interface (port forwarding only)
- **FR-NET-002**: Join p2p network using token/config
- **FR-NET-003**: Maintain network connection in background
- **FR-NET-004**: Show connection status (connecting/connected/disconnected)
- **FR-NET-005**: Display peer count
- **FR-NET-006**: Display connection quality indicators
- **FR-NET-007**: Graceful shutdown on disconnect

### 4.4.2 VPN Mode (Scope 2)
**Priority:** P0

**Note**: VPN and port forwarding can run simultaneously and independently

- **FR-NET-020**: Enable/disable VPN mode independently
- **FR-NET-021**: Request VPN permission (Android VpnService)
- **FR-NET-022**: Create TUN device via VpnService
- **FR-NET-023**: Configure IP address and routing
- **FR-NET-024**: Handle VPN connection lifecycle
- **FR-NET-025**: Prevent DNS leaks
- **FR-NET-026**: Handle app-level VPN exclusions (if possible)
- **FR-NET-027**: Display VPN status notification

### 4.4.3 Connection Monitoring
**Priority:** P1

- **FR-NET-040**: Show real-time bandwidth usage
- **FR-NET-041**: Show packet statistics (sent/received)
- **FR-NET-042**: Show active peer connections
- **FR-NET-043**: Show connection latency/quality per peer
- **FR-NET-044**: Connection history/logs

---

## 4.5 API Dashboard (Scope 1)

### 4.5.1 API Access
**Priority:** P0 (Scope 1)

- **FR-API-001**: Enable API server when node starts (localhost:8080)
- **FR-API-002**: Provide "Open Dashboard" button/link
- **FR-API-003**: Open external browser to http://localhost:8080
- **FR-API-004**: Display API URL for manual access
- **FR-API-005**: Allow configuration of API listen address/port

**Note**: Embedded WebView dashboard moved to Scope 3

### 4.5.2 Native API Display (Scope 3)
**Priority:** P0 (Scope 3)

- **FR-API-020**: Display connected machines natively (from /api/machines)
- **FR-API-021**: Display online/offline status per machine
- **FR-API-022**: Display available services (from /api/services)
- **FR-API-023**: Display DNS records (from /api/dns)
- **FR-API-024**: Native UI for ledger/blockchain data

### 4.5.3 API Control (Scope 3)
**Priority:** P1 (Scope 3)

- **FR-API-030**: Add DNS records via API (POST /api/dns)
- **FR-API-031**: Modify ledger data (PUT /api/ledger)
- **FR-API-032**: Delete ledger data (DELETE /api/ledger)
- **FR-API-033**: Control peer gating (PUT /api/peergate)

---

## 4.6 File Transfer (Scope 3)

### 4.6.1 Send Files
**Priority:** P0 (Scope 3)

- **FR-FILE-001**: Select file from device storage
- **FR-FILE-002**: Specify file name/identifier
- **FR-FILE-003**: Announce file to network
- **FR-FILE-004**: Show upload progress
- **FR-FILE-005**: Share multiple files

### 4.6.2 Receive Files
**Priority:** P0 (Scope 3)

- **FR-FILE-010**: Discover available files on network
- **FR-FILE-011**: Download file by name/identifier
- **FR-FILE-012**: Specify download location
- **FR-FILE-013**: Show download progress
- **FR-FILE-014**: Handle file completion/verification

---

## 4.7 DNS Server (Scope 3)

**Priority:** P0 (Scope 3)

- **FR-DNS-001**: Start local DNS server
- **FR-DNS-002**: Resolve DNS queries using blockchain ledger
- **FR-DNS-003**: Forward unresolved queries to upstream DNS
- **FR-DNS-004**: Configure DNS listening address
- **FR-DNS-005**: Display DNS query logs

---

## 4.8 Proxy/Egress (Scope 3)

**Priority:** P0 (Scope 3)

- **FR-PROXY-001**: Enable egress mode
- **FR-PROXY-002**: Route traffic through specific egress nodes
- **FR-PROXY-003**: Display egress node list
- **FR-PROXY-004**: Configure egress announce time

---

## 5. Non-Functional Requirements

### 5.1 Performance

- **NFR-PERF-001**: App startup time < 3 seconds
- **NFR-PERF-002**: Network connection establishment < 30 seconds
- **NFR-PERF-003**: UI must remain responsive during network operations
- **NFR-PERF-004**: Background service must not exceed 100MB RAM
- **NFR-PERF-005**: Battery drain < 5% per hour in idle connected state

### 5.2 Compatibility

- **NFR-COMPAT-001**: Minimum Android version: Android 7.0 (API 24)
- **NFR-COMPAT-002**: Target Android version: Android 14 (API 34)
- **NFR-COMPAT-003**: Support both ARM64 and x86_64 architectures
- **NFR-COMPAT-004**: Work on devices with and without Google Play Services

### 5.3 Security

- **NFR-SEC-001**: Tokens/configs must be stored securely (Android Keystore)
- **NFR-SEC-002**: No tokens/sensitive data in logs
- **NFR-SEC-003**: Network traffic must use EdgeVPN's encryption
- **NFR-SEC-004**: App must request minimum necessary permissions
- **NFR-SEC-005**: VPN traffic must not leak outside tunnel

### 5.4 Reliability

- **NFR-REL-001**: Background service must survive app closure
- **NFR-REL-002**: Auto-reconnect on network changes (WiFi ↔ Mobile)
- **NFR-REL-003**: Graceful handling of network interruptions
- **NFR-REL-004**: No crashes on invalid configuration
- **NFR-REL-005**: Connection state persisted across app restarts

### 5.5 Usability

- **NFR-UX-001**: Material Design 3 guidelines
- **NFR-UX-002**: Support light and dark themes
- **NFR-UX-003**: Accessibility: TalkBack support
- **NFR-UX-004**: All text must be localizable (English first)
- **NFR-UX-005**: Clear error messages with remediation steps

---

## 6. User Interface Specifications

### 6.1 Screen Structure

#### 6.1.1 Main Screens (Bottom Navigation)

1. **Dashboard**
   - Connection status indicator
   - Quick stats (peers, bandwidth, uptime)
   - Quick connect/disconnect button
   - Active network profile name
   - "Open API Dashboard" button (launches browser)

2. **Network**
   - Network profile selector dropdown with "New Profile" and Delete button
   - Network token/config input
   - Connection modes (VPN, Port Forwarding)
   - Sticky "Save Profile" button at bottom (floating with gradient)

3. **Advanced**
   - Manual CLI parameters section (expanded by default, at top)
   - Connection settings (collapsible)
   - Discovery settings (collapsible)
   - Network behavior (collapsible)
   - Security settings (collapsible)
   - DNS settings (collapsible)
   - Sticky "Reset" and "Save" buttons at bottom (floating with gradient)

4. **Info**
   - App settings
   - About/Help
   - Version information

#### 6.1.2 Network Profile Management

**Integrated into Network Screen:**
- Dropdown selector showing current network profile
- "New Profile" option in dropdown menu
- Delete button next to dropdown
- Profile selection persists across app sessions
  - Network identifier (first 8 chars of token hash)
  - Last connected time
  - Connection mode indicators (VPN/Port Forwarding/Both)
  - Number of saved services
  - Quick action buttons (connect, edit, duplicate, delete)
- Profile selector for quick switching
- Active profile highlighted

**Advanced Profiles Tab:**
- List of saved Advanced profiles
- Add new Advanced profile (FAB)
- Each Advanced profile card shows:
  - Profile name
  - Mapping conditions (WiFi/GSM, Battery/Charging, or "Default")
  - Active indicator (if currently in use)
  - Quick action buttons (edit, duplicate, delete)
- Cannot delete default profile
- Show which profile would activate for each condition

#### 6.1.3 Network Screen (Main Parameters)

**Layout:** Scrollable form with floating action button

1. **Profile Selector**
   - Network profile dropdown selector
   - Delete button (icon) next to dropdown
   - "New Profile" option in dropdown menu

2. **Network Token Card**
   - Token/Config input (multiline text field, 3 lines)
   - Paste from clipboard button
   - Import from file button
   - "Generate New Token" button

3. **Connection Modes Card**
   - Enable VPN (toggle switch)
     - VPN Address field (shown when enabled, default: 10.1.0.1/24)
   - Enable Port Forwarding (toggle switch)

4. **Floating Action Button** (sticky at bottom with transparent gradient)
   - "Save Profile" button

#### 6.1.4 Advanced Screen (libp2p Parameters)

**Layout:** Scrollable form with collapsible sections and floating action buttons

**Note:** Single profile only - no profile management. Settings apply globally to all network profiles.

**Manual Parameters Section** (expanded by default, at top)
- Custom CLI parameters text field (multiline, 3 lines)
- Help text: "Advanced: Enter CLI parameters directly. These will override other settings."
- "Parse & Validate" button

**Collapsible Sections** (all collapsed by default):

1. **Discovery Settings**
   - All discovery-related parameters (mDNS, DHT, intervals, peers)

2. **Network Behavior**
   - Connection behavior toggles (DHCP, autorelay, holepunch, NAT)
   - Timeout, MTU, buffer settings

3. **Ledger/Blockchain**
   - Ledger intervals and directory

4. **Connection Limits**
   - Max connections, water marks, resource management

5. **NAT & Rate Limiting**
   - NAT rate limiting settings

6. **Security & Peering**
   - Whitelist, blacklist, static peers

7. **Health Checks**
   - Aliveness intervals

8. **Logging**
   - Network behavior settings (collapsible)
   - Security settings (collapsible)
   - DNS settings (collapsible)
   - Log levels and debug mode

**Floating Action Buttons** (sticky at bottom with transparent gradient):
- "Reset" button (outlined)
- "Save" button (filled)

**Help:**
- Each section has expandable/collapsible cards
- Parameter descriptions within cards

#### 6.1.5 Connection Status (Dashboard Details)

- Large status indicator (Connected/Disconnected/Connecting)
- Connection details:
  - Active network profile name
  - Mode (VPN/Port Forwarding/Both)
  - Duration
  - Peers connected
  - Bandwidth (up/down)
- "Open API Dashboard" button
- Connect/Disconnect button

---

## 7. Technical Architecture

### 7.1 Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM + Clean Architecture
- **Dependency Injection**: Hilt
- **Database**: Room (for profile storage)
- **Networking**: EdgeVPN gomobile bindings (AAR)
- **Background Processing**: WorkManager + Foreground Service

### 7.2 Module Structure

```
app/
├── mobile/           # gomobile generated AAR
├── data/
│   ├── repository/   # Profile, Configuration repos
│   ├── local/        # Room database
│   └── remote/       # EdgeVPN API client
├── domain/
│   ├── model/        # Domain models
│   └── usecase/      # Business logic
├── presentation/
│   ├── ui/           # Compose screens
│   ├── viewmodel/    # ViewModels
│   └── navigation/   # Navigation logic
└── service/
    ├── EdgeVPNService.kt       # Foreground service
    └── EdgeVPNVpnService.kt    # VpnService for VPN mode
```

### 7.3 EdgeVPN Integration Layer

**pkg/mobile/edgevpn.go** (Go bindings):

```go
package mobile

// EdgeVPNNode represents a node in the network
type EdgeVPNNode struct { }

// NewNode creates a new EdgeVPN node
func NewNode(token string) (*EdgeVPNNode, error) { }

// Start starts the node with specified modes
// Both VPN and port forwarding can be enabled simultaneously
func (n *EdgeVPNNode) Start(enableVPN bool, tunFd int, enablePortForwarding bool) error { }

// EnableVPN enables VPN mode on running node
func (n *EdgeVPNNode) EnableVPN(tunFd int) error { }

// DisableVPN disables VPN mode
func (n *EdgeVPNNode) DisableVPN() error { }

// Stop stops the node
func (n *EdgeVPNNode) Stop() error { }

// AddService exposes a service
func (n *EdgeVPNNode) AddService(name, address string) error { }

// ConnectService connects to a service
func (n *EdgeVPNNode) ConnectService(name, localAddr string) error { }

// GetPeers returns connected peers
func (n *EdgeVPNNode) GetPeers() (string, error) { }

// GetStatus returns node status as JSON
func (n *EdgeVPNNode) GetStatus() (string, error) { }

// GenerateToken generates a new EdgeVPN token
func GenerateToken() (string, error) { }

// GenerateConfig generates a new EdgeVPN config (YAML)
func GenerateConfig() (string, error) { }

// Callback interface for events
type EventCallback interface {
    OnPeerConnected(peerID string)
    OnPeerDisconnected(peerID string)
    OnError(error string)
    OnStatusChange(status string)
}

func (n *EdgeVPNNode) SetCallback(cb EventCallback) { }
```

### 7.4 Advanced Profile Selection Logic

**Purpose**: Automatically select the appropriate Advanced profile based on device state.

**Implementation** (Kotlin):

```kotlin
class AdvancedProfileSelector(
    private val profileRepository: AdvancedProfileRepository,
    private val networkMonitor: NetworkMonitor,
    private val powerMonitor: PowerMonitor
) {
    
    fun selectProfile(manualOverride: AdvancedProfile? = null): AdvancedProfile {
        // Manual override takes precedence
        if (manualOverride != null) {
            return manualOverride
        }
        
        val context = ProfileSelectionContext(
            currentNetworkType = networkMonitor.getCurrentNetworkType(),
            currentPowerState = powerMonitor.getCurrentPowerState()
        )
        
        // Find matching profile based on priority
        val matchingProfiles = profileRepository.getAll()
            .filter { it.matches(context) }
            .sortedByDescending { it.priority }
        
        return matchingProfiles.firstOrNull() 
            ?: profileRepository.getDefaultProfile()
    }
    
    private fun AdvancedProfile.matches(context: ProfileSelectionContext): Boolean {
        val networkMatches = networkType == NetworkType.ANY 
            || networkType == context.currentNetworkType
        val powerMatches = powerState == PowerState.ANY 
            || powerState == context.currentPowerState
        return networkMatches && powerMatches
    }
}
```

---

## 8. Data Models

### 8.1 Config Profile Entity

**Purpose**: Represents a specific EdgeVPN network connection with Main parameters.

```kotlin
@Entity(tableName = "config_profiles")
data class ConfigProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,              // User-friendly name (unique)
    val token: String,             // Network token/config
    val tokenHash: String,         // Hash for display/identification
    
    // Connection modes
    val enableVpn: Boolean = false,
    val enablePortForwarding: Boolean = true,
    
    // Main parameters
    val vpnAddress: String = "10.1.0.1/24",
    val enableApi: Boolean = false,
    val apiListenAddress: String = "127.0.0.1:8080",
    val dnsAddress: String? = null,  // null = disabled
    val dnsForwarding: Boolean = true,
    val dnsForwardServers: List<String> = listOf("8.8.8.8:53", "1.1.1.1:53"),
    val enableEgress: Boolean = false,
    val routerNode: String? = null,  // Peer ID
    
    // Services
    val services: List<ServiceConfig> = emptyList(),
    
    // Metadata
    val createdAt: Long,
    val lastConnectedAt: Long? = null,
    val lastModifiedAt: Long
)

### 8.2 Advanced Profile Entity

**Purpose**: Contains Advanced parameters with mapping to network conditions.

```kotlin
@Entity(tableName = "advanced_profiles")
data class AdvancedProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,              // User-friendly name (unique)
    
    // Profile mapping
    val networkType: NetworkType = NetworkType.ANY,
    val powerState: PowerState = PowerState.ANY,
    val isDefault: Boolean = false,
    val priority: Int = 0,        // For conflict resolution
    
    // Discovery settings
    val enableMdns: Boolean = true,
    val enableDht: Boolean = true,
    val dhtInterval: Int = 720,
    val discoveryInterval: Int = 720,
    val bootstrapPeers: List<String> = emptyList(),
    val listenMultiaddrs: List<String> = emptyList(),
    val dhtAnnounceMultiaddrs: List<String> = emptyList(),
    
    // Network behavior
    val enableDhcp: Boolean = false,
    val transientConn: Boolean = false,
    val enableAutorelay: Boolean = true,
    val autorelayInterval: String = "5m",
    val autorelayStaticOnly: Boolean = false,
    val autorelayStaticPeers: List<String> = emptyList(),
    val enableHolepunch: Boolean = true,
    val enableNatService: Boolean = true,
    val enableNatMap: Boolean = true,
    val lowProfile: Boolean = true,
    val timeout: String = "15s",
    val mtu: Int = 1200,
    val packetMtu: Int = 1420,
    val channelBufferSize: Int = 0,
    
    // Ledger
    val ledgerAnnounceInterval: Int = 10,
    val ledgerSyncInterval: Int = 10,
    val ledgerStateDir: String? = null,
    
    // Connection limits
    val maxConnections: Int = 0,
    val connectionHighWater: Int = 0,
    val connectionLowWater: Int = 0,
    val enableResourceManagement: Boolean = false,
    val limitScope: String = "system",
    val limitFile: String? = null,
    val limitConfigStreams: Int = 200,
    val limitConfigStreamsInbound: Int = 30,
    val limitConfigStreamsOutbound: Int = 30,
    val limitConfigConns: Int = 200,
    val limitConfigConnsInbound: Int = 30,
    val limitConfigConnsOutbound: Int = 30,
    val limitConfigFd: Int = 30,
    
    // NAT & Rate limiting
    val enableNatRateLimit: Boolean = true,
    val natRateLimitGlobal: Int = 10,
    val natRateLimitPeer: Int = 10,
    val natRateLimitInterval: Int = 60,
    
    // Security
    val whitelistPeers: List<String> = emptyList(),
    val blacklistPeers: List<String> = emptyList(),
    val staticPeerTable: List<String> = emptyList(),
    val concurrency: Int = 8,
    
    // Health checks
    val healthcheckInterval: Int = 120,
    val healthcheckScrubInterval: Int = 600,
    val healthcheckMaxInterval: Int = 900,
    
    // Logging
    val logLevel: String = "info",
    val libp2pLogLevel: String = "fatal",
    val debugMode: Boolean = false,
    
    // Metadata
    val createdAt: Long,
    val lastModifiedAt: Long
)

enum class NetworkType {
    WIFI,
    MOBILE,  // GSM/LTE/5G
    ANY
}

enum class PowerState {
    BATTERY,
    CHARGING,
    ANY
}
```

### 8.2 Service Configuration

```kotlin
data class ServiceConfig(
    val id: String,
    val name: String,
    val type: ServiceType, // EXPOSE, CONNECT
    val address: String,
    val localAddress: String?, // For CONNECT type
    val isActive: Boolean
)

enum class ServiceType {
    EXPOSE,  // service-add
    CONNECT  // service-connect
}
```

### 8.3 Connection State

```kotlin
sealed class ConnectionState {
    object Disconnected : ConnectionState()
    object Connecting : ConnectionState()
    data class Connected(
        val startTime: Long,
        val peerCount: Int,
        val mode: ConnectionMode,
        val activeConfigProfile: ConfigProfile,
        val activeAdvancedProfile: AdvancedProfile
    ) : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}

enum class ConnectionMode {
    VPN,
    PORT_FORWARDING,
    BOTH  // VPN and port forwarding simultaneously
}

### 8.4 Profile Selection Result

**Purpose**: Determines which Advanced profile to use based on current conditions.

```kotlin
data class ProfileSelectionContext(
    val currentNetworkType: NetworkType,
    val currentPowerState: PowerState
)

data class ActiveProfileState(
    val configProfile: ConfigProfile,
    val advancedProfile: AdvancedProfile,
    val selectionReason: String  // "matched", "default", "manual override"
)
```

---

## 9. User Stories

### Scope 1: Port Forwarding + API

**US-1.1**: As a user, I want to create multiple Config profiles for different networks so that I can easily switch between work and personal VPNs.

**US-1.2**: As a user, I want to duplicate a Config profile so that I can create similar configurations without starting from scratch.

**US-1.3**: As a user, I want each Config profile to remember its services so that I don't have to reconfigure them every time.

**US-1.4**: As a user, I want to generate a new token or import an existing one so that I can connect to my EdgeVPN network.

**US-1.5**: As a user, I want to expose a local service (e.g., SSH on port 22) and save it to my profile so that my peers can access it.

**US-1.6**: As a user, I want to connect to a service on the network so that I can access remote services on my device.

**US-1.7**: As a user, I want to see all connected peers and services so that I know the network status.

**US-1.8**: As a user, I want to see API dashboard data so that I can monitor the network.

### Scope 2: VPN Service + Advanced Profiles

**US-2.1**: As a user, I want to enable VPN mode while keeping port forwarding active so that I can have both functionalities.

**US-2.2**: As a user, I want to specify my VPN IP address so that I can be reached at a known address.

**US-2.3**: As a user, I want the VPN to reconnect automatically when my network changes so that I stay connected.

**US-2.4**: As a user, I want to toggle VPN and port forwarding independently so that I can choose my connection mode.

**US-2.5**: As an advanced user, I want to create multiple Advanced profiles so that I can optimize connection parameters for different scenarios.

**US-2.6**: As an advanced user, I want to map Advanced profiles to network conditions (WiFi/Mobile + Battery/Charging) so that the app uses appropriate settings automatically.

**US-2.7**: As a user, I want to manually override the Advanced profile selection so that I can force specific settings when needed.

**US-2.8**: As a user, I want to see which Advanced profile is currently active so that I understand the current connection behavior.

### Scope 3: Additional Features

**US-3.1**: As a user, I want to send files to peers so that I can share data securely.

**US-3.2**: As a user, I want to receive files from peers so that I can access shared data.

**US-3.3**: As a user, I want to use the DNS server so that I can resolve internal network names.

**US-3.4**: As a mobile user, I want the app to automatically switch Advanced profiles when I switch from WiFi to mobile data so that it uses battery-efficient settings.

**US-3.5**: As a mobile user, I want the app to automatically switch Advanced profiles when I connect my charger so that it uses high-performance settings.

**US-3.6**: As an advanced user, I want to create custom preset-based profiles (WiFi high-performance, mobile battery-saver) so that I can quickly configure optimal settings.

**US-3.7**: As a user, I want to export and import Config and Advanced profiles so that I can share configurations or backup my settings.

---

## 10. Success Metrics

### 10.1 Launch Criteria (Scope 1)

- ✅ Successfully join network with token
- ✅ Expose at least one service and connect from another device
- ✅ Connect to a service exposed by another peer
- ✅ View API dashboard with live data
- ✅ App runs without crashes for 1 hour continuous connection
- ✅ Background service survives app closure

### 10.2 KPIs

- **Adoption**: 1000 active users within 3 months
- **Reliability**: 99% uptime for background service
- **Performance**: < 1% negative reviews mentioning performance
- **Battery**: < 10% battery drain in 8 hours (idle)

---

## 11. Risks & Mitigations

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Gomobile incompatibility with libp2p | High | Medium | Thorough testing; fallback to JNI if needed |
| Android VpnService limitations | High | Low | Research beforehand; use gVisor netstack if needed |
| Battery drain too high | Medium | Medium | Implement connection pooling, low-power mode |
| Complex UI overwhelming users | Medium | Medium | Provide quick setup wizard, hide advanced settings |
| Google Play policy violations | High | Low | Review VPN policies; ensure compliance |

---

## 12. Development Timeline (Estimate)

### Phase 1: Foundation (Weeks 1-3)
- Setup project structure
- Create gomobile bindings
- Implement basic UI (navigation, screens structure)
- Database & repository layer (Config profiles, Advanced profiles)
- Default Advanced profile initialization

### Phase 2: Scope 1 - Port Forwarding + Config Profiles (Weeks 4-7)
- Config profile management (create, edit, duplicate, delete)
- Config screen UI (Main parameters)
- Service management (service-add, service-connect)
- Background service implementation
- Port forwarding features
- API client & dashboard
- Testing & bug fixes

### Phase 3: Scope 2 - VPN + Advanced Profiles (Weeks 8-11)
- VpnService integration
- TUN device handling
- VPN connection management
- Advanced profile management (create, edit, duplicate, delete)
- Advanced screen UI (Advanced parameters)
- Profile mapping UI (network type + power state)
- Advanced profile selection logic
- Manual profile override
- Testing & bug fixes

### Phase 4: Scope 3 - Additional Features (Weeks 12-15)
- File transfer
- DNS server
- Proxy features
- Automatic Advanced profile switching (network + power state monitoring)
- Advanced profile presets (WiFi/Mobile + Battery/Charging)
- Profile import/export
- Polish & optimization

### Phase 5: Release (Week 16)
- Final testing
- Documentation
- Release preparation

**Total Estimate**: 16 weeks

---

## 13. Open Questions

1. ~~**Q**: Should we support Android < 8.0?~~  
   **A**: ✅ **RESOLVED** - Android 7.0+ (API 24)

2. ~~**Q**: Native UI vs WebView for API dashboard?~~  
   **A**: ✅ **RESOLVED** - External browser link for Scope 1, native UI moved to Scope 3

3. **Q**: Should we bundle bootstrap peers or require user input?  
   **A**: TBD - Could provide defaults with override option

4. ~~**Q**: How to handle token/config generation on mobile?~~  
   **A**: ✅ **RESOLVED** - Implement via gomobile bindings, expose GenerateToken() function

5. **Q**: Support for tablets/landscape mode?  
   **A**: Not in initial scope, but use responsive layouts

6. ~~**Q**: How to handle different parameter sets for different use cases?~~  
   **A**: ✅ **RESOLVED** - Two separate profile types: Config (network-specific, Main params) and Advanced (performance, Advanced params with network condition mapping)

---

## 14. Initial Setup & Default Profiles

### 14.1 Default Advanced Profile

On first app launch, create one default Advanced profile:

**Profile Name**: "Default"
**Mapping**: Network Type = ANY, Power State = ANY, Default = true
**Parameters**: All default values from [context/help.example](context/help.example)

Key default values:
- mDNS: true
- DHT: true
- DHT interval: 720s
- Autorelay: true
- Holepunch: true
- NAT service: true
- NAT map: true
- Low profile: true
- Timeout: 15s
- MTU: 1200
- Packet MTU: 1420
- Ledger intervals: 10s
- Log level: info
- Libp2p log level: fatal

### 14.2 Future Default Presets (Scope 3)

When preset functionality is implemented, create 4 additional default profiles:

1. **"WiFi - High Performance"**
   - Mapping: WiFi + Charging
   - Higher connection limits, aggressive discovery
   
2. **"WiFi - Battery Saver"**
   - Mapping: WiFi + Battery
   - Moderate settings

3. **"Mobile Data - Standard"**
   - Mapping: Mobile + Charging
   - Lower MTU, moderate intervals

4. **"Mobile Data - Battery Saver"**
   - Mapping: Mobile + Battery
   - Minimal connections, maximum intervals

---

## 15. Future Enhancements (Post-Launch)

- 🔮 Wizard-style setup for first-time users
- 🔮 Embedded WebView for API dashboard
- 🔮 QR code scanning/generation for token sharing
- 🔮 Automated testing framework
- 🔮 Multiple simultaneous connections (different networks)
- 🔮 Network speed tests
- 🔮 Peer reputation/blocking
- 🔮 Integration with Android VPN shortcuts
- 🔮 Widget for quick connect
- 🔮 Tasker/automation plugin support
- 🔮 mDNS service advertising
- 🔮 Network topology visualization
- 🔮 Internationalization (i18n)
- 🔮 Automatic Advanced profile switching based on network conditions (Scope 3)

---

## 16. Appendices

### 16.1 Parameter Categorization Reference

See [context/help-params-categorized.txt](context/help-params-categorized.txt) for complete parameter categorization:
- **Hidden**: Essential app lifecycle parameters (not exposed in UI)
- **Main**: User-configurable network parameters (Config screen)
- **Advanced**: Low-level libp2p parameters (Advanced screen)
- **Ignored**: Not used for mobile platform

### 16.2 CLI Parameter Mapping

Complete mapping of all CLI parameters to Android UI elements available in separate document.

### 16.3 API Endpoints Reference

Reference EdgeVPN documentation: https://mudler.github.io/edgevpn

### 16.4 Glossary

- **Token**: Base64-encoded EdgeVPN configuration
- **Config Profile**: Network-specific profile with Main parameters and services
- **Advanced Profile**: Performance profile with Advanced parameters and condition mapping
- **Profile Mapping**: Automatic selection of Advanced profiles based on network type and power state
- **Peer**: Another node in the EdgeVPN network
- **Service**: TCP endpoint exposed or consumed via EdgeVPN
- **Ledger**: Distributed key-value store across network
- **DHT**: Distributed Hash Table for peer discovery
- **mDNS**: Multicast DNS for local peer discovery
