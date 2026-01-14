# EdgeVPN Android - Product Requirements Document

## 1. Executive Summary

EdgeVPN Android is a native Android application that provides a mobile interface to the EdgeVPN decentralized networking library. The app enables users to create secure peer-to-peer VPN connections, forward services, transfer files, and manage network services directly from their Android devices.

### 1.1 Goals
- Bring EdgeVPN functionality to Android platform using gomobile bindings
- Support both VPN and non-VPN modes of operation
- Provide intuitive UI for complex networking configurations
- Enable mobile-first use cases (file sharing, service forwarding on mobile)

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
- Service forwarding (service-add, service-connect)
- API dashboard for network monitoring
- Configuration management

### Scope 2: VPN Service
**Target:** Core VPN functionality
- Full VPN mode with TUN interface
- Android VpnService integration
- IP address management
- Network routing

### Scope 3: Additional Features
**Target:** Feature parity with CLI
- DNS server
- File transfer (send/receive)
- Egress proxy
- Peer gating
- Advanced network options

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

### 4.1.2 Profile Management
**Priority:** P0 (Scope 1)

- **FR-CFG-010**: Users can create, edit, delete network profiles
- **FR-CFG-011**: Each profile has a user-friendly name
- **FR-CFG-012**: Users can switch between profiles
- **FR-CFG-013**: Profile includes all configuration parameters
- **FR-CFG-014**: Last active profile is remembered

---

## 4.2 Parameter Configuration Screen

### 4.2.1 UI Layout
**Priority:** P0 (Scope 1)

Parameters are split into two screens:
- **Main Screen**: Simple configuration with essential parameters only
- **Advanced Screen**: All detailed parameters from CLI help

#### Main Screen (Simple Configuration)
Essential parameters only:

- **FR-PAR-001**: Profile name (user-friendly)
- **FR-PAR-002**: Network token/config input (required)
- **FR-PAR-003**: Connection mode switches:
  - Enable VPN (toggle)
  - Enable Port Forwarding (toggle)
  - Both can be enabled simultaneously
- **FR-PAR-004**: VPN virtual address (default: 10.1.0.1/24) - shown if VPN enabled
- **FR-PAR-005**: Link to "Advanced Configuration" screen

#### Advanced Screen (All CLI Parameters)
Complete parameter configuration:

#### Discovery Settings
- **FR-PAR-010**: Enable/disable mDNS (default: true)
- **FR-PAR-011**: Enable/disable DHT (default: true)
- **FR-PAR-012**: DHT discovery interval (default: 720s)
- **FR-PAR-013**: Bootstrap peers list (multiselect)
- **FR-PAR-014**: Listen multiaddresses override

#### Network Behavior
- **FR-PAR-020**: Enable/disable DHCP (default: false)
- **FR-PAR-021**: Enable/disable transient connections (default: false)
- **FR-PAR-022**: Enable/disable autorelay (default: true)
- **FR-PAR-023**: Enable/disable holepunch (default: true)
- **FR-PAR-024**: Enable/disable NAT service (default: true)
- **FR-PAR-025**: Enable/disable NAT mapping (default: true)
- **FR-PAR-026**: Low profile mode (default: true)
- **FR-PAR-027**: Enable/disable egress (default: false)

#### Ledger/Blockchain
- **FR-PAR-030**: Ledger announce interval (default: 10s)
- **FR-PAR-031**: Ledger sync interval (default: 10s)
- **FR-PAR-032**: Ledger state directory path

#### Connection Limits
- **FR-PAR-040**: Max connections (default: 0 = unlimited)
- **FR-PAR-041**: Connection high water mark
- **FR-PAR-042**: Connection low water mark
- **FR-PAR-043**: Resource management enable/disable

#### Security
- **FR-PAR-050**: Whitelist peers (multiselect)
- **FR-PAR-051**: Blacklist peers/CIDR (multiselect)
- **FR-PAR-052**: Enable/disable peer guard (default: false)
- **FR-PAR-053**: Enable/disable peer gating (default: false)
- **FR-PAR-054**: Peer gate authentication token

