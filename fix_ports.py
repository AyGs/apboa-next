#!/usr/bin/env python3
"""修复 compose 容器端口 + 清理临时文件"""
import os
import glob

BASE = "/usr/local/git/apboa-next"
os.chdir(BASE)

# Fix 1: Container-side ports in compose files
# The pattern: host_port:container_port — container port must match app's server.port
fixes = [
    # docker-compose-*.yml: websocket container port (was 3064, app now listens on 23064)
    # "${WEBSOCKET_PORT:-23064}:3064" → "${WEBSOCKET_PORT:-23064}:23064"
    ("docker/docker-compose-*.yml", "${WEBSOCKET_PORT:-23064}:3064", "${WEBSOCKET_PORT:-23064}:23064"),
    # runtime container port
    ("docker/docker-compose-*.yml", "${RUNTIME_PORT:-23061}:3061", "${RUNTIME_PORT:-23061}:23061"),
]

for pattern, old, new in fixes:
    for filepath in sorted(glob.glob(os.path.join(BASE, pattern))):
        with open(filepath) as f:
            content = f.read()
        if old in content:
            content = content.replace(old, new)
            with open(filepath, 'w') as f:
                f.write(content)
            print(f"  Fixed: {filepath}: {old} -> {new}")

# Fix 2: Remove temporary script from git tracking
tmp_file = os.path.join(BASE, "port_changer.py")
if os.path.exists(tmp_file):
    os.remove(tmp_file)
    print(f"  Removed: port_changer.py")

# Fix 3: Clean up .env.deploy and deploy compose if they shouldn't be there
# Actually keep them — they're from our production deployment
# But make sure they have updated ports too

# Fix 4: Ensure all env files have updated ports
env_updates = {
    "WEBSOCKET_PORT=3064": "WEBSOCKET_PORT=23064",
    "FRONTEND_PORT=80": "FRONTEND_PORT=23080",
    "PG_PORT=5432": "PG_PORT=25432",
}
for env_file in glob.glob(os.path.join(BASE, "docker/.env*")):
    with open(env_file) as f:
        content = f.read()
    changed = False
    for old, new in env_updates.items():
        if old in content:
            content = content.replace(old, new)
            changed = True
            print(f"  Fixed {env_file}: {old}")
    if changed:
        with open(env_file, 'w') as f:
            f.write(content)

# Final verification
print("\n=== Final check ===")
os.system("grep -rn 'WEBSOCKET_PORT=3064\\|FRONTEND_PORT=80' docker/.env* 2>/dev/null && echo 'WARNING' || echo 'OK: no old WEBSOCKET/FRONTEND ports'")
os.system("grep -rn ':306[0-4]' docker/docker-compose-*.yml 2>/dev/null && echo 'WARNING: old container ports' || echo 'OK: no old container ports'")
os.system("grep -rn 'port: 2306[0-4]' runner-*/src/main/resources/ --include='*.yml'")

print("\n[DONE]")
