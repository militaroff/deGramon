import re
import sys

path = "TMessagesProj/jni/tgnet/ConnectionsManager.cpp"
source = open(path, encoding="utf-8").read()

pattern = re.compile(
    r"ConnectionsManager& ConnectionsManager::getInstance\(int32_t instanceNum\) \{.*?\n\}\n",
    re.DOTALL,
)

replacement = """ConnectionsManager& ConnectionsManager::getInstance(int32_t instanceNum) {
    static std::atomic<ConnectionsManager *> instances[MAX_ACCOUNT_COUNT];
    static std::mutex instancesMutex;
    if (instanceNum < 0 || instanceNum >= MAX_ACCOUNT_COUNT) {
        instanceNum = 0;
    }
    ConnectionsManager *instance = instances[instanceNum].load(std::memory_order_acquire);
    if (instance == nullptr) {
        std::lock_guard<std::mutex> guard(instancesMutex);
        instance = instances[instanceNum].load(std::memory_order_relaxed);
        if (instance == nullptr) {
            instance = new ConnectionsManager(instanceNum);
            instances[instanceNum].store(instance, std::memory_order_release);
        }
    }
    return *instance;
}
"""

result, count = pattern.subn(lambda m: replacement, source, count=1)
if count != 1:
    sys.exit("getInstance not found")

marker = '#include "Handshake.h"\n'
if marker not in result:
    sys.exit("include marker not found")
result = result.replace(marker, marker + "#include <atomic>\n#include <mutex>\n", 1)

open(path, "w", encoding="utf-8").write(result)
print("patched")