#### DNS Settings (Scope 3)
- **FR-PAR-060**: DNS listening address
- **FR-PAR-061**: Enable/disable DNS forwarding (default: true)
- **FR-PAR-062**: DNS forward servers (multiselect, default: 8.8.8.8:53, 1.1.1.1:53)
- **FR-PAR-063**: DNS cache size (default: 200)

#### Logging
- **FR-PAR-070**: Log level (info/debug/warn/error)
- **FR-PAR-071**: Libp2p log level (default: fatal)

### 4.2.2 Advanced Parameter Input
**Priority:** P1 (Scope 1)

- **FR-PAR-100**: Text field for manual parameter entry
- **FR-PAR-101**: Support CLI-style parameters (e.g., `--max-connections 100`)
- **FR-PAR-102**: Parse and validate manual parameters
- **FR-PAR-103**: Manual parameters override UI settings
- **FR-PAR-104**: Show warning for conflicting parameters

### 4.2.3 Configuration Presets
**Priority:** P2 (Scope 2)

- **FR-PAR-110**: Provide "Quick Setup" preset (minimal config)
- **FR-PAR-111**: Provide "Maximum Compatibility" preset
- **FR-PAR-112**: Provide "Low Battery" preset
- **FR-PAR-113**: Provide "Maximum Security" preset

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

1. **Dashboard/Status**
   - Connection status indicator
   - Quick stats (peers, bandwidth, uptime)
   - Quick connect/disconnect button
   - Active profile name
   - "Open API Dashboard" button (launches browser)

2. **Services**
   - Port forwarding management
   - Service discovery list
   - Add/connect buttons

3. **Configuration**
   - Simple configuration (main screen)
   - Button to open "Advanced Settings" screen
   - Profile switcher

4. **Settings**
   - Profile management
   - App settings
   - About/Help

**Note**: Separate full-screen "Advanced Configuration" accessed from Configuration tab

#### 6.1.2 Profile Management Screen

- List of saved profiles
- Add new profile (FAB)
- Each profile card shows:
  - Profile name
  - Last connected time
  - Connection mode (VPN/No-VPN)
  - Quick action buttons (connect, edit, delete)

#### 6.1.3 Main Configuration Screen (Simple)

**Layout:** Clean, simple form with essential settings only

1. **Profile** 
   - Profile name
   - Profile selector dropdown

2. **Network Configuration**
   - Token/Config input (text field + file import button)
   - "Generate New Token" button

3. **Connection Modes** (Both can be active simultaneously)
   - Enable VPN (toggle switch)
     - VPN Address field (shown when enabled)
     - Interface name (optional, default: edgevpn0)
   - Enable Port Forwarding (toggle switch)

4. **Actions**
   - "Connect" button (primary action)
   - "Advanced Settings" button (secondary)
   - "Save Profile" button

#### 6.1.4 Advanced Configuration Screen

**Layout:** Full-screen with scrollable collapsible sections

All CLI parameters organized in sections:

1. **Connection Settings** (collapsible)
   - Interface name (default: edgevpn0)
   - MTU settings (default: 1200/1420)
   - Timeout value (default: 15s)

2. **Discovery** (collapsible)
   - mDNS toggle
   - DHT toggle
   - Discovery interval
   - Bootstrap peers

3. **Network Behavior** (collapsible)
   - All network toggles
   - Timeout/MTU settings

4. **Security** (collapsible)
   - Whitelist/Blacklist
   - Peer gating options

5. **Advanced** (collapsible)
   - Ledger settings
   - Connection limits
   - Resource management
   - Logging levels

6. **DNS Settings** (collapsible - Scope 3)
   - DNS listening address
   - Enable/disable DNS forwarding
   - DNS forward servers
   - DNS cache size

7. **Manual Parameters** (collapsible)
   - Text input field
   - Help text with examples
   - "Parse & Validate" button

#### 6.1.5 Service Management Screen

