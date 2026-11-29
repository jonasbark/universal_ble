// Unit tests for the per-service decision ConnectAsync makes after querying a
// service's characteristics. Windows reserves some services of a paired
// device for its own drivers (HID 0x1812 of a device paired as a keyboard or
// remote) and answers AccessDenied for them. One such service must not fail
// the whole connection: a paired smart band that also exposes Heart Rate
// could otherwise never connect.

#include "gatt_discovery_policy.h"

#include <iostream>

using universal_ble::GattDiscoveryStatus;
using universal_ble::ServiceDiscoveryAction;
using universal_ble::ServiceDiscoveryActionFor;

namespace {

bool Check(bool condition, const char *expression, int line) {
  if (condition) {
    return true;
  }
  std::cerr << "CHECK failed at line " << line << ": " << expression
            << std::endl;
  return false;
}

}  // namespace

#define CHECK(expression)                              \
  do {                                                 \
    if (!Check((expression), #expression, __LINE__)) { \
      ok = false;                                      \
    }                                                  \
  } while (false)

int main() {
  bool ok = true;

  CHECK(ServiceDiscoveryActionFor(GattDiscoveryStatus::kSuccess) ==
        ServiceDiscoveryAction::kKeep);

  // A service the OS keeps for itself is skipped; the others stay usable.
  CHECK(ServiceDiscoveryActionFor(GattDiscoveryStatus::kAccessDenied) ==
        ServiceDiscoveryAction::kSkip);

  // The link itself is gone or broken: the connection attempt has failed.
  CHECK(ServiceDiscoveryActionFor(GattDiscoveryStatus::kUnreachable) ==
        ServiceDiscoveryAction::kFailConnect);
  CHECK(ServiceDiscoveryActionFor(GattDiscoveryStatus::kProtocolError) ==
        ServiceDiscoveryAction::kFailConnect);

  if (!ok) {
    return 1;
  }
  std::cout << "gatt_discovery_policy_test passed" << std::endl;
  return 0;
}
