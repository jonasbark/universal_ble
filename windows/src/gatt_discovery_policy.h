#ifndef FLUTTER_PLUGIN_UNIVERSAL_BLE_GATT_DISCOVERY_POLICY_H_
#define FLUTTER_PLUGIN_UNIVERSAL_BLE_GATT_DISCOVERY_POLICY_H_

namespace universal_ble {

// Mirrors winrt GattCommunicationStatus so the decision stays testable
// without WinRT.
enum class GattDiscoveryStatus {
  kSuccess,
  kUnreachable,
  kProtocolError,
  kAccessDenied,
};

enum class ServiceDiscoveryAction {
  kKeep,
  kSkip,
  kFailConnect,
};

// What ConnectAsync does with one service after querying its characteristics.
inline ServiceDiscoveryAction ServiceDiscoveryActionFor(
    GattDiscoveryStatus status) {
  if (status == GattDiscoveryStatus::kSuccess)
    return ServiceDiscoveryAction::kKeep;
  return ServiceDiscoveryAction::kFailConnect;
}

}  // namespace universal_ble

#endif  // FLUTTER_PLUGIN_UNIVERSAL_BLE_GATT_DISCOVERY_POLICY_H_