**Tabs:**
- **Expose Services**: List of services being exposed
- **Connect to Services**: List of service connections
- **Discover**: Available services on network

**Actions:**
- Add Service (FAB): Opens dialog with name + address fields
- Connect to Service: Select from discovered + specify local port
- Stop/Disconnect: Swipe or menu action

#### 6.1.6 Connection Status Screen

- Large status indicator (Connected/Disconnected/Connecting)
- Connection details:
  - Profile name
  - Mode (VPN/Port Forwarding)
  - Duration
  - Peers connected
  - Bandwidth (up/down)
- Logs viewer (collapsible)
- Disconnect button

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

---

## 8. Data Models

### 8.1 Profile Entity

```kotlin
@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val token: String,
    val isVpnMode: Boolean,
    val parameters: Map<String, String>, // All CLI parameters
    val manualParameters: String?,
    val createdAt: Long,
    val lastConnectedAt: Long?
)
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
        val mode: ConnectionMode
    ) : ConnectionState()
    data class Error(val message: String) : ConnectionState()
}

enum class ConnectionMode {
    VPN,
    PORT_FORWARDING,
    BOTH  // VPN and port forwarding simultaneously
}
```

---

## 9. User Stories

### Scope 1: Port Forwarding + API

**US-1.1**: As a user, I want to generate a new token or import an existing one so that I can connect to my EdgeVPN network.

**US-1.2**: As a user, I want to expose a local service (e.g., SSH on port 22) so that my peers can access it.

**US-1.3**: As a user, I want to connect to a service on the network so that I can access remote services on my device.

**US-1.4**: As a user, I want to see all connected peers and services so that I know the network status.

**US-1.5**: As a developer, I want to configure advanced parameters so that I can optimize for my use case.

**US-1.6**: As a user, I want to see API dashboard data so that I can monitor the network.

### Scope 2: VPN Service

**US-2.1**: As a user, I want to enable VPN mode while keeping port forwarding active so that I can have both functionalities.

**US-2.2**: As a user, I want to specify my VPN IP address so that I can be reached at a known address.

**US-2.3**: As a user, I want the VPN to reconnect automatically when my network changes so that I stay connected.

**US-2.4**: As a user, I want to toggle VPN and port forwarding independently so that I can choose my connection mode.

### Scope 3: Additional Features

**US-3.1**: As a user, I want to send files to peers so that I can share data securely.

**US-3.2**: As a user, I want to receive files from peers so that I can access shared data.

**US-3.3**: As a user, I want to use the DNS server so that I can resolve internal network names.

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
- Implement basic UI (profile management)
- Database & repository layer

### Phase 2: Scope 1 - Port Forwarding (Weeks 4-7)
- Background service implementation
- Port forwarding features
- API client & dashboard
- Configuration screen with all parameters
- Testing & bug fixes

### Phase 3: Scope 2 - VPN (Weeks 8-11)
- VpnService integration
- TUN device handling
- VPN connection management
- Testing & bug fixes

### Phase 4: Scope 3 - Additional Features (Weeks 12-15)
- File transfer
- DNS server
- Proxy features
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

6. **Q**: Should API server always run or only when explicitly enabled?  
   **A**: TBD - Recommend always-on for Scope 1 simplicity

---

## 14. Future Enhancements (Post-Launch)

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

---

## 15. Appendices

### 15.1 CLI Parameter Mapping

Complete mapping of all CLI parameters to Android UI elements available in separate document.

### 15.2 API Endpoints Reference

Reference EdgeVPN documentation: https://mudler.github.io/edgevpn

### 15.3 Glossary

- **Token**: Base64-encoded EdgeVPN configuration
- **Profile**: Saved network configuration in the app
- **Peer**: Another node in the EdgeVPN network
- **Service**: TCP endpoint exposed or consumed via EdgeVPN
- **Ledger**: Distributed key-value store across network
- **DHT**: Distributed Hash Table for peer discovery
- **mDNS**: Multicast DNS for local peer discovery
