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
// Windows answers AccessDenied for services it reserves for its own drivers,
// e.g. HID 0x1812 of a device paired as a keyboard or remote. That says
// nothing about the link or the device's other services, so skip just that
// service. Unreachable and ProtocolError mean the link itself failed.
inline ServiceDiscoveryAction ServiceDiscoveryActionFor(
    GattDiscoveryStatus status) {
  switch (status) {
    case GattDiscoveryStatus::kSuccess:
      return ServiceDiscoveryAction::kKeep;
    case GattDiscoveryStatus::kAccessDenied:
      return ServiceDiscoveryAction::kSkip;
    case GattDiscoveryStatus::kUnreachable:
    case GattDiscoveryStatus::kProtocolError:
      return ServiceDiscoveryAction::kFailConnect;
  }
  return ServiceDiscoveryAction::kFailConnect;
}

}  // namespace universal_ble

#endif  // FLUTTER_PLUGIN_UNIVERSAL_BLE_GATT_DISCOVERY_POLICY_H_
